import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const pageTitle = ref('')

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setPageTitle(title) {
    pageTitle.value = title
    document.title = title ? `${title} - OJcoder` : 'OJcoder'
  }

  return { sidebarCollapsed, pageTitle, toggleSidebar, setPageTitle }
})
