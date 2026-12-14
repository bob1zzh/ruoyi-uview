/**
 * 网络请求封装工具
 * 基于 uni.request 封装，提供统一的请求接口
 * baseURL / timeout 请到根目录 vite.config.ts 的「配置区域」修改
 */

// 来自 vite.config.ts define 注入
const appConfig = __APP_CONFIG__

// 基础配置
const config = {
  // 基础URL（vite.config.ts）
  baseURL: appConfig.baseURL || 'yoururl',

  // 默认请求头
  header: {
    'Content-Type': 'application/json',
    'Accept': 'application/json'
  },

  // 超时时间（vite.config.ts）
  timeout: appConfig.timeout || 10000,

  // 请求方法
  method: 'GET',

  // 数据类型
  dataType: 'json',

  // 响应类型
  responseType: 'text',

  // 开发环境配置
  isDev: process.env.NODE_ENV === 'development'
}

/**
 * 请求拦截器
 * @param {Object} options 请求配置
 * @returns {Object} 处理后的请求配置
 */
const requestInterceptor = (options) => {
  // 添加loading
  if (options.loading !== false) {
    uni.showLoading({
      title: options.loadingText || '加载中...',
      mask: true
    })
  }
  
  // 添加token
  const token = uni.getStorageSync('token')
  if (token) {
    options.header = {
      ...options.header,
      'Authorization': `Bearer ${token}`
    }
  }
  
  // 处理URL
  if (!options.url.startsWith('http')) {
    options.url = config.baseURL + options.url
  }
  
  return options
}

/**
 * 响应拦截器
 * @param {Object} response 响应数据
 * @param {Object} options 请求配置
 * @returns {Object} 处理后的响应数据
 */
const responseInterceptor = (response, options) => {
  // 隐藏loading
  if (options.loading !== false) {
    uni.hideLoading()
  }
  
  // 处理HTTP状态码
  if (response.statusCode >= 200 && response.statusCode < 300) {
    // 请求成功，返回完整的响应数据，让业务层自己处理
    return response.data
  } else {
    // 请求失败
    const error = new Error(response.data?.message || '请求失败')
    error.statusCode = response.statusCode
    error.response = response
    throw error
  }
}

/**
 * 错误处理
 * @param {Error} error 错误对象
 * @param {Object} options 请求配置
 */
const errorHandler = (error, options) => {
  // 隐藏loading
  if (options.loading !== false) {
    uni.hideLoading()
  }
  
  // 根据错误类型显示不同提示
  let message = '网络请求失败'
  
  if (error.statusCode) {
    switch (error.statusCode) {
      case 401:
        message = '登录已过期，请重新登录'
        // 清除token并跳转到登录页
        uni.removeStorageSync('token')
        uni.reLaunch({
          url: '/pages/choose/login'
        })
        break
      case 403:
        message = '没有权限访问'
        break
      case 404:
        message = '请求的资源不存在'
        break
      case 500:
        message = '服务器内部错误'
        break
      default:
        message = error.message || '请求失败'
    }
  } else if (error.errMsg) {
    if (error.errMsg.includes('timeout')) {
      message = '请求超时，请检查网络'
    } else if (error.errMsg.includes('fail')) {
      message = '网络连接失败，请检查网络'
    }
  }
  
  // 显示错误提示
  if (options.showError !== false) {
    uni.showToast({
      title: message,
      icon: 'none',
      duration: 2000
    })
  }
  
  throw error
}

/**
 * 核心请求方法
 * @param {Object} options 请求配置
 * @returns {Promise} 请求Promise
 */
const request = (options = {}) => {
  // 合并配置
  const requestOptions = {
    ...config,
    ...options,
    header: {
      ...config.header,
      ...options.header
    }
  }
  
  // 请求拦截
  const interceptedOptions = requestInterceptor(requestOptions)
  
  return new Promise((resolve, reject) => {
    uni.request({
      ...interceptedOptions,
      success: (response) => {
        try {
          const result = responseInterceptor(response, interceptedOptions)
          resolve(result)
        } catch (error) {
          errorHandler(error, interceptedOptions)
          reject(error)
        }
      },
      fail: (error) => {
        errorHandler(error, interceptedOptions)
        reject(error)
      }
    })
  })
}

