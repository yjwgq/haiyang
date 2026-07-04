const api = require('../../utils/api.js')
const app = getApp()

Page({
  data: {
    form: {
      deviceCode: '',
      timeWindow: '',
      startTime: '',
      endTime: '',
      username: '',
      realname: '',
      status: '待审核'
    },
    submitting: false
  },

  onLoad(options) {
    const userInfo = app.globalData.userInfo
    if (options.deviceCode) {
      this.setData({
        'form.deviceCode': options.deviceCode,
        'form.username': userInfo?.zhanghao || '',
        'form.realname': userInfo?.xingming || ''
      })
    }
  },

  onTimeWindowInput(e) {
    this.setData({
      'form.timeWindow': e.detail.value
    })
  },

  onStartTimeChange(e) {
    this.setData({
      'form.startTime': e.detail.value
    })
  },

  onEndTimeChange(e) {
    this.setData({
      'form.endTime': e.detail.value
    })
  },

  async handleSubmit() {
    const { form } = this.data

    if (!form.timeWindow) {
      wx.showToast({
        title: '请输入预约时段',
        icon: 'none'
      })
      return
    }

    if (!form.startTime) {
      wx.showToast({
        title: '请选择开始时间',
        icon: 'none'
      })
      return
    }

    if (!form.endTime) {
      wx.showToast({
        title: '请选择结束时间',
        icon: 'none'
      })
      return
    }

    try {
      this.setData({ submitting: true })

      const res = await api.addBooking(form)

      if (res.code === 0) {
        wx.showToast({
          title: '预约成功',
          icon: 'success'
        })

        setTimeout(() => {
          wx.navigateBack()
        }, 1500)
      } else {
        wx.showToast({
          title: res.msg || '预约失败',
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('提交预约失败:', error)
      wx.showToast({
        title: '预约失败',
        icon: 'none'
      })
    } finally {
      this.setData({ submitting: false })
    }
  }
})

