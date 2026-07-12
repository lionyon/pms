<template>
  <div class="app-container">
    <el-page-header @back="$router.back()" content="产品详情" />
    <el-descriptions :column="2" border style="margin-top: 20px">
      <el-descriptions-item label="产品编号">{{ detail.productNo }}</el-descriptions-item>
      <el-descriptions-item label="产品名称">{{ detail.productName }}</el-descriptions-item>
      <el-descriptions-item label="分类">{{ detail.category }}</el-descriptions-item>
      <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
      <el-descriptions-item label="描述" :span="2">{{ detail.description }}</el-descriptions-item>
    </el-descriptions>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getProductDetail } from '@/api/modules/product'
const route = useRoute(); const detail = ref<any>({})
onMounted(async () => { try { const res: any = await getProductDetail(Number(route.params.id)); detail.value = res.data || res } catch (e) {} })
</script>
