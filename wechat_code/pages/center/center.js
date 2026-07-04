const app = getApp()

Page({
  data: {
    userInfo: null
  },

  onLoad() {
    this.loadUserInfo()
  },

  onShow() {
    this.loadUserInfo()
  },

  loadUserInfo() {
    const userInfo = app.globalData.userInfo
    const zhanghao = wx.getStorageSync('zhanghao')
    
    console.log('个人中心 - 用户信息:', userInfo)
    console.log('个人中心 - 账号:', zhanghao)
    
    this.setData({
      userInfo
    })
  },

  toLogin() {
    wx.navigateTo({
      url: '/pages/login/login'
    })
  },

  toMyBooking() {
    wx.navigateTo({
      url: '/pages/booking/list'
    })
  },

  toMyRecord() {
    wx.navigateTo({
      url: '/pages/record/list'
    })
  },

  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          app.clearLogin()
          
          this.setData({
            userInfo: null
          })

          wx.showToast({
            title: '已退出登录',
            icon: 'success'
          })

          setTimeout(() => {
            wx.reLaunch({
              url: '/pages/index/index'
            })
          }, 1500)
        }
      }
    })
  }
})

