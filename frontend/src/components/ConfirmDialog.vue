<!--
  Asks for a yes or no. The browser's own <dialog> element keeps keyboard focus
  inside it and closes on Escape, so that does not have to be written by hand.
-->
<template>
  <dialog
    ref="dialogElement"
    aria-labelledby="confirm-title"
    class="w-full max-w-md rounded-lg p-8 backdrop:bg-black/50"
    @cancel.prevent="cancel"
  >
    <h3 id="confirm-title" class="mb-4 text-xl font-bold">{{ title }}</h3>
    <p class="mb-6"><slot></slot></p>
    <div class="flex justify-end space-x-4">
      <button
        type="button"
        :disabled="busy"
        class="px-4 py-2 bg-gray-500 text-white rounded disabled:opacity-50"
        @click="cancel"
      >
        Cancel
      </button>
      <button
        type="button"
        :disabled="busy"
        class="px-4 py-2 bg-red-500 text-white rounded disabled:opacity-50"
        @click="$emit('confirm')"
      >
        {{ busy ? "Deleting…" : "Delete" }}
      </button>
    </div>
  </dialog>
</template>

<script>
import { ref, onMounted, onBeforeUnmount } from "vue";

export default {
  name: "ConfirmDialog",
  props: {
    title: { type: String, required: true },
    busy: { type: Boolean, default: false },
  },
  emits: ["confirm", "cancel"],
  setup(props, { emit }) {
    const dialogElement = ref(null);
    onMounted(() => dialogElement.value.showModal());
    onBeforeUnmount(() => dialogElement.value.close());

    const cancel = () => {
      if (!props.busy) emit("cancel");
    };

    return { dialogElement, cancel };
  },
};
</script>
