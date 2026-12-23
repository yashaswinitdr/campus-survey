/** Page object for the list of surveys. Rows are found by email, so other data does not matter. */
export class SurveyListPage {
  constructor(page) {
    this.page = page;
    this.heading = page.getByRole("heading", { name: "All Surveys" });
    this.deleteDialog = page.getByRole("dialog", { name: "Delete this survey?" });
  }

  row(email) {
    return this.page.getByRole("row").filter({ hasText: email });
  }

  async view(email) {
    await this.row(email).getByRole("button", { name: "View" }).click();
  }

  async edit(email) {
    await this.row(email).getByRole("button", { name: "Edit" }).click();
  }

  /** Opens the "Delete this survey?" dialog. */
  async openDelete(email) {
    await this.row(email).getByRole("button", { name: "Delete" }).click();
  }

  async confirmDelete() {
    await this.deleteDialog.getByRole("button", { name: "Delete" }).click();
  }
}
