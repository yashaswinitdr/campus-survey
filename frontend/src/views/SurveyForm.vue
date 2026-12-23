<!--
  Student Survey Form Component
  Handles creation and editing of student surveys
  @author Yashaswini Tarigonda and Praharshitha Gatta
  Features:
  - Form validation
  - Dynamic form elements
  - Real-time data binding
  - Error handling
-->

<template>
  <div class="max-w-2xl mx-auto">
    <h2 class="text-2xl font-bold mb-6">
      {{ isEditing ? "Edit Survey" : "Student Survey Form" }}
    </h2>
    <p v-if="isLoading">Loading survey…</p>
    <form
      v-else
      ref="formElement"
      novalidate
      @submit.prevent="submitSurvey"
      class="space-y-4"
    >
      <!-- Personal Information -->
      <div class="grid grid-cols-2 gap-4">
        <FormField
          name="firstName"
          label="First Name *"
          :error="shownError('firstName')"
        >
          <input v-model="survey.firstName" v-bind="fieldAttrs('firstName')" />
        </FormField>
        <FormField
          name="lastName"
          label="Last Name *"
          :error="shownError('lastName')"
        >
          <input v-model="survey.lastName" v-bind="fieldAttrs('lastName')" />
        </FormField>
      </div>

      <!-- Address -->
      <FormField
        name="streetAddress"
        label="Street Address *"
        :error="shownError('streetAddress')"
      >
        <input
          v-model="survey.streetAddress"
          v-bind="fieldAttrs('streetAddress')"
        />
      </FormField>

      <div class="grid grid-cols-3 gap-4">
        <FormField name="city" label="City *" :error="shownError('city')">
          <input v-model="survey.city" v-bind="fieldAttrs('city')" />
        </FormField>
        <FormField name="state" label="State *" :error="shownError('state')">
          <input v-model="survey.state" v-bind="fieldAttrs('state')" />
        </FormField>
        <FormField name="zip" label="ZIP *" :error="shownError('zip')">
          <input
            v-model="survey.zip"
            placeholder="12345"
            v-bind="fieldAttrs('zip')"
          />
        </FormField>
      </div>

      <!-- Contact -->
      <div class="grid grid-cols-2 gap-4">
        <FormField name="phone" label="Phone *" :error="shownError('phone')">
          <input
            v-model="survey.phone"
            placeholder="1234567890"
            v-bind="fieldAttrs('phone')"
          />
        </FormField>
        <FormField name="email" label="Email *" :error="shownError('email')">
          <input
            v-model="survey.email"
            type="email"
            v-bind="fieldAttrs('email')"
          />
        </FormField>
      </div>

      <!-- Survey Date -->
      <FormField
        name="surveyDate"
        label="Survey Date *"
        :error="shownError('surveyDate')"
      >
        <input
          v-model="survey.surveyDate"
          type="date"
          v-bind="fieldAttrs('surveyDate')"
        />
      </FormField>

      <!-- Liked Most -->
      <div>
        <label class="block mb-2"
          >What did you like most about the campus?</label
        >
        <div class="space-y-2">
          <div v-for="option in likedMostOptions" :key="option">
            <label class="inline-flex items-center">
              <input
                type="checkbox"
                v-model="survey.likedMost"
                :value="option"
                class="mr-2"
              />
              {{ option }}
            </label>
          </div>
        </div>
      </div>

      <!-- Interest Source -->
      <div>
        <p id="interestSource-label" class="mb-2">
          How did you become interested in the university? *
        </p>
        <div
          id="interestSource"
          role="radiogroup"
          tabindex="-1"
          aria-labelledby="interestSource-label"
          aria-describedby="interestSource-error"
          :aria-invalid="!!shownError('interestSource')"
          class="space-y-2"
          @focusout="touched.interestSource = true"
        >
          <div v-for="option in interestOptions" :key="option">
            <label class="inline-flex items-center">
              <input
                type="radio"
                name="interestSource"
                v-model="survey.interestSource"
                :value="option"
                class="mr-2"
              />
              {{
                option === "FRIENDS"
                  ? "Friends"
                  : option === "TELEVISION"
                  ? "Television"
                  : option === "INTERNET"
                  ? "Internet"
                  : "Other"
              }}
            </label>
          </div>
        </div>
        <p
          id="interestSource-error"
          aria-live="polite"
          class="min-h-[1.25rem] text-sm text-red-600"
        >
          {{ shownError("interestSource") }}
        </p>
      </div>

      <!-- Likelihood -->
      <FormField
        name="likelihood"
        label="Likelihood of recommending this school *"
        :error="shownError('likelihood')"
      >
        <select v-model="survey.likelihood" v-bind="fieldAttrs('likelihood')">
          <option value="">Select an option</option>
          <option
            v-for="option in likelihoodOptions"
            :key="option"
            :value="option"
          >
            {{
              option === "VERY_LIKELY"
                ? "Very Likely"
                : option === "LIKELY"
                ? "Likely"
                : "Unlikely"
            }}
          </option>
        </select>
      </FormField>

      <!-- Comments -->
      <FormField
        name="comments"
        label="Additional Comments"
        :error="shownError('comments')"
      >
        <textarea
          v-model="survey.comments"
          rows="4"
          v-bind="fieldAttrs('comments')"
        ></textarea>
      </FormField>

      <!-- Buttons -->
      <div class="flex justify-end space-x-4">
        <button
          type="button"
          @click="cancelEdit"
          class="px-6 py-2 bg-gray-500 text-white rounded hover:bg-gray-600"
        >
          {{ isEditing ? "Cancel Edit" : "Reset" }}
        </button>
        <button
          type="submit"
          :disabled="isSaving"
          class="px-6 py-2 bg-blue-500 text-white rounded hover:bg-blue-600 disabled:opacity-50"
        >
          {{
            isSaving ? "Saving…" : isEditing ? "Save Changes" : "Submit Survey"
          }}
        </button>
      </div>
    </form>
  </div>
