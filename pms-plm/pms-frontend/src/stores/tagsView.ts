import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface TagView {
  path: string
  name: string
  title: string
}

export const useTagsViewStore = defineStore('tagsView', () => {
  const visitedViews = ref<TagView[]>([])
  const cachedViews = ref<string[]>([])

  function addView(view: TagView) {
    if (visitedViews.value.some((v) => v.path === view.path)) return
    visitedViews.value.push(view)
    if (!cachedViews.value.includes(view.name)) {
      cachedViews.value.push(view.name)
    }
  }

  function removeView(view: TagView) {
    const idx = visitedViews.value.findIndex((v) => v.path === view.path)
    if (idx > -1) visitedViews.value.splice(idx, 1)
    const cIdx = cachedViews.value.indexOf(view.name)
    if (cIdx > -1) cachedViews.value.splice(cIdx, 1)
  }

  function closeAllViews() {
    visitedViews.value = []
    cachedViews.value = []
  }

  return { visitedViews, cachedViews, addView, removeView, closeAllViews }
})
