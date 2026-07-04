const api = require('../../utils/api.js')

Page({
  data: {
    newsList: [],
    page: 1,
    limit: 10,
    loading: false
  },

  onLoad() {
    this.loadNewsList()
  },

  onPullDownRefresh() {
    this.setData({ page: 1 })
    this.loadNewsList().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  async loadNewsList() {
    try {
      this.setData({ loading: true })

      const res = await api.getNewsList({
        page: this.data.page,
        limit: this.data.limit,
        sort: 'id',
        order: 'desc'
      })

      if (res.code === 0 && res.data) {
        this.setData({
          newsList: res.data.rows || []
        })
      }
    } catch (error) {
      console.error('加载新闻列表失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  },

  toDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/news/detail?id=${id}`
    })
  }
})

