App({
  globalData: {
    userInfo: null,
    token: null,
    baseURL: 'http://localhost:8080'
  },

  onLaunch() {
    console.log('智慧海洋小程序启动')
    
    // 尝试从缓存恢复登录状态
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')
    
    if (token && userInfo) {
      this.globalData.token = token
      this.globalData.userInfo = userInfo
      console.log('用户已登录:', userInfo)
    }
  },

  // 保存登录信息
  saveLogin(token, userInfo) {
    this.globalData.token = token
    this.globalData.userInfo = userInfo
    wx.setStorageSync('token', token)
    wx.setStorageSync('userInfo', userInfo)
    // 保存账号：优先使用zhanghao，其次username
    const zhanghao = userInfo.zhanghao || userInfo.username
    wx.setStorageSync('zhanghao', zhanghao)
    console.log('保存登录信息成功，账号:', zhanghao)
  },

  // 清除登录信息
  clearLogin() {
    this.globalData.token = null
    this.globalData.userInfo = null
    wx.removeStorageSync('token')
    wx.removeStorageSync('userInfo')
    wx.removeStorageSync('zhanghao')
  },

  // 检查登录状态
  checkLogin() {
    return !!this.globalData.token
  }
})

