<template>
  <el-pagination
    v-model:current-page="currentPage"
    v-model:page-size="pageSize"
    :page-sizes="[10, 20, 50, 100]"
    :total="total"
    layout="total, sizes, prev, pager, next, jumper"
    background
    @size-change="handleSizeChange"
    @current-change="handleCurrentChange"
  />
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{ total: number; page: number; size: number }>()
const emit = defineEmits<{ (e: 'update:page', v: number): void; (e: 'update:size', v: number): void }>()

const currentPage = computed({ get: () => props.page, set: (v) => emit('update:page', v) })
const pageSize = computed({ get: () => props.size, set: (v) => emit('update:size', v) })

function handleSizeChange() { emit('update:page', 1) }
function handleCurrentChange() {}
</script>