/**
 * GET请求
 * @param {String} url 请求地址
 * @param {Object} data 请求参数
 * @param {Object} options 其他配置
 * @returns {Promise}
 */
const get = (url, data = {}, options = {}) => {
  return request({
    url,
    method: 'GET',
    data,
    ...options
  })
}

/**
 * POST请求
 * @param {String} url 请求地址
 * @param {Object} data 请求参数
 * @param {Object} options 其他配置
 * @returns {Promise}
 */
const post = (url, data = {}, options = {}) => {
  return request({
    url,
    method: 'POST',
    data,
    ...options
  })
}

/**
 * PUT请求
 * @param {String} url 请求地址
 * @param {Object} data 请求参数
 * @param {Object} options 其他配置
 * @returns {Promise}
 */
const put = (url, data = {}, options = {}) => {
  return request({
    url,
    method: 'PUT',
    data,
    ...options
  })
}

/**
 * DELETE请求
 * @param {String} url 请求地址
 * @param {Object} data 请求参数
 * @param {Object} options 其他配置
 * @returns {Promise}
 */
const del = (url, data = {}, options = {}) => {
  return request({
    url,
    method: 'DELETE',
    data,
    ...options
  })
}

/**
 * 文件上传
 * @param {String} url 上传地址
 * @param {String} filePath 文件路径
 * @param {String} name 文件对应的key
 * @param {Object} formData 额外的表单数据
 * @param {Object} options 其他配置
 * @returns {Promise}
 */
const upload = (url, filePath, name = 'file', formData = {}, options = {}) => {
  return new Promise((resolve, reject) => {
    // 显示上传进度
    if (options.loading !== false) {
      uni.showLoading({
        title: options.loadingText || '上传中...',
        mask: true
      })
    }
    
    // 准备请求头，移除Content-Type让uni-app自动设置multipart/form-data
    const headers = {
      ...config.header,
      ...options.header
    }
    
    // 移除Content-Type，让uni.uploadFile自动设置正确的multipart/form-data
    delete headers['Content-Type']
    
    uni.uploadFile({
      url: options.url || config.baseURL + url,
      filePath,
      name,
      formData,
      header: headers,
      success: (response) => {
        if (options.loading !== false) {
          uni.hideLoading()
        }
        
        try {
          const data = JSON.parse(response.data)
          if (response.statusCode >= 200 && response.statusCode < 300) {
            resolve(data)
          } else {
            const error = new Error(data.message || '上传失败')
            error.statusCode = response.statusCode
            reject(error)
          }
        } catch (error) {
          reject(new Error('响应数据解析失败'))
        }
      },
      fail: (error) => {
        if (options.loading !== false) {
          uni.hideLoading()
        }
        
        uni.showToast({
          title: '上传失败',
          icon: 'none',
          duration: 2000
        })
        reject(error)
      }
    })
  })
}

/**
 * 文件下载
 * @param {String} url 下载地址
 * @param {String} filePath 保存路径
 * @param {Object} options 其他配置
 * @returns {Promise}
 */
const download = (url, filePath, options = {}) => {
  return new Promise((resolve, reject) => {
    // 显示下载进度
    if (options.loading !== false) {
      uni.showLoading({
        title: options.loadingText || '下载中...',
        mask: true
      })
    }
    
    uni.downloadFile({
      url: options.url || config.baseURL + url,
      filePath,
      header: {
        ...config.header,
        ...options.header
      },
      success: (response) => {
        if (options.loading !== false) {
          uni.hideLoading()
        }
        
        if (response.statusCode >= 200 && response.statusCode < 300) {
          resolve(response)
        } else {
          const error = new Error('下载失败')
          error.statusCode = response.statusCode
          reject(error)
        }
      },
      fail: (error) => {
        if (options.loading !== false) {
          uni.hideLoading()
        }
        
        uni.showToast({
          title: '下载失败',
          icon: 'none',
          duration: 2000
        })
        reject(error)
      }
    })
  })
}

// 默认导出可调用函数：this.$request({ url, method, data })
// 同时挂上快捷方法，已有 this.$request.post(...) 仍可用
request.get = get
request.post = post
request.put = put
request.delete = del
request.upload = upload
request.download = download
request.config = config

export default request

// 导出单独的方法
export {
  request,
  get,
  post,
  put,
  del,
  upload,
  download,
  config
} 