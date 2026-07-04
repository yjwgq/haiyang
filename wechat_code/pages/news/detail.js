const api = require('../../utils/api.js')

Page({
  data: {
    news: null,
    loading: true
  },

  onLoad(options) {
    const id = options.id
    if (id) {
      this.loadNewsDetail(id)
    }
  },

  async loadNewsDetail(id) {
    try {
      this.setData({ loading: true })

      const res = await api.getNewsDetail(id)

      if (res.code === 0 && res.data) {
        this.setData({
          news: res.data
        })
      }
    } catch (error) {
      console.error('加载新闻详情失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  }
})

