<template>
  <div class="icon-select">
    <el-input v-model="iconName" :placeholder="placeholder" readonly @click="dialogVisible = true">
      <template #prefix>
        <el-icon v-if="iconName"><component :is="iconName" /></el-icon>
      </template>
    </el-input>
    <el-dialog v-model="dialogVisible" title="选择图标" width="600px">
      <div class="icon-grid">
        <span v-for="icon in iconList" :key="icon" class="icon-item" :class="{ active: iconName === icon }" @click="selectIcon(icon)">
          <el-icon><component :is="icon" /></el-icon>
          <span class="icon-label">{{ icon }}</span>
        </span>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

const props = defineProps<{ modelValue: string; placeholder?: string }>()
const emit = defineEmits<{ (e: 'update:modelValue', v: string): void }>()

const iconName = computed({ get: () => props.modelValue, set: (v) => emit('update:modelValue', v) })
const dialogVisible = ref(false)
const iconList = ['Menu', 'Odometer', 'Collection', 'DataAnalysis', 'Folder', 'Goods', 'Grid', 'Setting', 'Cpu', 'Refresh', 'UserFilled', 'Check', 'Document', 'Money', 'Reading', 'PieChart', 'User', 'Avatar', 'OfficeBuilding', 'Tickets', 'Tools']

function selectIcon(icon: string) {
  iconName.value = icon
  dialogVisible.value = false
}
</script>

<style scoped>
.icon-grid { display: flex; flex-wrap: wrap; gap: 8px; }
.icon-item { display: flex; flex-direction: column; align-items: center; padding: 8px; border: 1px solid #eee; border-radius: 4px; cursor: pointer; width: 80px; }
.icon-item:hover, .icon-item.active { border-color: #409EFF; color: #409EFF; }
.icon-label { font-size: 11px; margin-top: 4px; }
</style>