</template>

<script>
import { ref, computed, nextTick, onMounted, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import api from "@/services/api";
import { clearMessage, showError, showSuccess } from "@/services/message";
import FormField from "@/components/FormField.vue";
import { validateField, validatedFields } from "@/utils/surveyValidation";

export default {
  name: "SurveyForm",
  components: { FormField },
  setup() {
    const route = useRoute();
    const router = useRouter();
    const isEditing = computed(() => !!route.params.id);
    const isLoading = ref(isEditing.value);
    const isSaving = ref(false);

    const survey = ref({
      firstName: "",
      lastName: "",
      streetAddress: "",
      city: "",
      state: "",
      zip: "",
      phone: "",
      email: "",
      surveyDate: "",
      likedMost: [],
      interestSource: "",
      likelihood: "",
      comments: "",
    });

    const likedMostOptions = [
      "Students",
      "Location",
      "Campus",
      "Atmosphere",
      "Dorm Rooms",
      "Sports",
    ];

    const interestOptions = ["FRIENDS", "TELEVISION", "INTERNET", "OTHER"];
    const likelihoodOptions = ["VERY_LIKELY", "LIKELY", "UNLIKELY"];

    const formElement = ref(null);
    // Fields the person has visited. Errors stay hidden until then, so a new
    // form does not open covered in red messages.
    const touched = ref({});
    // Messages sent back by the backend, by field name.
    const serverErrors = ref({});

    // Recalculated by Vue on every keystroke, because it reads survey.value.
    const errors = computed(() =>
      Object.fromEntries(
        validatedFields.map((name) => [
          name,
          validateField(name, survey.value[name]) || serverErrors.value[name],
        ])
      )
    );

    const shownError = (name) =>
      (touched.value[name] && errors.value[name]) || "";

    // Attributes shared by every text input, select and textarea.
    const fieldAttrs = (name) => ({
      id: name,
      class: [
        "w-full border p-2 rounded",
        shownError(name) ? "border-red-500" : "",
      ],
      "aria-invalid": !!shownError(name),
      "aria-describedby": `${name}-error`,
      onBlur: () => (touched.value[name] = true),
    });

    const showAllErrors = async () => {
      validatedFields.forEach((name) => (touched.value[name] = true));
      await nextTick();
      formElement.value?.querySelector('[aria-invalid="true"]')?.focus();
    };

    // Backend messages are out of date once the person edits the form.
    watch(survey, () => (serverErrors.value = {}), { deep: true });

    onMounted(async () => {
      if (isEditing.value) {
        try {
          const response = await api.getSurvey(route.params.id);
          if (response && response.data) {
            survey.value = response.data;
          }
        } catch (error) {
          console.error("Error loading survey:", error);
          await router.push("/surveys");
          showError("That survey could not be loaded.");
        } finally {
          isLoading.value = false;
        }
      }
    });

    const submitSurvey = async () => {
      // A second click while saving must not create a second survey.
      if (isSaving.value) return;
      clearMessage();
      if (validatedFields.some((name) => errors.value[name])) {
        await showAllErrors();
        return;
      }

      isSaving.value = true;
      try {
        if (isEditing.value) {
          await api.updateSurvey(route.params.id, survey.value);
        } else {
          await api.createSurvey(survey.value);
        }

        // Moving to a new page clears the message, so show it after the move.
        const text = isEditing.value ? "Survey updated." : "Survey submitted.";
        await router.push("/surveys");
        showSuccess(text);
      } catch (error) {
        console.error("Error saving survey:", error);
        const fieldErrors = error.response?.data?.errors;
        if (error.response?.status === 400 && fieldErrors) {
          serverErrors.value = fieldErrors;
          await showAllErrors();
          return;
        }
        showError(
          "The survey could not be saved. Your answers are still here, so please try again."
        );
      } finally {
        isSaving.value = false;
      }
    };

    const cancelEdit = () => {
      if (isEditing.value) {
        router.push("/surveys");
      } else {
        Object.keys(survey.value).forEach((key) => {
          survey.value[key] = Array.isArray(survey.value[key]) ? [] : "";
        });
        touched.value = {};
      }
    };

    return {
      survey,
      likedMostOptions,
      interestOptions,
      likelihoodOptions,
      submitSurvey,
      cancelEdit,
      isEditing,
      isLoading,
      isSaving,
      formElement,
      touched,
      shownError,
      fieldAttrs,
    };
  },
};
</script>
