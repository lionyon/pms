import type { App, Directive } from 'vue'

const permissionDirective: Directive = {
  mounted(el, binding) {
    const { value } = binding
    if (value && Array.isArray(value) && value.length > 0) {
      const permissions = (window as any).__permissions__ || []
      const hasPermission = permissions.some((p: string) => value.includes(p))
      if (!hasPermission) {
        el.parentNode?.removeChild(el)
      }
    }
  },
}

export function setupPermission(app: App) {
  app.directive('permission', permissionDirective)
}
