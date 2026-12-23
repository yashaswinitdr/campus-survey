<!--
  Survey List Component
  Displays and manages all submitted surveys
  @author Yashaswini Tarigonda, Praharshitha Gatta
  Features:
  - CRUD operations
  - Data table display
  - Modal dialogs
  - Responsive design
-->

<template>
  <div>
    <h2 class="text-2xl font-bold mb-6">All Surveys</h2>
    <p v-if="isLoading">Loading surveys…</p>
    <div v-else-if="loadFailed">
      <p class="mb-4">The surveys could not be loaded.</p>
      <button
        type="button"
        class="px-4 py-2 bg-blue-500 text-white rounded"
        @click="fetchSurveys"
      >
        Try again
      </button>
    </div>
    <p v-else-if="surveys.length === 0">
      No surveys yet.
      <router-link to="/survey" class="text-blue-600 hover:text-blue-800"
        >Take the first one</router-link
      >
    </p>
    <div v-else class="overflow-x-auto">
      <table class="min-w-full bg-white border">
        <thead>
          <tr>
            <th class="border p-2">Name</th>
            <th class="border p-2">Email</th>
            <th class="border p-2">Date</th>
            <th class="border p-2">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="survey in surveys" :key="survey.id">
            <td class="border p-2">
              {{ survey.firstName }} {{ survey.lastName }}
            </td>
            <td class="border p-2">{{ survey.email }}</td>
            <td class="border p-2">{{ survey.surveyDate }}</td>
            <td class="border p-2">
              <button
                @click="viewSurvey(survey)"
                class="mr-2 px-3 py-1 bg-blue-500 text-white rounded"
              >
                View
              </button>
              <button
                @click="editSurvey(survey.id)"
                class="mr-2 px-3 py-1 bg-green-500 text-white rounded"
              >
                Edit
              </button>
              <button
                @click="surveyToDelete = survey"
                class="px-3 py-1 bg-red-500 text-white rounded"
              >
                Delete
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <ConfirmDialog
      v-if="surveyToDelete"
      title="Delete this survey?"
      :busy="isDeleting"
      @confirm="deleteSurvey"
      @cancel="surveyToDelete = null"
    >
      The survey from {{ surveyToDelete.firstName }}
      {{ surveyToDelete.lastName }} will be deleted. This cannot be undone.
    </ConfirmDialog>

    <!-- View Survey Modal -->
    <div
      v-if="selectedSurvey"
      class="fixed inset-0 flex items-center justify-center z-50"
    >
      <div class="fixed inset-0 bg-black opacity-50"></div>
      <div class="relative bg-white rounded-lg p-8 max-w-2xl w-full mx-4">
        <h3 class="text-xl font-bold mb-4">Survey Details</h3>
        <div class="grid grid-cols-2 gap-4">
          <div><strong>First Name:</strong> {{ selectedSurvey.firstName }}</div>
          <div><strong>Last Name:</strong> {{ selectedSurvey.lastName }}</div>
          <div>
            <strong>Street Address:</strong> {{ selectedSurvey.streetAddress }}
          </div>
          <div><strong>City:</strong> {{ selectedSurvey.city }}</div>
          <div><strong>State:</strong> {{ selectedSurvey.state }}</div>
          <div><strong>ZIP:</strong> {{ selectedSurvey.zip }}</div>
          <div><strong>Phone:</strong> {{ selectedSurvey.phone }}</div>
          <div><strong>Email:</strong> {{ selectedSurvey.email }}</div>
          <div>
            <strong>Survey Date:</strong> {{ selectedSurvey.surveyDate }}
          </div>
          <div>
            <strong>Liked Most:</strong>
            {{ selectedSurvey.likedMost?.join(", ") }}
          </div>
          <div>
            <strong>Interest Source:</strong>
            {{ selectedSurvey.interestSource }}
          </div>
          <div>
            <strong>Likelihood:</strong> {{ selectedSurvey.likelihood }}
          </div>
          <div class="col-span-2">
            <strong>Comments:</strong>
            {{ selectedSurvey.comments || "No comments" }}
          </div>
        </div>
        <div class="flex justify-end mt-6">
          <button
            @click="selectedSurvey = null"
            class="px-4 py-2 bg-gray-500 text-white rounded"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import api from "@/services/api";
import ConfirmDialog from "@/components/ConfirmDialog.vue";
import { clearMessage, showError, showSuccess } from "@/services/message";

export default {
  name: "SurveyList",
  components: { ConfirmDialog },
  setup() {
    const router = useRouter();
    const surveys = ref([]);
    const selectedSurvey = ref(null);
    const surveyToDelete = ref(null);
    const isLoading = ref(true);
    const loadFailed = ref(false);
    const isDeleting = ref(false);

    const fetchSurveys = async () => {
      try {
        const response = await api.getSurveys();
        surveys.value = response.data;
        loadFailed.value = false;
      } catch (error) {
        console.error("Error fetching surveys:", error);
        loadFailed.value = true;
      } finally {
        isLoading.value = false;
      }
    };

    const viewSurvey = (survey) => {
      selectedSurvey.value = survey;
    };

    const editSurvey = (id) => {
      router.push(`/survey/edit/${id}`);
    };

    const deleteSurvey = async () => {
      clearMessage();
      isDeleting.value = true;
      try {
        await api.deleteSurvey(surveyToDelete.value.id);
        showSuccess("Survey deleted.");
      } catch (error) {
        console.error("Error deleting survey:", error);
        showError("The survey could not be deleted. Please try again.");
      }
      // Reload either way: the delete may have failed because it was already gone.
      await fetchSurveys();
      isDeleting.value = false;
      surveyToDelete.value = null;
    };

    onMounted(fetchSurveys);

    return {
      surveys,
      selectedSurvey,
      surveyToDelete,
      isLoading,
      loadFailed,
      isDeleting,
      fetchSurveys,
      viewSurvey,
      editSurvey,
      deleteSurvey,
    };
  },
};
</script>
