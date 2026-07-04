// 工具函数

// 格式化时间
const formatTime = (date) => {
  if (!date) return ''
  
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  const second = String(d.getSeconds()).padStart(2, '0')
  
  return `${year}-${month}-${day} ${hour}:${minute}:${second}`
}

// 格式化日期（不包含时间）
const formatDate = (date) => {
  if (!date) return ''
  
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  
  return `${year}-${month}-${day}`
}

// 检查是否登录
const checkLogin = () => {
  const token = wx.getStorageSync('token')
  return !!token
}

// 跳转到登录页
const toLogin = () => {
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
}

module.exports = {
  formatTime,
  formatDate,
  checkLogin,
  toLogin
}

