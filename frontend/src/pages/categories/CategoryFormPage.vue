<template>
  <q-page padding>
    <q-card style="max-width: 600px">
      <q-card-section>
        <div class="text-h6">{{ isEdit ? 'Edit' : 'Add' }} Category</div>
      </q-card-section>
      <q-card-section>
        <q-form @submit.prevent="save">
          <q-input v-model="form.name" label="Name" outlined required />
          <div class="row justify-end q-mt-md">
            <q-btn flat label="Cancel" @click="$router.back()" />
            <q-btn color="primary" label="Save" type="submit" />
          </div>
        </q-form>
      </q-card-section>
    </q-card>
  </q-page>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useCategoryStore } from 'src/stores/category-store'
import { Notify } from 'quasar'

const route = useRoute()
const router = useRouter()
const store = useCategoryStore()
const id = route.params.id
const isEdit = Boolean(id)
const form = reactive({ name: '' })

onMounted(async () => {
  if (isEdit) {
    await store.fetchCategories()
    const c = store.categories.find((x) => `${x.id}` === `${id}`)
    if (c) form.name = c.name
  }
})

async function save() {
  try {
    if (isEdit) {
      await store.updateCategory(id, { name: form.name })
    } else {
      await store.addCategory({ name: form.name })
    }
    router.push('/app/categories')
  } catch (err) {
    console.error(err)
    Notify.create({ type: 'negative', message: 'Failed to save category' })
  }
}
</script>
