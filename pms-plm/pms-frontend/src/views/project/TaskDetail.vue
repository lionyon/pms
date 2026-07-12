<template>
  <div class="app-container">
    <el-page-header @back="$router.back()" content="任务详情" />
    <el-descriptions :column="2" border style="margin-top: 20px">
      <el-descriptions-item label="任务名称">{{ detail.taskName }}</el-descriptions-item>
      <el-descriptions-item label="状态">{{ detail.status }}</el-descriptions-item>
      <el-descriptions-item label="优先级">{{ detail.priority }}</el-descriptions-item>
      <el-descriptions-item label="负责人">{{ detail.assigneeName }}</el-descriptions-item>
      <el-descriptions-item label="截止日期">{{ detail.dueDate }}</el-descriptions-item>
      <el-descriptions-item label="描述" :span="2">{{ detail.description }}</el-descriptions-item>
    </el-descriptions>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getTaskPage } from '@/api/modules/project'
const route = useRoute(); const detail = ref<any>({})
onMounted(async () => { try { const res: any = await getTaskPage({ id: route.params.id }); detail.value = (res.records?.[0]) || {} } catch (e) {} })
</script>
