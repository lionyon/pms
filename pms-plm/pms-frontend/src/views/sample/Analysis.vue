<template>
  <div class="app-container">
    <ChartCard title="样件分析"><div ref="chartRef" style="height: 400px" /></ChartCard>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import ChartCard from '@/components/ChartCard.vue'

const chartRef = ref()
onMounted(() => {
  if (chartRef.value) {
    const chart = echarts.init(chartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
      yAxis: { type: 'value' },
      series: [{ data: [5, 10, 15, 8, 12, 20], type: 'bar', itemStyle: { color: '#409EFF' } }],
    })
  }
})
</script>
