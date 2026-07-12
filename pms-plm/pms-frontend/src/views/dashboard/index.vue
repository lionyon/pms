<template>
  <div class="dashboard-container">
    <div class="stat-cards">
      <el-card v-for="card in statCards" :key="card.label" class="stat-card" shadow="hover">
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-label">{{ card.label }}</div>
            <div class="stat-value">{{ card.value }}</div>
          </div>
          <el-icon :size="40" :color="card.color"><component :is="card.icon" /></el-icon>
        </div>
      </el-card>
    </div>
    <el-row :gutter="16">
      <el-col :span="12">
        <ChartCard title="项目趋势">
          <div ref="projectTrendChart" style="height: 300px" />
        </ChartCard>
      </el-col>
      <el-col :span="12">
        <ChartCard title="项目进度分布">
          <div ref="projectProgressChart" style="height: 300px" />
        </ChartCard>
      </el-col>
    </el-row>
    <el-row :gutter="16">
      <el-col :span="12">
        <ChartCard title="我的任务">
          <el-table :data="myTasks" size="small" max-height="300">
            <el-table-column prop="taskName" label="任务名称" />
            <el-table-column prop="projectName" label="所属项目" />
            <el-table-column prop="status" label="状态" width="80" />
            <el-table-column prop="dueDate" label="截止日期" width="110" />
          </el-table>
        </ChartCard>
      </el-col>
      <el-col :span="12">
        <ChartCard title="快速入口">
          <div class="quick-links">
            <el-button v-for="link in quickLinks" :key="link.path" type="primary" plain @click="$router.push(link.path)">{{ link.label }}</el-button>
          </div>
        </ChartCard>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import * as echarts from 'echarts'
import ChartCard from '@/components/ChartCard.vue'
import { getMilestone, getProjectTrend, getMyTasks } from '@/api/modules/report'

const projectTrendChart = ref()
const projectProgressChart = ref()
const myTasks = ref<any[]>([])

const statCards = reactive([
  { label: '进行中项目', value: 0, icon: 'Folder', color: '#409EFF' },
  { label: '本周完成', value: 0, icon: 'Check', color: '#67C23A' },
  { label: '逾期项目', value: 0, icon: 'WarningFilled', color: '#F56C6C' },
  { label: '累计完成', value: 0, icon: 'Trophy', color: '#E6A23C' },
])

const quickLinks = [
  { label: '新建项目', path: '/project/list' },
  { label: '任务看板', path: '/project/list' },
  { label: '样件管理', path: '/sample/list' },
  { label: '知识库', path: '/knowledge/list' },
  { label: '报表看板', path: '/report/dashboard' },
]

onMounted(async () => {
  try {
    const [milestoneRes, trendRes, tasksRes] = await Promise.all([
      getMilestone().catch(() => ({})),
      getProjectTrend().catch(() => []),
      getMyTasks(1).catch(() => []),
    ])
    const ms: any = milestoneRes || {}
    statCards[0].value = ms.inProgress || 0
    statCards[1].value = ms.completedThisWeek || 0
    statCards[2].value = ms.overdue || 0
    statCards[3].value = ms.accumulatedCompleted || 0
    myTasks.value = (tasksRes as any[]).slice(0, 10)

    if (projectTrendChart.value) {
      const chart = echarts.init(projectTrendChart.value)
      const trendData: any = trendRes || []
      chart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: trendData?.map((d: any) => d.month) || [] },
        yAxis: { type: 'value' },
        series: [{ data: trendData?.map((d: any) => d.count) || [], type: 'line', smooth: true, areaStyle: {} }],
      })
    }

    if (projectProgressChart.value) {
      const chart = echarts.init(projectProgressChart.value)
      chart.setOption({
        tooltip: { trigger: 'item' },
        series: [{
          type: 'pie', radius: ['40%', '70%'],
          data: [
            { value: 10, name: '未开始' },
            { value: 20, name: '进行中' },
            { value: 15, name: '已完成' },
            { value: 2, name: '已暂停' },
          ],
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
.quick-links { display: flex; flex-wrap: wrap; gap: 12px; }
</style>
