// API接口封装
const request = require('./request.js')

// 用户登录
const login = (zhanghao, mima) => {
  return request.get('/yonghu/login', { username: zhanghao, password: mima })
}

// 获取用户信息
const getUserInfo = () => {
  return request.get('/yonghu/session')
}

// 退出登录
const logout = () => {
  return request.post('/logout')
}

// 获取设备列表（分页）
const getDeviceList = (params) => {
  return request.get('/ocean_device/page', params)
}

// 获取设备详情
const getDeviceDetail = (id) => {
  return request.get(`/ocean_device/detail/${id}`)
}

// 获取预约列表（分页）
const getBookingList = (params) => {
  return request.get('/mission_booking/page', params)
}

// 获取预约详情
const getBookingDetail = (id) => {
  return request.get(`/mission_booking/detail/${id}`)
}

// 新增预约
const addBooking = (data) => {
  return request.post('/mission_booking/add', data)
}

// 更新预约
const updateBooking = (data) => {
  return request.post('/mission_booking/update', data)
}

// 获取观测记录列表（分页）
const getRecordList = (params) => {
  return request.get('/mission_record/page', params)
}

// 获取新闻列表（分页）
const getNewsList = (params) => {
  return request.get('/news/page', params)
}

// 获取新闻详情
const getNewsDetail = (id) => {
  return request.get(`/news/detail/${id}`)
}

// 获取收藏列表
const getStoreupList = (params) => {
  return request.get('/storeup/list', params)
}

// 添加收藏
const addStoreup = (data) => {
  return request.post('/storeup/add', data)
}

// 取消收藏
const deleteStoreup = (data) => {
  return request.post('/storeup/delete', data)
}

module.exports = {
  login,
  getUserInfo,
  logout,
  getDeviceList,
  getDeviceDetail,
  getBookingList,
  getBookingDetail,
  addBooking,
  updateBooking,
  getRecordList,
  getNewsList,
  getNewsDetail,
  getStoreupList,
  addStoreup,
  deleteStoreup
}

