import App from './App'
import request from './utils/request.js'
import tools from './utils/tools.js'
import shareMixin from '@/utils/share-mixin.js'

// #ifndef VUE3
import Vue from 'vue'
import './uni.promisify.adaptor'
import uViewNext from '@/uni_modules/uview-next';

Vue.use(uViewNext)

Vue.mixin(shareMixin)

// 全局挂载 $request、$tools
Vue.prototype.$request = request
Vue.prototype.$tools = tools

Vue.config.productionTip = false
App.mpType = 'app'
const app = new Vue({
  ...App
})
app.$mount()
// #endif

// #ifdef VUE3
import { createSSRApp } from 'vue'
import uViewNext from '@/uni_modules/uview-next';

export function createApp() {
  const app = createSSRApp(App)
  
  app.use(uViewNext)
  app.mixin(shareMixin)
  
  // 全局挂载 $request、$tools
  app.config.globalProperties.$request = request
  app.config.globalProperties.$tools = tools
  
  return {
    app
  }
}
// #endif
