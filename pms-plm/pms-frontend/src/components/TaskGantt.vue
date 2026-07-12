<template>
  <div class="gantt-container" ref="ganttRef"></div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps<{ tasks: any[] }>()
const ganttRef = ref<HTMLElement>()

function renderGantt() {
  if (!ganttRef.value) return
  const chart = echarts.init(ganttRef.value)
  const categories = props.tasks.map((t) => t.taskName)
  const data = props.tasks.map((t, i) => ({
    name: t.taskName,
    value: [i, new Date(t.startDate).getTime(), new Date(t.endDate).getTime(), t.progress || 0],
  }))
  chart.setOption({
    tooltip: { trigger: 'item' },
    grid: { left: 150, right: 30, top: 20, bottom: 20 },
    xAxis: { type: 'time', axisLabel: { formatter: '{MM}-{dd}' } },
    yAxis: { type: 'category', data: categories },
    series: [{
      type: 'custom', renderItem: (params: any, api: any) => {
        const catIdx = api.value(0)
        const start = api.coord([api.value(1), catIdx])
        const end = api.coord([api.value(2), catIdx])
        const height = api.size([0, 1])[1] * 0.6
        return {
          type: 'rect', shape: { x: start[0], y: start[1] - height / 2, width: end[0] - start[0], height },
          style: { fill: '#409EFF' },
        }
      },
      encode: { x: [1, 2], y: 0 },
      data: data,
    }],
  })
  setTimeout(() => chart.resize(), 100)
}

onMounted(() => renderGantt())
watch(() => props.tasks, () => renderGantt())
</script>

<style scoped>
.gantt-container { width: 100%; height: 400px; }
</style>
