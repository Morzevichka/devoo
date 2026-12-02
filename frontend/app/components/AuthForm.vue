<script setup lang="ts">
const props = defineProps<{ register?: boolean }>();
const auth = useAuth();
const step = ref(1);
const busy = ref(false);
const error = ref("");
const draft = reactive({
  email: "",
  login: "",
  password: "",
  first_name: "",
  last_name: "",
});
const title = computed(() =>
  !props.register
    ? "Вход в Devoo"
    : step.value === 1
      ? "Создайте аккаунт"
      : "Как вас зовут?",
);

const heading = ref<HTMLElement>();

async function changeStep(next: number) {
  step.value = next;
  error.value = "";
  await nextTick();
  heading.value?.focus();
}

async function submit() {
  if (busy.value) return;
  if (props.register && step.value === 1) return changeStep(2);
  busy.value = true;
  error.value = "";

  try {
    if (props.register) {
      await auth.register({ ...draft });
    }
    else {
      await auth.login({ username: draft.login, password: draft.password });
    }
    draft.password = "";
    await navigateTo("/");
  } catch (cause) {
    const status = (cause as { response?: Response }).response?.status;
    error.value =
      status === 401
        ? "Проверьте логин и пароль."
        : status === 409
          ? "Этот логин или адрес уже используется."
          : status === 422 || status === 400
            ? "Проверьте введённые данные."
            : "Не удалось подключиться. Попробуйте ещё раз.";
  } finally {
    busy.value = false;
  }
}
</script>

<template>
  <AuthShell>
    <p 
      v-if="register" 
      class="mb-3 text-center text-ui text-muted">
      Шаг {{ step }} из 2
    </p>
    <h1
      ref="heading"
      tabindex="-1"
      class="mb-8 text-center"
    >
      {{ title }}
    </h1>
    <form class="form-stack" @submit.prevent="submit">
      <template v-if="step === 1">
        <UiField
          v-if="register"
          v-model.trim="draft.email"
          label="Электронная почта"
          name="email"
          type="email"
          autocomplete="email"
          placeholder="name@company.com"
        />
        <UiField
          v-model.trim="draft.login"
          :label="register ? 'Логин' : 'Почта или логин'"
          name="login"
          autocomplete="username"
        />
        <UiField
          v-model="draft.password"
          label="Пароль"
          name="password"
          type="password"
          :autocomplete="register ? 'new-password' : 'current-password'"
        />
      </template>
      <div v-else class="form-stack">
        <UiField
          v-model.trim="draft.first_name"
          label="Имя"
          name="first_name"
          autocomplete="given-name"
        />
        <UiField
          v-model.trim="draft.last_name"
          label="Фамилия"
          name="last_name"
          autocomplete="family-name"
        />
      </div>
      <p
        v-if="error"
        role="alert"
        class="form-error"
      >
        {{ error }}
      </p>
      <UiButton type="submit" :disabled="busy">
        {{
          busy
          ? "Подождите…"
          : !register
            ? "Войти"
            : step === 1
              ? "Продолжить"
              : "Создать аккаунт"
        }}
      </UiButton>
      <UiButton
        variant="ghost"
        v-if="step === 2"
        type="button"
        :disabled="busy"
        @click="changeStep(1)"
      >
        Назад к данным аккаунта
      </UiButton>
    </form>
    <template #footer
      >{{ register ? "Уже есть аккаунт?" : "Впервые в Devoo?" }}
      <NuxtLink
        :to="register ? '/login' : '/register'"
        class="font-medium text-foreground underline underline-offset-4"
        >{{ register ? "Войти" : "Создать аккаунт" }}</NuxtLink
      >
    </template>
  </AuthShell>
</template>
