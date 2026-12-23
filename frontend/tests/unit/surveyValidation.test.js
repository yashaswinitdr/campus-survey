import { describe, expect, it } from "vitest";
import { validateField } from "../../src/utils/surveyValidation";

describe("validateField", () => {
  it.each([
    ["firstName", "", "First name is required"],
    ["firstName", "   ", "First name is required"],
    ["zip", "1234", "ZIP must be 5 digits"],
    ["zip", "123456", "ZIP must be 5 digits"],
    ["zip", "12a45", "ZIP must be 5 digits"],
    ["phone", "555010000", "Phone must be 10 digits"],
    ["email", "not-an-email", "Invalid email format"],
    ["surveyDate", "", "Survey date is required"],
    ["interestSource", "", "Please choose one option"],
  ])("%s rejects %j", (field, value, message) => {
    expect(validateField(field, value)).toBe(message);
  });

  it.each([
    ["firstName", "Testy"],
    ["zip", "12345"],
    ["phone", "5550100000"],
    ["email", "testy@example.com"],
    ["comments", ""],
    ["comments", null],
  ])("%s accepts %j", (field, value) => {
    expect(validateField(field, value)).toBe("");
  });

  it("allows 255 characters but not 256", () => {
    expect(validateField("comments", "a".repeat(255))).toBe("");
    expect(validateField("comments", "a".repeat(256))).toBe(
      "Comments must be 255 characters or fewer"
    );
  });
});
