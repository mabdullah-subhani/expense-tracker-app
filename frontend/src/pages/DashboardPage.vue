<template>
  <q-page padding>
    <!-- Welcome -->
    <div class="text-h5">Welcome, {{ userStore.user?.username || 'User' }} 👋</div>
    <div class="text-subtitle2 q-mt-sm">You’re logged in successfully!</div>
    <q-separator spaced class="q-mt-md" />

    <!-- Charts Row -->
    <div class="row q-col-gutter-md q-mt-md">
      <!-- Bar Chart -->
      <div class="col-6">
        <q-card class="q-pa-md">
          <div class="text-h6 q-mb-md">Monthly Expenses</div>
          <div
            v-if="monthlyExpenses.length && monthlyExpenses.some((m) => m.total > 0)"
            style="height: 280px; position: relative"
          >
            <canvas ref="barChart"></canvas>
          </div>
          <!-- 👇 Placeholder when no data -->
          <div v-else class="flex flex-center column text-grey q-my-lg" style="height: 200px">
            <q-icon name="bar_chart" size="48px" class="q-mb-sm" />
            <div>No expense data available</div>
          </div>
        </q-card>
      </div>

      <!-- Donut Chart -->
      <div class="col-6">
        <q-card class="q-pa-md">
          <div class="text-h6 q-mb-md">Top Expense Categories</div>

          <div
            v-if="topCategoriesData.length"
            style="
              display: flex;
              align-items: center;
              justify-content: space-between;
              height: 280px;
            "
          >
            <!-- Chart takes 70% width -->
            <div style="width: 70%; height: 92%">
              <canvas ref="donutChart"></canvas>
            </div>

            <!-- Legend takes 30% width -->
            <ul
              id="donutLegend"
              style="
                width: 28%;
                font-size: 13px;
                text-align: left;
                list-style: none;
                padding: 0;
                margin: 0;
              "
            ></ul>
          </div>

          <!-- 👇 Placeholder when no data -->
          <div v-else class="flex flex-center column text-grey q-my-lg" style="height: 200px">
            <q-icon name="pie_chart_outline" size="48px" class="q-mb-sm" />
            <div>No categories or expenses yet</div>
          </div>
        </q-card>
      </div>
    </div>

    <!-- Quick Stats -->
    <q-card class="q-pa-md q-mb-md">
      <div class="text-h6">Quick Stats</div>
      <div class="row q-col-gutter-md q-mt-sm">
        <div class="col-6">
          <div class="text-subtitle1">Total Expenses</div>
          <div class="text-h6 text-primary">{{ totalExpenses }} PKR</div>
        </div>
        <div class="col-6">
          <div class="text-subtitle1">Total Categories</div>
          <div class="text-h6 text-primary">{{ totalCategories }}</div>
        </div>
      </div>
    </q-card>

    <!-- Expenses & Highest Category Blocks -->
    <div class="row q-col-gutter-md q-mt-md">
      <!-- Expenses Card -->
      <div class="col-6">
        <q-card class="q-pa-md">
          <div class="row items-center justify-between">
            <div class="text-h6">Expenses</div>
            <q-select
              v-model="selectedExpenseRange"
              :options="rangeOptions"
              option-label="label"
              option-value="value"
              emit-value
              map-options
              dense
              outlined
              style="width: 180px"
            />
          </div>

          <div class="text-h6 text-primary q-mt-sm">{{ filteredExpensesTotal }} PKR</div>
          <div class="text-caption text-grey q-mt-xs">
            Showing from {{ formattedExpenseFrom }} to {{ formattedExpenseTo }}
          </div>
        </q-card>
      </div>

      <!-- Highest Expense Category Card -->
      <div class="col-6">
        <q-card class="q-pa-md">
          <div class="row items-center justify-between">
            <div class="text-h6">Highest Expense Category</div>
            <q-select
              v-model="selectedCategoryRange"
              :options="rangeOptions"
              option-label="label"
              option-value="value"
              emit-value
              map-options
              dense
              outlined
              style="width: 180px"
            />
          </div>

          <div class="text-h6 text-primary q-mt-sm">
            {{ highestCategoryInRange.category || 'N/A' }}
            ({{ highestCategoryInRange.total }} PKR)
          </div>
          <div class="text-caption text-grey q-mt-xs">
            Showing from {{ formattedCategoryFrom }} to {{ formattedCategoryTo }}
          </div>
        </q-card>
      </div>
    </div>

    <!-- View Expenses Button -->
    <q-btn
      label="View Expenses"
      color="primary"
      class="full-width q-mt-md"
      @click="$router.push('/app/expenses')"
    />
  </q-page>
