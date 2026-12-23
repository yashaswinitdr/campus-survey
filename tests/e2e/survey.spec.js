import { test as base, expect } from "@playwright/test";
import { SurveyFormPage } from "./pages/SurveyFormPage.js";
import { SurveyListPage } from "./pages/SurveyListPage.js";

const API = "http://localhost:8085/api/surveys";

const test = base.extend({
  form: async ({ page }, use) => use(new SurveyFormPage(page)),
  list: async ({ page }, use) => use(new SurveyListPage(page)),
  // A new address for every test, so tests never touch each other's data or real data.
  // Whatever the test leaves behind is deleted afterwards, even when the test fails.
  email: async ({ request }, use) => {
    const email = `test-${crypto.randomUUID()}@example.com`;
    await use(email);
    const surveys = await (await request.get(API)).json();
    for (const survey of surveys.filter((s) => s.email === email)) {
      await request.delete(`${API}/${survey.id}`);
    }
  },
});

test.describe("form validation", () => {
  test.beforeEach(async ({ form }) => form.open());

  test("a new form shows no errors", async ({ form }) => {
    await expect(form.submitButton).toBeVisible();
    await expect(form.errorMessages).toHaveCount(0);
  });

  test("ZIP error appears on leaving the field and clears while typing", async ({ form }) => {
    const zip = form.field("ZIP *");
    await zip.pressSequentially("1234");
    await expect(form.error("zip")).toBeEmpty();
    await zip.blur();
    await expect(form.error("zip")).toHaveText("ZIP must be 5 digits");
    await zip.press("End");
    await zip.pressSequentially("5");
    await expect(zip).toHaveValue("12345");
    await expect(form.error("zip")).toBeEmpty();
  });

  test("submitting an empty form shows every error and sends nothing", async ({ page, form }) => {
    const posts = [];
    page.on("request", (r) => r.method() === "POST" && r.url() === API && posts.push(r));
    await form.submitButton.click();
    await expect(form.errorMessages).toHaveCount(11);
    await expect(form.field("First Name *")).toBeFocused();
    expect(posts).toHaveLength(0);
  });

  test("an error found only by the backend appears under its field", async ({ form }) => {
    await form.fill({ email: "a..b@example.com" });
    await form.submitButton.click();
    await expect(form.error("email")).toHaveText("Invalid email format");
  });

  test("Reset clears the values and the errors", async ({ form }) => {
    await form.field("City *").fill("Sampleville");
    await form.submitButton.click();
    await expect(form.errorMessages).not.toHaveCount(0);
    await form.resetButton.click();
    await expect(form.errorMessages).toHaveCount(0);
    await expect(form.field("City *")).toHaveValue("");
  });
});

test("create, view, edit and delete a survey", async ({ page, form, list, email }) => {
  await form.open();
  await form.fill({ email });
  await form.submitButton.click();
  await expect(page.getByText("Survey submitted.")).toBeVisible();
  await expect(list.row(email)).toContainText("Testy McSample");

  await list.edit(email);
  await expect(form.field("City *")).toHaveValue("Sampleville");
  await form.field("City *").fill("Editedtown");
  await form.saveButton.click();

  await expect(page.getByText("Survey updated.")).toBeVisible();
  await list.view(email);
  await expect(page.getByText("City: Editedtown")).toBeVisible();
  await page.getByRole("button", { name: "Close" }).click();

  await list.openDelete(email);
  await expect(list.deleteDialog).toContainText("Testy McSample");
  await page.keyboard.press("Escape");
  await expect(list.deleteDialog).toBeHidden();
  await expect(list.row(email)).toHaveCount(1);

  await list.openDelete(email);
  await list.confirmDelete();
  await expect(page.getByText("Survey deleted.")).toBeVisible();
  await expect(list.row(email)).toHaveCount(0);
  await page.reload();
  await expect(list.heading).toBeVisible();
  await expect(list.row(email)).toHaveCount(0);
});

test("Take Survey opens an empty form after editing", async ({ page, form, list, email }) => {
  await form.open();
  await form.fill({ email });
  await form.submitButton.click();
  await list.edit(email);
  await expect(form.field("Email *")).toHaveValue(email);

  await page.getByRole("link", { name: "Take Survey" }).click();

  await expect(form.submitButton).toBeVisible();
  await expect(form.field("Email *")).toHaveValue("");
  await expect(page.getByRole("checkbox", { name: "Campus" })).not.toBeChecked();
});

// These tests replace the backend's answer with page.route, to reach situations
// that are hard to cause for real, such as a server error.
test.describe("messages and states", () => {
  test("a double click on Submit creates one survey", async ({ page, form, list, email }) => {
    let posts = 0;
    await page.route(API, async (route) => {
      if (route.request().method() === "POST") {
        posts++;
        await new Promise((resolve) => setTimeout(resolve, 500));
      }
      await route.continue();
    });
    await form.open();
    await form.fill({ email });
    await form.submitButton.dblclick();
    await expect(list.row(email)).toHaveCount(1);
    expect(posts).toBe(1);
  });

  test("a failed save keeps the answers and shows a message", async ({ page, form, email }) => {
    await page.route(API, (route) => route.fulfill({ status: 500 }));
    await form.open();
    await form.fill({ email });
    await form.submitButton.click();
    await expect(page.getByText("The survey could not be saved.")).toBeInViewport();
    await expect(form.field("Email *")).toHaveValue(email);
    await expect(form.submitButton).toBeEnabled();
  });

  test("an empty list says so", async ({ page }) => {
    await page.route(API, (route) => route.fulfill({ json: [] }));
    await page.goto("/surveys");
    await expect(page.getByText("No surveys yet.")).toBeVisible();
  });

  test("a failed list shows Loading, then an error that can be retried", async ({ page }) => {
    let answer;
    const waiting = new Promise((resolve) => (answer = resolve));
    await page.route(API, async (route) => {
      await waiting;
      await route.fulfill({ status: 500 });
    });
    await page.goto("/surveys");
    await expect(page.getByText("Loading surveys…")).toBeVisible();
    answer();
    await expect(page.getByText("The surveys could not be loaded.")).toBeVisible();

    await page.unroute(API);
    await page.route(API, (route) => route.fulfill({ json: [] }));
    await page.getByRole("button", { name: "Try again" }).click();
    await expect(page.getByText("No surveys yet.")).toBeVisible();
  });

  test("editing a survey that is gone returns to the list with a message", async ({ page, list }) => {
    await page.goto("/survey/edit/999999999");
    await expect(list.heading).toBeVisible();
    await expect(page.getByText("That survey could not be loaded.")).toBeVisible();
  });
});
