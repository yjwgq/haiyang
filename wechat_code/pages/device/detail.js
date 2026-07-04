const api = require('../../utils/api.js')
const util = require('../../utils/util.js')

Page({
  data: {
    device: null,
    loading: true
  },

  onLoad(options) {
    const id = options.id
    if (id) {
      this.loadDeviceDetail(id)
    }
  },

  async loadDeviceDetail(id) {
    try {
      this.setData({ loading: true })

      const res = await api.getDeviceDetail(id)

      if (res.code === 0 && res.data) {
        this.setData({
          device: res.data
        })
      } else {
        wx.showToast({
          title: res.msg || '加载失败',
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('加载设备详情失败:', error)
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  handleBooking() {
    if (!util.checkLogin()) {
      util.toLogin()
      return
    }

    const device = this.data.device
    wx.navigateTo({
      url: `/pages/booking/add?deviceCode=${device.deviceCode}&deviceName=${device.deviceName}`
    })
  }
})

