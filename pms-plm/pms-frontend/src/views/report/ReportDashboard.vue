<template>
  <div class="app-container">
    <div class="stat-cards">
      <el-card v-for="card in statCards" :key="card.label" class="stat-card" shadow="hover">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-label">{{ card.label }}</div>
            <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
          </div>
          <el-icon :size="36" :color="card.color"><component :is="card.icon" /></el-icon>
        </div>
      </el-card>
    </div>
    <el-row :gutter="16">
      <el-col :span="12">
        <ChartCard title="项目趋势"><div ref="trendChart" style="height: 320px" /></ChartCard>
      </el-col>
      <el-col :span="12">
        <ChartCard title="模具状态分布"><div ref="moldChart" style="height: 320px" /></ChartCard>
      </el-col>
    </el-row>
    <el-row :gutter="16">
      <el-col :span="12">
        <ChartCard title="质量统计"><div ref="qualityChart" style="height: 320px" /></ChartCard>
      </el-col>
      <el-col :span="12">
        <ChartCard title="成本概览"><div ref="costChart" style="height: 320px" /></ChartCard>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import * as echarts from 'echarts'
import ChartCard from '@/components/ChartCard.vue'
import { getDashboardOverview, getMoldStatus, getQualityStats, getCostSummary, getProjectTrend } from '@/api/modules/report'

const trendChart = ref(); const moldChart = ref(); const qualityChart = ref(); const costChart = ref()

const statCards = reactive([
  { label: '总项目数', value: 0, icon: 'Folder', color: '#409EFF' },
  { label: '本周完成', value: 0, icon: 'Check', color: '#67C23A' },
  { label: '进行中', value: 0, icon: 'Loading', color: '#E6A23C' },
  { label: '逾期项目', value: 0, icon: 'WarningFilled', color: '#F56C6C' },
])

onMounted(async () => {
  try {
    const [overviewRes, moldRes, qualityRes, costRes, trendRes] = await Promise.all([
      getDashboardOverview().catch(() => ({} as any)),
      getMoldStatus().catch(() => ({} as any)),
      getQualityStats().catch(() => ({} as any)),
      getCostSummary().catch(() => ({} as any)),
      getProjectTrend().catch(() => []),
    ])
    const ov: any = overviewRes?.milestoneOverview || {}
    statCards[0].value = ov.totalProjects || 0
    statCards[1].value = ov.completedThisWeek || 0
    statCards[2].value = ov.inProgress || 0
    statCards[3].value = ov.overdue || 0

    if (trendChart.value) {
      const chart = echarts.init(trendChart.value)
      const data: any[] = trendRes || []
      chart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: data.map((d: any) => d.month) },
        yAxis: { type: 'value' },
        series: [{ data: data.map((d: any) => d.count), type: 'line', smooth: true, areaStyle: {}, itemStyle: { color: '#409EFF' } }],
      })
    }

    if (moldChart.value) {
      const chart = echarts.init(moldChart.value)
      const m: any = moldRes || {}
      chart.setOption({
        tooltip: { trigger: 'item' },
        series: [{
          type: 'pie', radius: ['40%', '70%'],
          data: [
            { value: m.design || 0, name: '设计中' },
            { value: m.manufacturing || 0, name: '制造中' },
            { value: m.trial || 0, name: '试模中' },
            { value: m.completed || 0, name: '已完成' },
            { value: m.abnormal || 0, name: '异常' },
          ],
        }],
      })
    }

    if (qualityChart.value) {
      const chart = echarts.init(qualityChart.value)
      const q: any = qualityRes || {}
      chart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: ['总数', '通过', '未通过', '待检'] },
        yAxis: { type: 'value' },
        series: [{
          type: 'bar', data: [q.totalInspections || 0, q.passed || 0, q.failed || 0, q.pending || 0],
          itemStyle: { color: (params: any) => ['#409EFF', '#67C23A', '#F56C6C', '#E6A23C'][params.dataIndex] },
        }],
      })
    }

    if (costChart.value) {
      const chart = echarts.init(costChart.value)
      const c: any = costRes || {}
      chart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: ['预算', '实际'] },
        yAxis: { type: 'value' },
        series: [{
          type: 'bar', data: [c.totalBudget || 0, c.totalActual || 0],
          itemStyle: { color: (params: any) => ['#409EFF', '#E6A23C'][params.dataIndex] },
        }],
      })
    }
  } catch (e) { /* ignore */ }
})
</script>

<style lang="scss" scoped>
.stat-cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 16px; }
.stat-content { display: flex; justify-content: space-between; align-items: center; }
.stat-label { font-size: 14px; color: #909399; }
.stat-value { font-size: 28px; font-weight: bold; margin-top: 4px; }
</style>
