<template>
  <main class="grid min-h-dvh bg-surface p-2 lg:grid-cols-2">
    <section
      class="grid grid-rows-[auto_1fr_auto] ui-panel px-6 py-8 sm:px-12"
    >
      <header class="text-center">
        <BrandLink />
      </header>
      <div class="mx-auto w-full max-w-sm self-center py-10">
        <slot />
      </div>
      <footer class="text-center text-ui text-muted">
        <slot name="footer" />
      </footer>
    </section>
    <aside
      class="relative isolate hidden flex-col items-center justify-center overflow-hidden lg:flex"
    >
      <div
        class="absolute inset-x-8 top-1/3 -z-10 h-1/3 rounded-full bg-aurora blur-3xl"
      ></div>
      <img
        src="/ssh-fold.svg"
        width="360"
        height="360"
        alt=""
        class="w-1/2 max-w-sm"
      />
    </aside>
  </main>
</template>
