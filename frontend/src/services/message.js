/**
 * One message shown at the top of the page, such as "Survey submitted".
 * It lives outside any component so it is still there after moving to another page.
 */

import { ref } from "vue";

export const message = ref(null);

export const showSuccess = (text) =>
  (message.value = { text, type: "success" });
export const showError = (text) => (message.value = { text, type: "error" });
export const clearMessage = () => (message.value = null);
