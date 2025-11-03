<template>
  <q-page class="flex flex-center">
    <q-card class="q-pa-md shadow-2 rounded-borders" style="width: 400px; max-width: 90vw">
      <q-card-section>
        <div class="text-h6 text-center">Create Account</div>
      </q-card-section>

      <q-form @submit.prevent="handleRegister" class="q-gutter-md" ref="registerForm">
        <!-- Username -->
        <q-input
          ref="usernameInput"
          v-model="form.username"
          label="Username"
          outlined
          dense
          required
        />

        <!-- Email -->
        <q-input
          ref="emailInput"
          v-model="form.email"
          label="Email"
          type="email"
          outlined
          dense
          required
        />

        <!-- Password -->
        <q-input
          ref="passwordInput"
          v-model="form.password"
          label="Password"
          :type="hidePassword ? 'password' : 'text'"
          outlined
          dense
          required
          @input="updateStrength"
        >
          <template v-slot:append>
            <q-icon
              :name="hidePassword ? 'visibility_off' : 'visibility'"
              class="cursor-pointer"
              @click="hidePassword = !hidePassword"
            />
          </template>
        </q-input>

        <!-- Password Strength Meter -->
        <q-linear-progress
          v-if="strength.label"
          :value="strength.value"
          :color="strength.color"
          size="10px"
          class="rounded-borders q-mt-xs"
        />
        <div
          v-if="strength.label"
          class="text-caption text-center"
          :class="`text-${strength.color}`"
        >
          {{ strength.label }}
        </div>

        <!-- Confirm Password -->
        <q-input
          ref="confirmPasswordInput"
          v-model="form.confirmPassword"
          label="Confirm Password"
          :type="hideConfirmPassword ? 'password' : 'text'"
          outlined
          dense
          required
          autocomplete="off"
        >
          <template v-slot:append>
            <q-icon
              :name="hideConfirmPassword ? 'visibility_off' : 'visibility'"
              class="cursor-pointer"
              @click="hideConfirmPassword = !hideConfirmPassword"
            />
          </template>
        </q-input>

        <!-- Error -->
        <div v-if="error" class="text-negative text-caption">{{ error }}</div>

        <q-btn
          label="Register"
          type="submit"
          color="primary"
          class="full-width"
          :loading="userStore.loading"
          :disable="userStore.loading"
        />
      </q-form>

      <q-card-section class="text-center q-mt-md">
        <span>Already have an account? </span>
        <q-btn flat color="primary" label="Login" @click="$router.push('/login')" />
      </q-card-section>
    </q-card>
  </q-page>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useQuasar } from 'quasar'
import { useUserStore } from 'src/stores/user-store'
import { validatePassword, getPasswordStrength } from 'src/utils/validators'

const $q = useQuasar()
const router = useRouter()
const userStore = useUserStore()

const form = ref({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
})
const error = ref(null)
const hidePassword = ref(true)
const hideConfirmPassword = ref(true)
const strength = ref({ label: '', color: 'grey', value: 0 })

const registerForm = ref(null)
const usernameInput = ref(null)
const emailInput = ref(null)
const passwordInput = ref(null)
const confirmPasswordInput = ref(null)

const updateStrength = () => {
  strength.value = getPasswordStrength(form.value.password)
}

const handleRegister = async () => {
  error.value = null

  // Trim input values
  const username = form.value.username.trim()
  const email = form.value.email.trim()
  const password = form.value.password
  const confirmPassword = form.value.confirmPassword

  if (!username) {
    error.value = 'Username is required'
    usernameInput.value.focus()
    return
  }

  if (!email) {
    error.value = 'Email is required'
    emailInput.value.focus()
    return
  }

  if (!password) {
    error.value = 'Password is required'
    passwordInput.value.focus()
    return
  }

  if (password !== confirmPassword) {
    error.value = 'Passwords do not match'
    confirmPasswordInput.value.focus()
    $q.notify({ type: 'negative', message: error.value })
    return
  }

  if (!validatePassword(password)) {
    error.value = 'Password must include uppercase, lowercase, number, and special character'
    passwordInput.value.focus()
    $q.notify({ type: 'negative', message: error.value })
    return
  }

  try {
    await userStore.register({ username, email, password })

    router.push('/login')
  } catch (err) {
    // Clear passwords on error
    form.value.password = ''
    form.value.confirmPassword = ''
    error.value = err || 'Registration failed'
    $q.notify({ type: 'negative', message: error.value })
  }
}
</script>
