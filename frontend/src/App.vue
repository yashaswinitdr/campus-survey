<template>
  <div class="container mx-auto p-4">
    <nav class="mb-8 bg-gray-100 p-4 rounded">
      <router-link to="/" class="mr-4 text-blue-600 hover:text-blue-800"
        >Home</router-link
      >
      <router-link to="/survey" class="mr-4 text-blue-600 hover:text-blue-800"
        >Take Survey</router-link
      >
      <router-link to="/surveys" class="text-blue-600 hover:text-blue-800"
        >View Surveys</router-link
      >
    </nav>
    <AppMessage />
    <!-- The key makes Vue build a fresh page for each address. Without it, the edit form
         is reused for a new survey and keeps the previous answers. -->
    <router-view :key="$route.path"></router-view>
  </div>
</template>

<script>
import AppMessage from "@/components/AppMessage.vue";

export default {
  name: "App",
  components: { AppMessage },
};
</script>
