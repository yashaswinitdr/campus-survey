<!--
  Home Page Component
  Landing page for the Student Survey Application
  @author Yashaswini Tarigonda, Praharshitha Gatta
  @date December 2024
-->

/* eslint-disable vue/multi-word-component-names */
<template>
  <div class="text-center">
    <h1 class="text-3xl font-bold mb-6">Welcome to Student Survey System</h1>
    <p class="mb-4">Please select one of the following options:</p>
    <div class="space-x-4">
      <router-link
        to="/survey"
        class="inline-block bg-blue-500 text-white px-6 py-2 rounded hover:bg-blue-600"
      >
        Take Survey
      </router-link>
      <router-link
        to="/surveys"
        class="inline-block bg-green-500 text-white px-6 py-2 rounded hover:bg-green-600"
      >
        View All Surveys
      </router-link>
    </div>
  </div>
</template>

<script>
export default {
  name: "HomePage",
};
</script>
