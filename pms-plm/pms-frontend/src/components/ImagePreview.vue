<template>
  <div class="image-preview">
    <el-image v-if="src" :src="src" :preview-src-list="previewList" :style="{ width: width + 'px', height: height + 'px' }" fit="cover" />
    <div v-else class="image-placeholder" :style="{ width: width + 'px', height: height + 'px' }">
      <el-icon><Picture /></el-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
withDefaults(defineProps<{ src?: string; previewList?: string[]; width?: number; height?: number }>(), {
  width: 100, height: 100, previewList: () => [],
})
</script>

<style scoped>
.image-placeholder { display: flex; align-items: center; justify-content: center; background: #f5f7fa; border: 1px dashed #d9d9d9; border-radius: 4px; color: #ccc; font-size: 28px; }
</style>
