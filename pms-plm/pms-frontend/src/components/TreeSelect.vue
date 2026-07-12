<template>
  <el-tree-select
    v-model="selectedValue"
    :data="treeData"
    :props="defaultProps"
    :check-strictly="checkStrictly"
    :render-after-expand="false"
    clearable
    filterable
    :placeholder="placeholder"
    style="width: 100%"
  />
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  modelValue: any; treeData: any[]; checkStrictly?: boolean; placeholder?: string
}>(), { checkStrictly: true, placeholder: '请选择' })

const emit = defineEmits<{ (e: 'update:modelValue', v: any): void }>()

const selectedValue = computed({ get: () => props.modelValue, set: (v) => emit('update:modelValue', v) })
const defaultProps = { children: 'children', label: 'name', value: 'id' }
</script>
