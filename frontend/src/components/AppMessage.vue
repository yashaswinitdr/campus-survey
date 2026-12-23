<!--
  Shows the current message. It sticks to the top of the window, so it can be
  seen even when someone is at the bottom of the long survey form.
-->
<template>
  <div aria-live="polite" class="sticky top-4 z-40">
    <div
      v-if="message"
      class="mb-6 flex items-center justify-between rounded border p-4"
      :class="
        message.type === 'error'
          ? 'border-red-300 bg-red-50 text-red-800'
          : 'border-green-300 bg-green-50 text-green-800'
      "
    >
      <span>{{ message.text }}</span>
      <button
        type="button"
        aria-label="Dismiss message"
        class="ml-4 px-2 text-xl leading-none"
        @click="clearMessage"
      >
        &times;
      </button>
    </div>
  </div>
</template>

<script>
import { message, clearMessage } from "@/services/message";

export default {
  name: "AppMessage",
  setup() {
    return { message, clearMessage };
  },
};
</script>
