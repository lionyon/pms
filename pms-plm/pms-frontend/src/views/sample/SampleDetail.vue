<template>
  <div class="app-container">
    <el-page-header @back="$router.back()" content="样件详情" />
    <el-descriptions :column="2" border style="margin-top: 20px">
      <el-descriptions-item label="样件编号">{{ detail.sampleNo }}</el-descriptions-item>
      <el-descriptions-item label="样件名称">{{ detail.sampleName }}</el-descriptions-item>
      <el-descriptions-item label="状态">{{ detail.status }}</el-descriptions-item>
      <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
      <el-descriptions-item label="描述" :span="2">{{ detail.description }}</el-descriptions-item>
    </el-descriptions>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getSampleDetail } from '@/api/modules/sample'

const route = useRoute()
const detail = ref<any>({})

onMounted(async () => {
  try { const res: any = await getSampleDetail(Number(route.params.id)); detail.value = res.data || res } catch (e) {}
})
</script>
