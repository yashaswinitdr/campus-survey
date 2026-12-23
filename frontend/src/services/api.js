/**
 * API Service Configuration
 * Handles all HTTP requests to the backend server
 * @author Yashaswini Tarigonda, Praharshitha Gatta
 * @date December 2024
 */

import axios from "axios";

const apiClient = axios.create({
  baseURL: "http://localhost:8085/api",
  headers: {
    "Content-Type": "application/json",
  },
});

export default {
  getSurveys() {
    return apiClient.get("/surveys");
  },
  getSurvey(id) {
    return apiClient.get(`/surveys/${id}`);
  },
  createSurvey(survey) {
    return apiClient.post("/surveys", survey);
  },
  updateSurvey(id, survey) {
    return apiClient.put(`/surveys/${id}`, survey);
  },
  deleteSurvey(id) {
    return apiClient.delete(`/surveys/${id}`);
  },
};
