<template>
  <div class="app-container">
    <el-page-header @back="$router.back()" content="BOM编辑" />
    <div style="margin-top: 16px; display: flex; gap: 16px;">
      <div style="width: 300px;">
        <BomTree :data="treeData" />
      </div>
      <div style="flex: 1;">
        <el-form :model="nodeForm" label-width="80px" size="small">
          <el-form-item label="零件编号"><el-input v-model="nodeForm.partNo" /></el-form-item>
          <el-form-item label="零件名称"><el-input v-model="nodeForm.partName" /></el-form-item>
          <el-form-item label="数量"><el-input-number v-model="nodeForm.qty" :min="1" /></el-form-item>
          <el-form-item><el-button type="primary" @click="addNode">添加节点</el-button></el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import BomTree from '@/components/BomTree.vue'
import { getBomTree } from '@/api/modules/bom'

const route = useRoute()
const treeData = ref<any[]>([])
const nodeForm = ref({ partNo: '', partName: '', qty: 1 })

function addNode() { treeData.value.push({ id: Date.now(), partNo: nodeForm.value.partNo, partName: nodeForm.value.partName, qty: nodeForm.value.qty, children: [] }); nodeForm.value = { partNo: '', partName: '', qty: 1 } }
onMounted(async () => { try { const res: any = await getBomTree(Number(route.params.id)); treeData.value = res || [] } catch (e) {} })
</script>
