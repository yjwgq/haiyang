const app = getApp()
const util = require('../../utils/util.js')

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
    this.setData({
      userInfo
    })
  },

  toDevices() {
    wx.switchTab({
      url: '/pages/device/list'
    })
  },

  toBooking() {
    if (!util.checkLogin()) {
      util.toLogin()
      return
    }
    wx.navigateTo({
      url: '/pages/booking/list'
    })
  },

  toRecord() {
    if (!util.checkLogin()) {
      util.toLogin()
      return
    }
    wx.navigateTo({
      url: '/pages/record/list'
    })
  },

  toNews() {
    wx.switchTab({
      url: '/pages/news/list'
    })
  }
})

