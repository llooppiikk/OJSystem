<template>
  <div id="app-container">
    <AppHeader />
    <main>
      <router-view v-slot="{ Component }">
        <keep-alive include="ProblemDetail">
          <component :is="Component" />
        </keep-alive>
      </router-view>
    </main>
    <AppFooter />
  </div>
</template>

<script setup>
import AppHeader from './components/layout/AppHeader.vue'
import AppFooter from './components/layout/AppFooter.vue'
</script>

<style scoped>
#app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

main {
  flex: 1;
}
</style>
