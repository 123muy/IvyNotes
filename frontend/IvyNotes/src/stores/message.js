import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useMessageStore = defineStore('message', () => {
  const unreadCount = ref(0)

  function setUnreadCount(count) {
    unreadCount.value = count
  }

  return { unreadCount, setUnreadCount }
})
