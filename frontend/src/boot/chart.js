import { Chart, registerables } from 'chart.js'

export default async () => {
  Chart.register(...registerables)
}
