<template>
  <q-page padding>
    <div class="row items-center justify-between q-mb-md">
      <div class="text-h5">Expenses</div>
      <div>
        <q-btn flat label="Categories" @click="$router.push('/app/categories')" />
        <q-btn color="primary" label="Add" @click="$router.push('/app/expenses/add')" />
      </div>
    </div>

    <q-table
      :rows="expenses"
      :columns="columns"
      row-key="id"
      :loading="loading"
      flat
      bordered
      v-model:pagination="pagination"
    >
      <template v-slot:body-cell-category="props">
        <q-td :props="props">
          {{ props.row.category || '—' }}
        </q-td>
      </template>

      <template v-slot:body-cell-actions="props">
        <q-td align="center">
          <q-btn dense flat icon="edit" color="info" @click="goEdit(props.row.id)" />
          <q-btn dense flat icon="delete" color="negative" @click="confirmDelete(props.row.id)" />
        </q-td>
      </template>
    </q-table>
  </q-page>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useExpenseStore } from 'src/stores/expense-store'
import { useCategoryStore } from 'src/stores/category-store'
import { useQuasar } from 'quasar'
import { useRouter } from 'vue-router'

const router = useRouter()
const $q = useQuasar()

const expenseStore = useExpenseStore()
const categoryStore = useCategoryStore()

onMounted(async () => {
  await Promise.all([expenseStore.fetchExpenses(), categoryStore.fetchCategories()])
})

const loading = computed(() => expenseStore.loading)
const expenses = computed(() => expenseStore.expenses)

const columns = [
  { name: 'title', label: 'Title', field: 'title', align: 'center' },
  { name: 'amount', label: 'Amount', field: 'amount', align: 'center' },
  { name: 'category', label: 'Category', field: 'category', align: 'center' },
  { name: 'date', label: 'Date', field: 'date', align: 'center' },
  { name: 'actions', label: 'Actions', field: 'actions', align: 'center' },
]

// 👇 Add this pagination ref
const pagination = ref({
  page: 1,
  rowsPerPage: 10, // ✅ show 10 records per page by default
})

function goEdit(id) {
  router.push(`/app/expenses/${id}/edit`)
}

function confirmDelete(id) {
  $q.dialog({ title: 'Delete', message: 'Delete this expense?', cancel: true }).onOk(async () => {
    await expenseStore.deleteExpense(id)
  })
}
</script>
