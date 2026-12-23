/**
 * Survey validation rules.
 * These match the backend rules in SurveyForm.java. The backend still checks
 * everything again, because a request can be sent without using this form.
 */

const MAX_LENGTH = 255;

const required = (message) => (value) => value.trim() ? "" : message;

const pattern = (regex, message) => (value) => regex.test(value) ? "" : message;

const maxLength = (label) => (value) =>
  value.length <= MAX_LENGTH
    ? ""
    : `${label} must be ${MAX_LENGTH} characters or fewer`;

const requiredText = (label) => [
  required(`${label} is required`),
  maxLength(label),
];

// Rules run in order and the first message found is shown.
const rules = {
  firstName: requiredText("First name"),
  lastName: requiredText("Last name"),
  streetAddress: requiredText("Street address"),
  city: requiredText("City"),
  state: requiredText("State"),
  zip: [
    required("ZIP is required"),
    pattern(/^\d{5}$/, "ZIP must be 5 digits"),
  ],
  phone: [
    required("Phone number is required"),
    pattern(/^\d{10}$/, "Phone must be 10 digits"),
  ],
  email: [
    ...requiredText("Email"),
    pattern(/^[^\s@]+@[^\s@]+$/, "Invalid email format"),
  ],
  surveyDate: [required("Survey date is required")],
  interestSource: [required("Please choose one option")],
  likelihood: [required("Please choose one option")],
  comments: [maxLength("Comments")],
};

/** Names of all fields that have rules. */
export const validatedFields = Object.keys(rules);

/** Returns the error message for one field, or "" when it is valid. */
export function validateField(name, value) {
  for (const rule of rules[name]) {
    const message = rule(value ?? "");
    if (message) return message;
  }
  return "";
}
