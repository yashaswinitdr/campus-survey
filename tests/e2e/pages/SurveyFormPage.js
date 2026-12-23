/** Page object for the survey form: tests say what to do, this file knows how the page is built. */
export class SurveyFormPage {
  constructor(page) {
    this.page = page;
    this.submitButton = page.getByRole("button", { name: "Submit Survey" });
    this.saveButton = page.getByRole("button", { name: "Save Changes" });
    this.resetButton = page.getByRole("button", { name: "Reset" });
    this.errorMessages = page.locator('[id$="-error"]').filter({ hasText: /\S/ });
  }

  async open() {
    await this.page.goto("/survey");
  }

  field(label) {
    return this.page.getByLabel(label, { exact: true });
  }

  error(fieldId) {
    return this.page.locator(`#${fieldId}-error`);
  }

  async fill({ email }) {
    await this.field("First Name *").fill("Testy");
    await this.field("Last Name *").fill("McSample");
    await this.field("Street Address *").fill("1 Example Street");
    await this.field("City *").fill("Sampleville");
    await this.field("State *").fill("VA");
    await this.field("ZIP *").fill("12345");
    await this.field("Phone *").fill("5550100000");
    await this.field("Email *").fill(email);
    await this.field("Survey Date *").fill("2026-12-21");
    await this.page.getByRole("checkbox", { name: "Campus" }).check();
    await this.page.getByRole("radio", { name: "Internet" }).check();
    await this.field("Likelihood of recommending this school *").selectOption("LIKELY");
  }
}
