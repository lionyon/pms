<template>
  <div class="tags-view-container">
    <el-scrollbar>
      <div class="tags-view-wrapper">
        <router-link
          v-for="tag in tagsViewStore.visitedViews"
          :key="tag.path"
          :to="tag.path"
          class="tags-view-item"
          :class="{ active: isActive(tag) }"
        >
          {{ tag.title }}
          <el-icon v-if="tagsViewStore.visitedViews.length > 1" class="close-icon" @click.prevent="closeTag(tag)">
            <Close />
          </el-icon>
        </router-link>
      </div>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { watch, onMounted } from 'vue'
import { useTagsViewStore, type TagView } from '@/stores/tagsView'

const route = useRoute()
const router = useRouter()
const tagsViewStore = useTagsViewStore()

function isActive(tag: TagView) {
  return tag.path === route.path
}

function closeTag(tag: TagView) {
  tagsViewStore.removeView(tag)
  if (isActive(tag)) {
    const last = tagsViewStore.visitedViews[tagsViewStore.visitedViews.length - 1]
    if (last) router.push(last.path)
  }
}

function addTag() {
  if (route.meta?.title) {
    tagsViewStore.addView({
      path: route.path,
      name: route.name as string,
      title: route.meta.title as string,
    })
  }
}

onMounted(() => addTag())
watch(() => route.path, () => addTag())
</script>

<style lang="scss" scoped>
.tags-view-container {
  height: $tagsViewHeight;
  background: #fff;
  border-bottom: 1px solid #d8dce5;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  .tags-view-wrapper {
    display: flex; align-items: center; padding: 0 8px; height: 100%;
    .tags-view-item {
      display: flex; align-items: center; height: 26px; padding: 0 8px; font-size: 12px;
      color: #495060; background: #f0f2f5; border-radius: 3px; margin-right: 4px;
      white-space: nowrap; cursor: pointer;
      &.active { background: $primaryColor; color: #fff; }
      .close-icon { margin-left: 4px; font-size: 12px; }
    }
  }
}
</style>
