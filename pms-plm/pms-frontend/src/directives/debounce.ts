import type { App, Directive } from 'vue'

const debounceDirective: Directive = {
  mounted(el, binding) {
    const delay = binding.arg ? parseInt(binding.arg) : 300
    let timer: ReturnType<typeof setTimeout> | null = null
    el.addEventListener('click', () => {
      if (timer) clearTimeout(timer)
      timer = setTimeout(() => {
        binding.value?.()
      }, delay)
    })
  },
}

export function setupDebounce(app: App) {
  app.directive('debounce', debounceDirective)
}
