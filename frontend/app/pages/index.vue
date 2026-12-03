<script setup lang="ts">
useHead({ title: 'Devoo — управление серверами' })

const { authUser, restore } = useAuth();

onMounted(() => {
  restore().catch(() => {});
});
</script>

<template>
  <header class="fixed inset-x-0 top-0 z-50 border-b border-border bg-background">
    <div class="index-container flex items-center justify-between min-h-16">
      <BrandLink />
      <UiButton v-if="!authUser" to="/login" variant="secondary" size="compact">Войти</UiButton>
      <UiButton v-else to="/dashboard" variant="secondary" size="compact">Начать</UiButton>
    </div>
  </header>
  <main class="index-container">
    <section class="flex min-h-dvh flex-col justify-center">
      <div class="grid gap-7 pb-10 pt-24 md:grid-cols-[1.35fr_1fr] md:gap-16 md:pb-16">
        <h1 class="max-w-3xl heading-display">Вся инфраструктура<br/> в одном окне.</h1>
        <div class="md:justify-self-end md:text-end">
          <p class="mb-5 max-w-sm leading-relaxed text-muted">
            Собирайте серверы в проекты, подключайтесь по SSH и управляйте программными компонентами из Devoo.
          </p>
          <UiButton v-if="!authUser" to="/register">Создать аккаунт</UiButton>
        </div>
      </div>
      <div class="relative isolate mb-16 pb-10">
        <div aria-hidden="true" class="absolute inset-x-0 bottom-0 -z-10 h-3/4 rounded-panel bg-aurora blur-xl">
        </div>
        <LandingInfraPreview />
      </div>
    </section>
  </main>
</template>
