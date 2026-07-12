<template>
  <el-tree :data="treeData" :props="defaultProps" node-key="id" default-expand-all :expand-on-click-node="false" highlight-current>
    <template #default="{ node, data }">
      <span class="bom-tree-node">
        <span class="node-label">{{ data.partNo }} - {{ data.partName }}</span>
        <span class="node-qty">x{{ data.qty }}</span>
      </span>
    </template>
  </el-tree>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const props = defineProps<{ data: any[] }>()
const treeData = ref(props.data)
const defaultProps = { children: 'children', label: 'partName' }
</script>

<style scoped>
.bom-tree-node { display: flex; align-items: center; justify-content: space-between; width: 100%; font-size: 13px; }
.node-qty { color: #909399; margin-left: 8px; }
</style>
