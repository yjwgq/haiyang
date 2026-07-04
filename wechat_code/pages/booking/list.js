const api = require('../../utils/api.js')

Page({
  data: {
    bookingList: [],
    page: 1,
    limit: 10,
    loading: false
  },

  onLoad() {
    this.loadBookingList()
  },

  onShow() {
    this.setData({ page: 1 })
    this.loadBookingList()
  },

  onPullDownRefresh() {
    this.setData({ page: 1 })
    this.loadBookingList().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  async loadBookingList() {
    const zhanghao = wx.getStorageSync('zhanghao')
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')
    
    console.log('预约列表页 - 检查登录状态:')
    console.log('- zhanghao:', zhanghao)
    console.log('- token:', token ? '有' : '无')
    console.log('- userInfo:', userInfo)
    
    if (!zhanghao) {
      console.warn('未获取到账号，跳转登录')
      wx.showModal({
        title: '提示',
        content: '请先登录',
        confirmText: '去登录',
        success: (res) => {
          if (res.confirm) {
            wx.navigateTo({
              url: '/pages/login/login'
            })
          }
        }
      })
      return
    }

    try {
      this.setData({ loading: true })

      const res = await api.getBookingList({
        page: this.data.page,
        limit: this.data.limit,
        username: zhanghao,
        sort: 'id',
        order: 'desc'
      })

      if (res.code === 0 && res.data) {
        const list = (res.data.rows || []).map(item => {
          // 状态映射：中文状态 -> 英文class
          let statusClass = 'status-pending'
          if (item.status === '已通过' || item.status === '通过') {
            statusClass = 'status-approved'
          } else if (item.status === '已拒绝' || item.status === '拒绝') {
            statusClass = 'status-rejected'
          } else if (item.status === '已取消' || item.status === '取消') {
            statusClass = 'status-cancelled'
          }
          
          return {
            ...item,
            statusClass
          }
        })
        
        this.setData({
          bookingList: list
        })
      }
    } catch (error) {
      console.error('加载预约列表失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  },

  toDeviceList() {
    wx.switchTab({
      url: '/pages/device/list'
    })
  }
})

