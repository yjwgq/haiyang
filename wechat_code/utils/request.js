// HTTP请求封装
const app = getApp()

function request(options) {
  const {
    url,
    method = 'GET',
    data = {},
    header = {}
  } = options

  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token') || ''
    
    wx.request({
      url: app.globalData.baseURL + url,
      method: method,
      data: data,
      header: {
        'Content-Type': 'application/json',
        'token': token,
        ...header
      },
      success: (res) => {
        if (res.statusCode === 200) {
          // 统一字段名称，将后端的 message 也映射到 msg，方便前端使用
          if (res.data && res.data.message && !res.data.msg) {
            res.data.msg = res.data.message
          }
          
          // 检查是否需要登录
          if (res.data.code === 401) {
            wx.showToast({
              title: '请先登录',
              icon: 'none'
            })
            app.clearLogin()
            setTimeout(() => {
              wx.reLaunch({
                url: '/pages/login/login'
              })
            }, 1500)
            reject(new Error('未登录'))
            return
          }
          resolve(res.data)
        } else {
          reject(new Error(`HTTP ${res.statusCode}`))
        }
      },
      fail: (err) => {
        console.error('请求失败:', err)
        wx.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
        reject(err)
      }
    })
  })
}

module.exports = {
  get: (url, data) => request({ url, method: 'GET', data }),
  post: (url, data) => request({ url, method: 'POST', data }),
  put: (url, data) => request({ url, method: 'PUT', data }),
  delete: (url, data) => request({ url, method: 'DELETE', data })
}

