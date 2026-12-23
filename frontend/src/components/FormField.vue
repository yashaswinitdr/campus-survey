<!--
  One form field: a label, the input passed in as slot content, and its error.
  The error line always takes up space, so the page does not jump when a message
  appears (a jump could move the Submit button away from the mouse mid-click).
-->
<template>
  <div>
    <label :for="name" class="block mb-1">{{ label }}</label>
    <slot></slot>
    <p
      :id="`${name}-error`"
      aria-live="polite"
      class="min-h-[1.25rem] text-sm text-red-600"
    >
      {{ error }}
    </p>
  </div>
</template>

<script>
export default {
  name: "FormField",
  props: {
    name: { type: String, required: true },
    label: { type: String, required: true },
    error: { type: String, default: "" },
  },
};
</script>
