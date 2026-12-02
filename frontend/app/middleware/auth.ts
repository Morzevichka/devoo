import { useAuth } from '~/composables/useAuth'

export default defineNuxtRouteMiddleware(async () => {
  const user = await useAuth().restore()
  if (!user) return navigateTo('/login')
})
