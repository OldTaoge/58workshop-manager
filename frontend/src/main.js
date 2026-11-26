import { createApp, h } from 'vue'
import { ElConfigProvider, ElLoading } from 'element-plus'
import 'element-plus/dist/index.css'
import './styles/ux.css'
import { Plus, Search, User, Lock, House, Location, Grid, Calendar, Monitor, Tickets, Bell, Expand, ArrowDown, Refresh, Folder, Document } from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

const app = createApp({ render: () => h(ElConfigProvider, { locale: zhCn }, { default: () => h(App) }) })

// Only the icons used by menus, string icon props and page templates are registered.
for (const [key, component] of Object.entries({ Plus, Search, User, Lock, House, Location, Grid, Calendar, Monitor, Tickets, Bell, Expand, ArrowDown, Refresh, Folder, Document })) {
  app.component(key, component)
}

app.use(ElLoading)
app.use(router)
app.mount('#app')