</template>
<style>
#donutLegend {
  list-style: none;
  padding: 0;
  margin: 0;
}

#donutLegend li {
  display: flex;
  align-items: center;
  margin-bottom: 6px;
  font-size: 13px;
}

#donutLegend li span {
  display: inline-block;
  width: 14px;
  height: 14px;
  margin-right: 8px;
  border-radius: 3px;
}
</style>

<script setup>
// --- Imports ---
import { ref, watch, nextTick, computed, onMounted } from 'vue'
import { Chart, ArcElement, Tooltip, Legend } from 'chart.js'
Chart.register(ArcElement, Tooltip, Legend)
import {
  subDays,
  subWeeks,
  subMonths,
  subYears,
  startOfDay,
  endOfDay,
  parseISO,
  isValid,
  isSameMonth,
  format,
} from 'date-fns'

import { useUserStore } from 'src/stores/user-store'
import { useExpenseStore } from 'src/stores/expense-store'
import { useCategoryStore } from 'src/stores/category-store'

// --- Stores ---
const barChart = ref(null)
const donutChart = ref(null)
let barInstance = null
let donutInstance = null
const userStore = useUserStore()
const expenseStore = useExpenseStore()
const categoryStore = useCategoryStore()

// --- Compute Monthly Totals for Last 6 Months ---
const monthlyExpenses = computed(() => {
  const today = new Date()
  const expenses = expenseStore.expenses || []
  const months = []

  // Get last 6 months
  for (let i = 5; i >= 0; i--) {
    const monthDate = subMonths(today, i)
    const monthLabel = format(monthDate, 'MMM yyyy')
    const total = expenses
      .filter((e) => {
        const expDate = e.date ? parseISO(e.date) : null
        return expDate && isSameMonth(expDate, monthDate)
      })
      .reduce((sum, e) => sum + Number(e.amount || 0), 0)
    months.push({ label: monthLabel, total })
  }

  return months
})

// --- Watch for Data Changes to Render Bar Chart ---
watch(monthlyExpenses, (data) => {
  if (!data.length) return

  const labels = data.map((m) => m.label)
  const values = data.map((m) => m.total)

  const config = {
    type: 'bar',
    data: {
      labels,
      datasets: [
        {
          label: 'Expenses (PKR)',
          data: values,
          backgroundColor: '#42A5F5',
          borderRadius: 6,
        },
      ],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      animation: {
        duration: 1500, // in ms
        easing: 'bounce',
      },
      plugins: {
        legend: { display: false },
      },
      scales: {
        y: {
          beginAtZero: true,
          ticks: {
            callback: (value) => `${value} PKR`,
          },
        },
      },
    },
  }

  if (barInstance) barInstance.destroy()
  barInstance = new Chart(barChart.value, config)
})

// --- Fetch Expenses and Initialize ---
onMounted(async () => {
  await expenseStore.fetchExpenses()
})

// Compute category totals
const topCategoriesData = computed(() => {
  const expenses = expenseStore.expenses
  const categories = categoryStore.categories

  if (!expenses.length || !categories.length) return []

  // Sum by category
  const categoryTotals = categories.map((cat) => {
    const total = expenses
      .filter((e) => e.category === cat.name)
      .reduce((sum, e) => sum + Number(e.amount || 0), 0)
    return { name: cat.name, total }
  })

  // Sort and take top 5
  return categoryTotals
    .sort((a, b) => b.total - a.total)
    .slice(0, 5)
    .filter((c) => c.total > 0)
})

