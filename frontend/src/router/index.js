/**
 * Router Configuration
 * Defines all routes for the Student Survey Application
 * @author Yashaswini Tarigonda,Praharshitha Gatta
 * @date December 2024
 */

import { createRouter, createWebHistory } from "vue-router";
import HomePage from "@/views/HomePage.vue";
import SurveyForm from "@/views/SurveyForm.vue";
import SurveyList from "@/views/SurveyList.vue";
import { clearMessage } from "@/services/message";

const routes = [
  {
    path: "/",
    name: "HomePage",
    component: HomePage,
  },
  {
    path: "/survey",
    name: "SurveyForm",
    component: SurveyForm,
  },
  {
    path: "/survey/edit/:id",
    name: "EditSurvey",
    component: SurveyForm,
    props: true,
  },
  {
    path: "/surveys",
    name: "SurveyList",
    component: SurveyList,
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// An old message should not follow the person to the next page.
router.afterEach(clearMessage);

export default router;
