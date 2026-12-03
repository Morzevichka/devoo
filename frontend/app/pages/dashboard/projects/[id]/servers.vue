<script setup lang="ts">
definePageMeta({ layout: 'dashboard', middleware: 'auth' })
useHead({ title: 'Серверы проекта — Devoo' })
</script>

<template>
  <section class="p-5 md:p-8">
    <h1>Серверы проекта</h1>
    <NuxtLink to="/dashboard/projects" class="mt-4 inline-block text-ui underline">Все проекты</NuxtLink>
  </section>
</template>
