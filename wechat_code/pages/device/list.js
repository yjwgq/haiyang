const api = require('../../utils/api.js')

Page({
  data: {
    deviceList: [],
    keywords: '',
    page: 1,
    limit: 10,
    loading: false,
    hasMore: true
  },

  onLoad() {
    this.loadDeviceList()
  },

  onShow() {
    // 页面显示时刷新列表（如果从详情页返回）
    if (this.data.deviceList.length > 0) {
      this.setData({ page: 1 })
      this.loadDeviceList()
    }
  },

  onPullDownRefresh() {
    this.setData({ page: 1 })
    this.loadDeviceList().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  async loadDeviceList(append = false) {
    if (this.data.loading) return

    try {
      this.setData({ loading: true })

      const params = {
        page: this.data.page,
        limit: this.data.limit,
        sort: 'id',
        order: 'desc'
      }

      if (this.data.keywords) {
        params.keywords = this.data.keywords
      }

      const res = await api.getDeviceList(params)

      if (res.code === 0 && res.data) {
        const list = res.data.rows || []
        const total = res.data.total || 0

        if (append) {
          this.setData({
            deviceList: [...this.data.deviceList, ...list],
            hasMore: this.data.deviceList.length + list.length < total
          })
        } else {
          this.setData({
            deviceList: list,
            hasMore: list.length < total
          })
        }
      }
    } catch (error) {
      console.error('加载设备列表失败:', error)
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  loadMore() {
    if (!this.data.hasMore || this.data.loading) return
    
    this.setData({ 
      page: this.data.page + 1
    })
    this.loadDeviceList(true)
  },

  onSearchInput(e) {
    this.setData({
      keywords: e.detail.value
    })
  },

  onSearch() {
    this.setData({ page: 1 })
    this.loadDeviceList()
  },

  clearSearch() {
    this.setData({ 
      keywords: '',
      page: 1
    })
    this.loadDeviceList()
  },

  toDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/device/detail?id=${id}`
    })
  }
})

