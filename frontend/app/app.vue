<script setup lang="ts">
useHead({
  htmlAttrs: { lang: 'ru' },
  link: [{ rel: 'icon', href: '/devoo.svg' }] 
})
</script>
<template>
    <div class="min-h-dvh bg-background font-sans text-foreground">
        <NuxtLayout>
            <NuxtPage />
        </NuxtLayout>
    </div>
</template>
