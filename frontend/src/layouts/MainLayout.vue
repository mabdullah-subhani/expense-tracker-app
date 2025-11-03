<template>
  <q-layout view="lHh Lpr lFf">
    <q-header elevated>
      <q-toolbar>
        <q-toolbar-title>Expense Tracker</q-toolbar-title>
        <div class="q-mx-md" v-if="user">{{ user.name || user.username }}</div>
        <q-btn flat dense round icon="logout" @click="logout" />
      </q-toolbar>
    </q-header>

    <q-drawer show-if-above bordered v-model="drawer" side="left">
      <q-list>
        <q-item clickable tag="a" to="/app/dashboard">
          <q-item-section avatar><q-icon name="dashboard" /></q-item-section>
          <q-item-section>Dashboard</q-item-section>
        </q-item>
        <q-item clickable tag="a" to="/app/expenses">
          <q-item-section avatar><q-icon name="list" /></q-item-section>
          <q-item-section>Expenses</q-item-section>
        </q-item>
        <q-item clickable tag="a" to="/app/categories">
          <q-item-section avatar><q-icon name="category" /></q-item-section>
          <q-item-section>Categories</q-item-section>
        </q-item>
        <q-item clickable tag="a" to="/app/profile">
          <q-item-section avatar><q-icon name="account_circle" /></q-item-section>
          <q-item-section>Profile</q-item-section>
        </q-item>
      </q-list>
    </q-drawer>

    <q-page-container>
      <router-view />
    </q-page-container>
  </q-layout>
</template>

<script setup>
import { ref } from 'vue'
import { useQuasar } from 'quasar'
import { useUserStore } from 'src/stores/user-store'
import { useRouter } from 'vue-router'

const $q = useQuasar()
const userStore = useUserStore()
const router = useRouter()
const drawer = ref(true)
const user = userStore.user

function logout() {
  $q.dialog({
    title: 'Confirm Logout',
    message: 'Are you sure you want to logout?',
    ok: {
      label: 'Yes, Logout',
      color: 'negative',
    },
    cancel: {
      label: 'Cancel',
    },
    persistent: true,
  })
    .onOk(() => {
      userStore.logout()
      router.push('/login')
    })
    .onCancel(() => {
      console.log('Logout cancelled')
    })
}
</script>
