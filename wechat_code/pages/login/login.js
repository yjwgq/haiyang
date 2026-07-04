const api = require('../../utils/api.js')
const app = getApp()

Page({
  data: {
    zhanghao: '',
    mima: '',
    loading: false
  },

  onLoad() {
    // 如果已登录，跳转到首页
    if (app.checkLogin()) {
      wx.switchTab({
        url: '/pages/index/index'
      })
    }
  },

  onZhanghaoInput(e) {
    this.setData({
      zhanghao: e.detail.value
    })
  },

  onMimaInput(e) {
    this.setData({
      mima: e.detail.value
    })
  },

  async handleLogin() {
    const { zhanghao, mima } = this.data

    if (!zhanghao) {
      wx.showToast({
        title: '请输入账号',
        icon: 'none'
      })
      return
    }

    if (!mima) {
      wx.showToast({
        title: '请输入密码',
        icon: 'none'
      })
      return
    }

    try {
      this.setData({ loading: true })

      const res = await api.login(zhanghao, mima)

      if (res.code === 0 && res.data) {
        // 保存登录信息
        const token = res.data.token
        
        // 先保存基本信息（包含username和token）
        const basicInfo = {
          ...res.data,
          zhanghao: res.data.username // 确保有zhanghao字段
        }
        app.saveLogin(token, basicInfo)

        // 尝试获取完整的用户信息
        try {
          const userInfoRes = await api.getUserInfo()
          if (userInfoRes.code === 0 && userInfoRes.data) {
            // 合并用户信息
            const fullUserInfo = {
              ...basicInfo,
              ...userInfoRes.data
            }
            app.saveLogin(token, fullUserInfo)
          }
        } catch (error) {
          console.log('获取用户信息失败，使用基本信息:', error)
        }

        wx.showToast({
          title: '登录成功',
          icon: 'success'
        })

        // 延迟跳转到首页
        setTimeout(() => {
          wx.switchTab({
            url: '/pages/index/index'
          })
        }, 1500)
      } else {
        wx.showToast({
          title: res.msg || '登录失败',
          icon: 'none'
        })
      }
    } catch (error) {
      console.error('登录失败:', error)
      wx.showToast({
        title: '登录失败，请重试',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  }
})

