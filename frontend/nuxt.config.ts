// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  ssr: true,
  runtimeConfig: {
    apiInternalBase: 'http://localhost:8081/api',
    public: {
      apiBase: 'http://localhost:8081/api',
    },
  },
  modules: ['@nuxtjs/tailwindcss', '@nuxt/icon'],
  icon: { 
    size: '18px',
    mode: 'svg',
    provider: 'server',
    serverBundle: {
      collections: ['mdi']
    } 
  },
  tailwindcss: {
    cssPath: ["@/assets/css/main.css", {injectPosition: "first"}]
  },
  vite: {
    envDir: '../'
  },
  compatibilityDate: '2025-07-15',
  devtools: { enabled: true }
})
