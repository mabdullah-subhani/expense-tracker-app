<template>
  <q-page padding>
    <div class="row justify-between items-center q-mb-md">
      <div class="text-h5">Categories</div>
      <q-btn color="primary" label="Add" @click="$router.push('/app/categories/add')" />
    </div>

    <q-table :rows="categories" :columns="cols" row-key="id" flat bordered>
      <template v-slot:body-cell-actions="props">
        <q-td align="center">
          <q-btn dense flat icon="edit" color="info" @click="edit(props.row.id)" />
          <q-btn dense flat icon="delete" color="negative" @click="confirmDelete(props.row.id)" />
        </q-td>
      </template>
    </q-table>
  </q-page>
</template>

<script setup>
import { onMounted, computed } from 'vue'
import { useCategoryStore } from 'src/stores/category-store'
import { useQuasar } from 'quasar'
import { useRouter } from 'vue-router'

const $q = useQuasar()
const store = useCategoryStore()
const router = useRouter()

onMounted(() => store.fetchCategories())
const categories = computed(() => store.categories)
const cols = [
  { name: 'name', label: 'Name', field: 'name', align: 'center' },
  { name: 'actions', label: 'Actions', field: 'actions', align: 'center' },
]

function edit(id) {
  router.push(`/app/categories/${id}/edit`)
}
function confirmDelete(id) {
  $q.dialog({
    title: 'Delete category',
    message:
      'Are you sure you want to delete this category? All expenses related to this category will also be permanently deleted.',
  }).onOk(async () => {
    await store.deleteCategory(id)
  })
}
</script>
