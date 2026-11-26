import { reactive } from 'vue'

export const authState = reactive({
  user: null,
  initialized: false,
  loading: false
})

