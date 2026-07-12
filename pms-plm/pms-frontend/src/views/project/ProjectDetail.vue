<template>
  <div class="app-container">
    <el-page-header @back="$router.back()" content="项目详情" />
    <el-descriptions :column="2" border style="margin-top: 20px">
      <el-descriptions-item label="项目名称">{{ detail.name }}</el-descriptions-item>
      <el-descriptions-item label="状态">{{ detail.status }}</el-descriptions-item>
      <el-descriptions-item label="负责人">{{ detail.managerName }}</el-descriptions-item>
      <el-descriptions-item label="计划开始">{{ detail.planStartDate }}</el-descriptions-item>
      <el-descriptions-item label="计划结束">{{ detail.planEndDate }}</el-descriptions-item>
      <el-descriptions-item label="描述" :span="2">{{ detail.description }}</el-descriptions-item>
    </el-descriptions>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getProjectDetail } from '@/api/modules/project'
const route = useRoute(); const detail = ref<any>({})
onMounted(async () => { try { const res: any = await getProjectDetail(Number(route.params.id)); detail.value = res.data || res } catch (e) {} })
</script>
