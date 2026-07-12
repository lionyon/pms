<template>
  <div class="chart-card">
    <div class="chart-card-header">
      <span class="title">{{ title }}</span>
      <slot name="extra" />
    </div>
    <div class="chart-card-body">
      <slot />
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{ title: string }>()
</script>

<style scoped>
.chart-card { background: #fff; border-radius: 4px; margin-bottom: 16px; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06); }
.chart-card-header { padding: 14px 16px; border-bottom: 1px solid #ebeef5; display: flex; justify-content: space-between; align-items: center; }
.chart-card-header .title { font-size: 15px; font-weight: 600; }
.chart-card-body { padding: 16px; }
</style>
