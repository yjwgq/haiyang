# 智慧海洋微信小程序

## 📱 项目简介

智慧海洋管理系统微信小程序端，提供海洋设备管理、任务预约、观测记录、新闻资讯等功能。

## 🎯 主要功能

### 1. 用户认证
- ✅ 用户登录
- ✅ 会话保持
- ✅ 退出登录

### 2. 设备管理
- ✅ 设备列表浏览
- ✅ 设备详情查看
- ✅ 设备搜索
- ✅ 下拉刷新/上拉加载

### 3. 任务预约
- ✅ 我的预约列表
- ✅ 新增预约
- ✅ 预约状态查看（待审核/已通过/已拒绝）

### 4. 观测记录
- ✅ 记录列表查看
- ✅ 记录详情（设备编码、时长、备注）

### 5. 新闻资讯
- ✅ 新闻列表
- ✅ 新闻详情
- ✅ 富文本内容展示

### 6. 个人中心
- ✅ 用户信息展示
- ✅ 快捷入口（我的预约、观测记录）
- ✅ 退出登录

## 🏗️ 项目结构

```
wechat_code/
├── pages/                  # 页面目录
│   ├── index/             # 首页
│   ├── login/             # 登录页
│   ├── device/            # 设备相关
│   │   ├── list           # 设备列表
│   │   └── detail         # 设备详情
│   ├── booking/           # 预约相关
│   │   ├── list           # 预约列表
│   │   └── add            # 新增预约
│   ├── record/            # 观测记录
│   │   └── list           # 记录列表
│   ├── news/              # 新闻资讯
│   │   ├── list           # 新闻列表
│   │   └── detail         # 新闻详情
│   └── center/            # 个人中心
├── utils/                 # 工具函数
│   ├── request.js         # HTTP请求封装
│   ├── api.js             # API接口封装
│   └── util.js            # 通用工具函数
├── static/                # 静态资源
│   ├── tabs/              # TabBar图标
│   └── README.md          # 资源说明
├── app.js                 # 小程序逻辑
├── app.json               # 小程序配置
├── app.wxss               # 全局样式
├── project.config.json    # 项目配置
└── sitemap.json           # 网站地图

## 🔧 配置说明

### 1. AppID配置
在 `project.config.json` 中已配置：
```json
{
  "appid": "wxd17d8eb78445f500",
  "libVersion": "3.11.0"
}
```

### 2. 后端API地址
在 `app.js` 中修改 `baseURL`：
```javascript
globalData: {
  baseURL: 'http://localhost:8080'  // 修改为实际后端地址
}
```

### 3. TabBar图标
请参考 `static/README.md` 准备图标文件。

## 🚀 快速开始

### 1. 环境准备
- 安装[微信开发者工具](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)
- 确保后端服务已启动（默认端口8080）

### 2. 导入项目
1. 打开微信开发者工具
2. 选择"导入项目"
3. 选择 `wechat_code` 目录
4. AppID选择：`wxd17d8eb78445f500`

### 3. 配置后端地址
如果后端不在 `localhost:8080`，请修改 `app.js` 中的 `baseURL`。

### 4. 编译运行
点击"编译"按钮，即可在模拟器中查看效果。

### 5. 登录测试
- 测试账号：`user1`
- 测试密码：`123456`

（请确保后端数据库中已有此测试账号）

## 📋 API接口说明

### 用户认证
- `GET /yonghu/login?username=xxx&password=xxx` - 用户登录
- `GET /yonghu/session` - 获取会话信息
- `POST /logout` - 退出登录

### 设备管理
- `GET /ocean_device/page?page=1&limit=10&keywords=xxx` - 设备列表
- `GET /ocean_device/detail/{id}` - 设备详情

### 任务预约
- `GET /mission_booking/page?page=1&limit=10&username=xxx` - 预约列表
- `GET /mission_booking/detail/{id}` - 预约详情
- `POST /mission_booking/add` - 新增预约
- `POST /mission_booking/update` - 更新预约

### 观测记录
- `GET /mission_record/page?page=1&limit=10&username=xxx` - 记录列表

### 新闻资讯
- `GET /news/page?page=1&limit=10` - 新闻列表
- `GET /news/detail/{id}` - 新闻详情

## 🎨 界面特点

### 1. 现代化UI设计
- 渐变色配色方案
- 圆角卡片设计
- 毛玻璃效果
- 阴影层次

### 2. 交互体验
- 下拉刷新
- 上拉加载更多
- 加载状态提示
- 空状态提示
- 错误处理

### 3. 响应式布局
- 适配各种屏幕尺寸
- Flex布局
- Grid布局（菜单）

## ⚠️ 注意事项

### 1. 网络请求配置
确保在微信开发者工具中关闭"不校验合法域名"选项（开发阶段）：
- 点击右上角"详情"
- 勾选"不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书"

### 2. 数据字段映射
微信小程序端的字段与后端保持一致：
- 用户：`zhanghao`（账号）、`mima`（密码）、`xingming`（姓名）
- 设备：`deviceCode`、`deviceName`、`deviceLocation`、`deviceStatus`
- 预约：`deviceCode`、`timeWindow`、`startTime`、`endTime`、`username`、`realname`、`status`、`reply`
- 记录：`deviceCode`、`username`、`beginTime`、`finishTime`、`durationMin`、`remark`
- 新闻：`title`、`introduction`、`picture`、`content`

### 3. 登录状态管理
- 登录成功后，`token` 和 `userInfo` 会保存在本地缓存
- 退出登录会清除所有缓存数据
- 未登录状态访问需要登录的页面会自动跳转到登录页

### 4. 时间格式
- 后端返回的时间格式：`YYYY-MM-DD HH:mm:ss`
- 日期选择器格式：`YYYY-MM-DD`

## 🐛 常见问题

### 1. 请求失败
**问题**：所有请求返回网络错误
**解决**：
- 检查后端服务是否启动
- 检查 `app.js` 中的 `baseURL` 配置
- 检查微信开发者工具的网络请求设置

### 2. 登录失败
**问题**：提示"登录失败"
**解决**：
- 检查数据库中是否有测试账号
- 检查账号密码是否正确
- 查看后端日志确认API是否正常

### 3. 列表为空
**问题**：页面显示"暂无数据"
**解决**：
- 检查数据库中是否有对应数据
- 查看控制台日志确认API返回
- 检查字段映射是否正确

### 4. 图片不显示
**问题**：默认图片显示失败
**解决**：
- 确保 `static/` 目录下有对应的占位图片
- 或使用网络图片URL

## 📝 开发规范

### 1. 代码风格
- 使用ES6语法
- async/await处理异步
- 统一错误处理
- console.log调试信息

### 2. 命名规范
- 页面文件：小写，`list.js`、`detail.js`
- 组件：驼峰，`userCard`
- 变量：驼峰，`userInfo`、`deviceList`
- 常量：大写，`BASE_URL`

### 3. 文件组织
- 每个页面包含4个文件：`.json`、`.wxml`、`.wxss`、`.js`
- 工具函数统一放在 `utils/` 目录
- 静态资源放在 `static/` 目录

## 📄 许可证

MIT License

## 👥 技术支持

如有问题，请联系开发团队。
```

