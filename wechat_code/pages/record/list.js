const api = require('../../utils/api.js')

Page({
  data: {
    recordList: [],
    page: 1,
    limit: 10,
    loading: false
  },

  onLoad() {
    this.loadRecordList()
  },

  onPullDownRefresh() {
    this.setData({ page: 1 })
    this.loadRecordList().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  async loadRecordList() {
    const zhanghao = wx.getStorageSync('zhanghao')
    
    console.log('观测记录页 - 账号:', zhanghao)
    
    if (!zhanghao) {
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

      const res = await api.getRecordList({
        page: this.data.page,
        limit: this.data.limit,
        username: zhanghao,
        sort: 'id',
        order: 'desc'
      })

      if (res.code === 0 && res.data) {
        this.setData({
          recordList: res.data.rows || []
        })
      }
    } catch (error) {
      console.error('加载记录列表失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  }
})

