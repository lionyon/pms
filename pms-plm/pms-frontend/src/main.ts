import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import pinia from './stores'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'nprogress/nprogress.css'
import '@/styles/index.scss'
import { setupPermission } from './directives/permission'

const app = createApp(App)
app.use(router)
app.use(pinia)
app.use(ElementPlus)
setupPermission(app)
app.mount('#app')