// Watch or update chart whenever data changes
watch(topCategoriesData, async (data) => {
  if (!data.length) return

  const labels = data.map((d) => d.name)
  const values = data.map((d) => d.total)
  const total = values.reduce((sum, v) => sum + v, 0)
  const percentages = values.map((v) => ((v / total) * 100).toFixed(1))
  const colors = ['#42A5F5', '#66BB6A', '#FFA726', '#AB47BC', '#FF7043']

  if (donutInstance) donutInstance.destroy()

  // 👇 Create chart with empty data first
  donutInstance = new Chart(donutChart.value, {
    type: 'doughnut',
    data: {
      labels,
      datasets: [
        {
          data: [0, 0, 0, 0, 0], // start from 0 values
          backgroundColor: colors,
          hoverOffset: 10,
        },
      ],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      animation: {
        animateRotate: true,
        animateScale: true,
        duration: 2000,
        easing: 'bounce',
      },
      plugins: {
        legend: { display: false },
        tooltip: {
          callbacks: {
            label: (context) =>
              `${context.label}: ${percentages[context.dataIndex]}% (${context.formattedValue} PKR)`,
          },
        },
      },
    },
  })

  // 👇 Update to real data after a short delay to trigger animation
  setTimeout(() => {
    donutInstance.data.datasets[0].data = values
    donutInstance.update()
  }, 200)

  await nextTick()
  const legendContainer = document.getElementById('donutLegend')
  if (legendContainer) {
    legendContainer.innerHTML = labels
      .map(
        (label, i) =>
          `<li><span style="background-color:${colors[i]}"></span>${label} - ${percentages[i]}%</li>`,
      )
      .join('')
  }
})

// --- Range Options ---
const rangeOptions = [
  { label: 'Last Day', value: 1 },
  { label: 'Last Week', value: 7 },
  { label: 'Last Month', value: 30 },
  { label: 'Last 3 Months', value: 90 },
  { label: 'Last Year', value: 365 },
]

// --- Selected Filters (store the numeric value directly) ---
const selectedExpenseRange = ref(30) // Default: Last Month
const selectedCategoryRange = ref(365) // Default: Last Year

// --- Fetch on mount ---
async function fetchData() {
  await Promise.all([expenseStore.fetchExpenses(), categoryStore.fetchCategories()])
}
onMounted(fetchData)

// --- Quick Stats ---
const totalExpenses = computed(() =>
  expenseStore.expenses.reduce((sum, e) => sum + Number(e.amount || 0), 0),
)
const totalCategories = computed(() => categoryStore.categories.length)

// --- Helper: Parse date safely ---
function parseDate(date) {
  if (!date) return null
  const parsed = typeof date === 'string' ? parseISO(date) : new Date(date)
  return isValid(parsed) ? parsed : null
}

// --- Range Start Helper ---
function getRangeStart(days) {
  const today = new Date()
  switch (days) {
    case 1:
      return startOfDay(subDays(today, 1)) // Last Day
    case 7:
      return subWeeks(today, 1) // Last Week
    case 30:
      return subMonths(today, 1) // Last Month
    case 90:
      return subMonths(today, 3) // Last 3 Months
    case 365:
      return subYears(today, 1) // Last Year
    default:
      return subMonths(today, 1)
  }
}

// --- Filter by Range ---
function filterExpensesByRange(days) {
  const today = endOfDay(new Date())
  const fromDate = getRangeStart(days)
  return expenseStore.expenses.filter((e) => {
    const expDate = parseDate(e.date)
    return expDate && expDate >= fromDate && expDate <= today
  })
}

// --- Computed: Reactive Filters ---
const filteredExpenses = computed(() => filterExpensesByRange(selectedExpenseRange.value))
const filteredExpensesTotal = computed(() =>
  filteredExpenses.value.reduce((sum, e) => sum + Number(e.amount || 0), 0),
)

const highestCategoryInRange = computed(() => {
  const filtered = filterExpensesByRange(selectedCategoryRange.value)
  if (!filtered.length || !categoryStore.categories.length) return { category: 'N/A', total: 0 }

  const categoryTotals = categoryStore.categories.map((cat) => {
    const total = filtered
      .filter((e) => e.category === cat.name)
      .reduce((sum, e) => sum + Number(e.amount || 0), 0)
    return { category: cat.name, total }
  })

  return categoryTotals.reduce((max, curr) => (curr.total > max.total ? curr : max), {
    category: 'N/A',
    total: 0,
  })
})

// --- Computed: Formatted Dates ---
const formattedExpenseFrom = computed(() =>
  format(getRangeStart(selectedExpenseRange.value), 'MMM dd, yyyy'),
)
const formattedExpenseTo = computed(() => format(new Date(), 'MMM dd, yyyy'))

const formattedCategoryFrom = computed(() =>
  format(getRangeStart(selectedCategoryRange.value), 'MMM dd, yyyy'),
)
const formattedCategoryTo = computed(() => format(new Date(), 'MMM dd, yyyy'))
</script>
