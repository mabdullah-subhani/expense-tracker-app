<template>
  <q-page class="flex flex-center">
    <q-card class="q-pa-md shadow-2 rounded-borders" style="width: 400px; max-width: 90vw">
      <q-card-section>
        <div class="text-h6 text-center">Login</div>
      </q-card-section>

      <q-form @submit.prevent="handleLogin" class="q-gutter-md">
        <!-- Username or Email -->
        <q-input v-model="form.login" label="Username or Email" outlined dense required />

        <!-- Password input with toggle -->
        <q-input
          v-model="form.password"
          label="Password"
          :type="hidePassword ? 'password' : 'text'"
          outlined
          dense
          required
        >
          <template v-slot:append>
            <q-icon
              :name="hidePassword ? 'visibility_off' : 'visibility'"
              class="cursor-pointer"
              @click="hidePassword = !hidePassword"
            />
          </template>
        </q-input>

        <!-- Error Message -->
        <div v-if="error" class="text-negative text-caption">{{ error }}</div>

        <q-btn
          label="Login"
          type="submit"
          color="primary"
          class="full-width"
          :loading="userStore.loading"
        />
      </q-form>

      <q-card-section class="text-center q-mt-md">
        <span>Don’t have an account? </span>
        <q-btn flat color="primary" label="Sign Up" @click="$router.push('/register')" />
      </q-card-section>
    </q-card>
  </q-page>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from 'src/stores/user-store'

const router = useRouter()
const userStore = useUserStore()

const form = ref({ login: '', password: '' })
const error = ref(null)
const hidePassword = ref(true)

const handleLogin = async () => {
  error.value = null
  try {
    await userStore.login(form.value)
    router.push('/app/dashboard')
  } catch (err) {
    error.value = err || 'Login failed'
  }
}
</script>
