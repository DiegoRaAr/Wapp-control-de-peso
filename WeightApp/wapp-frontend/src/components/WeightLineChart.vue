<script setup>
import {
  CategoryScale,
  Chart as ChartJS,
  Filler,
  Legend,
  LineElement,
  LinearScale,
  PointElement,
  Title,
  Tooltip
} from 'chart.js'
import { computed } from 'vue'
import { Line } from 'vue-chartjs'

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, Title, Tooltip, Legend, Filler)

const props = defineProps({
  weights: {
    type: Array,
    default: () => []
  }
})

const sortedWeights = computed(() =>
  [...props.weights].sort((a, b) => String(a.date).localeCompare(String(b.date)))
)

const chartData = computed(() => ({
  labels: sortedWeights.value.map((entry) => entry.date),
  datasets: [
    {
      label: 'Peso (kg)',
      data: sortedWeights.value.map((entry) => Number(entry.weight)),
      borderColor: '#4f46e5',
      backgroundColor: 'rgba(79, 70, 229, 0.15)',
      tension: 0.25,
      fill: true,
      pointRadius: 3
    }
  ]
}))

const chartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      display: false
    }
  },
  scales: {
    x: {
      ticks: {
        maxRotation: 0,
        minRotation: 0
      }
    }
  }
}
</script>

<template>
  <div class="chart-wrapper">
    <Line :data="chartData" :options="chartOptions" />
  </div>
</template>

<style scoped>
.chart-wrapper {
  width: 100%;
  min-height: 260px;
}
</style>
