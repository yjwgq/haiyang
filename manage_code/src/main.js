import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import 'element-plus/dist/index.css'
import store from './store'
import VueAMap, { initAMapApiLoader } from '@vuemap/vue-amap'
import '@vuemap/vue-amap/dist/style.css'
import http from './utils/http'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import ElementPlus from 'element-plus'

const app = createApp(App)

initAMapApiLoader({
  key: '8471a578a4359e2c2e0e940470de7c9d',
  securityJsCode: '62ea4224f278afe95b8493fda8275010',
  plugins: ['AMap.Autocomplete','AMap.PlaceSearch','AMap.Scale','AMap.OverView','AMap.ToolBar','AMap.MapType','AMap.PolyEditor','AMap.CircleEditor','AMap.Geocoder','AMap.Geolocation','AMap.Marker']
})
app.use(VueAMap)

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}
app.use(ElementPlus, { locale: zhCn })

app.config.globalProperties.$http = http

app.use(store)
app.use(router)
app.mount('#app')


