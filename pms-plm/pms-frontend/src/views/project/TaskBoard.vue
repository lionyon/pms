<template>
  <div class="app-container">
    <el-page-header @back="$router.back()" content="任务看板" />
    <div class="board-container" style="margin-top: 16px; display: flex; gap: 16px; overflow-x: auto;">
      <div v-for="col in columns" :key="col.key" class="board-column">
        <div class="column-header">{{ col.label }}</div>
        <el-card v-for="task in col.tasks" :key="task.id" class="task-card" shadow="hover" @click="$router.push('/project/task-detail/' + task.id)">
          <div class="task-title">{{ task.taskName }}</div>
          <div class="task-meta">{{ task.assigneeName }}</div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getTaskPage } from '@/api/modules/project'
const route = useRoute()
const columns = ref([{ key: 'todo', label: '待办', tasks: [] as any[] }, { key: 'in_progress', label: '进行中', tasks: [] as any[] }, { key: 'done', label: '已完成', tasks: [] as any[] }])
onMounted(async () => {
  try { const res: any = await getTaskPage({ projectId: route.params.id, size: 100 }); const tasks = res.records || []; columns.value.forEach(c => c.tasks = tasks.filter((t: any) => t.status === c.key)) } catch (e) {}
})
</script>

<style scoped>
.board-column { min-width: 280px; flex: 1; background: #f5f7fa; border-radius: 4px; padding: 12px; }
.column-header { font-weight: 600; font-size: 14px; margin-bottom: 12px; padding: 0 4px; }
.task-card { margin-bottom: 8px; cursor: pointer; }
.task-title { font-size: 13px; font-weight: 500; }
.task-meta { font-size: 12px; color: #909399; margin-top: 4px; }
</style>
