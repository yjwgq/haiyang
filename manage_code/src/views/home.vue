<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" style="color: #409EFF;"><Monitor /></el-icon>
            <div class="stat-info">
              <div class="stat-title">设备总数</div>
              <div class="stat-value">{{ statistics.deviceTotal || 0 }}</div>
              <div class="stat-sub">在线: {{ statistics.deviceOnline || 0 }} / 离线: {{ statistics.deviceOffline || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" style="color: #67C23A;"><Tickets /></el-icon>
            <div class="stat-info">
              <div class="stat-title">任务预约</div>
              <div class="stat-value">{{ statistics.bookingTotal || 0 }}</div>
              <div class="stat-sub">待审核: {{ statistics.bookingPending || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" style="color: #E6A23C;"><Document /></el-icon>
            <div class="stat-info">
              <div class="stat-title">观测记录</div>
              <div class="stat-value">{{ statistics.recordTotal || 0 }}</div>
              <div class="stat-sub">观测数据记录</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" style="color: #F56C6C;"><User /></el-icon>
            <div class="stat-info">
              <div class="stat-title">用户数量</div>
              <div class="stat-value">{{ statistics.userTotal || 0 }}</div>
              <div class="stat-sub">注册用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>设备状态分布</span>
          </template>
          <div ref="deviceStatusChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>设备类型分布</span>
          </template>
          <div ref="deviceTypeChart" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <span>预约趋势（近30天）</span>
          </template>
          <div ref="bookingTrendChart" style="width: 100%; height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 地图区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <span>设备地理分布（高德地图）</span>
          </template>
          <div ref="deviceMap" style="width: 100%; height: 500px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { Monitor, Tickets, Document, User } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import http from '@/utils/http'

export default {
  name: 'Home',
  components: { Monitor, Tickets, Document, User },
  data() {
    return {
      statistics: {
        deviceTotal: 0,
        deviceOnline: 0,
        deviceOffline: 0,
        bookingTotal: 0,
        bookingPending: 0,
        bookingApproved: 0,
        recordTotal: 0,
        userTotal: 0
      },
      charts: {
        deviceStatus: null,
        deviceType: null,
        bookingTrend: null
      },
      map: null,
      loading: false
    }
  },
  mounted() {
    this.loadStatistics()
    this.initCharts()
    this.initMap()
  },
  beforeUnmount() {
    // 销毁图表实例
    Object.values(this.charts).forEach(chart => chart?.dispose())
    this.map?.destroy()
  },
  methods: {
        async loadStatistics() {
          try {
            this.loading = true
            const res = await http.get('/dashboard/statistics')
            if (res.code === 0 && res.data) {
              this.statistics = {
                deviceTotal: res.data.deviceTotal || 0,
                deviceOnline: res.data.deviceOnline || 0,
                deviceOffline: res.data.deviceOffline || 0,
                bookingTotal: res.data.bookingTotal || 0,
                bookingPending: res.data.bookingPending || 0,
                bookingApproved: res.data.bookingApproved || 0,
                recordTotal: res.data.recordTotal || 0,
                userTotal: res.data.userTotal || 0
              }
            }
          } catch (error) {
            console.error('加载统计数据失败:', error)
            // 401 错误已经在 http.js 中处理，这里只处理其他错误
            if (!error.response || error.response.status !== 401) {
              this.$message.error('加载统计数据失败，请刷新页面重试')
            }
          } finally {
            this.loading = false
          }
        },

    async initCharts() {
      // 等待 DOM 完全渲染并获得尺寸
      await this.$nextTick()
      
      // 使用 setTimeout 确保 DOM 元素有正确的 clientWidth 和 clientHeight
      setTimeout(async () => {
        try {
          // 确保所有图表容器都存在
          if (!this.$refs.deviceStatusChart || !this.$refs.deviceTypeChart || !this.$refs.bookingTrendChart) {
            console.warn('图表DOM元素未找到')
            return
          }
          
          // 初始化设备状态图表
          if (!this.charts.deviceStatus) {
            this.charts.deviceStatus = echarts.init(this.$refs.deviceStatusChart)
          }
          await this.loadDeviceStatusChart()

          // 初始化设备类型图表
          if (!this.charts.deviceType) {
            this.charts.deviceType = echarts.init(this.$refs.deviceTypeChart)
          }
          await this.loadDeviceTypeChart()

          // 初始化预约趋势图表
          if (!this.charts.bookingTrend) {
            this.charts.bookingTrend = echarts.init(this.$refs.bookingTrendChart)
          }
          await this.loadBookingTrendChart()

          // 响应式调整
          window.addEventListener('resize', this.handleResize)
        } catch (error) {
          console.error('初始化图表失败:', error)
        }
      }, 100)
    },

    handleResize() {
      Object.values(this.charts).forEach(chart => chart?.resize())
    },

    async loadDeviceStatusChart() {
      if (!this.charts.deviceStatus) {
        console.warn('设备状态图表未初始化')
        return
      }
      
      try {
        let chartData = []
        try {
          const res = await http.get('/dashboard/device-status-chart')
          if (res.code === 0 && res.data && Array.isArray(res.data)) {
            chartData = res.data
          }
        } catch (error) {
          console.error('获取设备状态数据失败:', error)
        }
        
        // 确保数据有效
        const validData = chartData.filter(item => item && item.name != null && item.value != null)
        
        const option = {
          tooltip: {
            trigger: 'item',
            formatter: '{b}: {c} ({d}%)'
          },
          legend: {
            orient: 'vertical',
            left: 'left'
          },
          series: [
            {
              name: '设备状态',
              type: 'pie',
              radius: '60%',
              center: ['60%', '50%'],
              data: validData.length > 0 ? validData : [{ name: '暂无数据', value: 0 }],
              emphasis: {
                itemStyle: {
                  shadowBlur: 10,
                  shadowOffsetX: 0,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              }
            }
          ]
        }
        this.charts.deviceStatus.setOption(option, true)
      } catch (error) {
        console.error('加载设备状态图表失败:', error)
      }
    },

    async loadDeviceTypeChart() {
      if (!this.charts.deviceType) {
        console.warn('设备类型图表未初始化')
        return
      }
      
      try {
        let chartData = []
        try {
          const res = await http.get('/dashboard/device-type-chart')
          if (res.code === 0 && res.data && Array.isArray(res.data)) {
            chartData = res.data
          }
        } catch (error) {
          console.error('获取设备类型数据失败:', error)
        }
        
        // 确保数据有效
        const validData = chartData.filter(item => item && item.name != null && item.value != null)
        
        const option = {
          tooltip: {
            trigger: 'item',
            formatter: '{b}: {c} ({d}%)'
          },
          legend: {
            orient: 'vertical',
            right: 'right'
          },
          series: [
            {
              name: '设备类型',
              type: 'pie',
              radius: ['40%', '70%'],
              center: ['40%', '50%'],
              avoidLabelOverlap: false,
              label: {
                show: false,
                position: 'center'
              },
              emphasis: {
                label: {
                  show: true,
                  fontSize: '20',
                  fontWeight: 'bold'
                }
              },
              labelLine: {
                show: false
              },
              data: validData.length > 0 ? validData : [{ name: '暂无数据', value: 0 }]
            }
          ]
        }
        this.charts.deviceType.setOption(option, true)
      } catch (error) {
        console.error('加载设备类型图表失败:', error)
      }
    },

    async loadBookingTrendChart() {
      if (!this.charts.bookingTrend) {
        console.warn('预约趋势图表未初始化')
        return
      }

      // 默认空数据
      let dates = ['暂无数据']
      let counts = [0]

      try {
        try {
          const res = await http.get('/dashboard/booking-trend')
          
          // 安全地提取数据
          if (res && res.code === 0 && res.data && res.data.dates && Array.isArray(res.data.dates) && res.data.dates.length > 0) {
            const tempDates = []
            const tempCounts = []
            
            res.data.dates.forEach(item => {
              if (item && typeof item === 'object') {
                const date = item.date || item.DATE
                const count = item.count || item.COUNT
                
                if (date != null) {
                  tempDates.push(String(date))
                  tempCounts.push(typeof count === 'number' ? count : (parseInt(count) || 0))
                }
              }
            })
            
            // 只有当我们成功提取到数据时才替换默认值
            if (tempDates.length > 0) {
              dates = tempDates
              counts = tempCounts
            }
          }
        } catch (error) {
          console.error('加载预约趋势数据失败:', error)
        }

        // 渲染图表（无论是真实数据还是空数据）
        const option = {
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'cross'
            }
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '10%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            boundaryGap: false,
            data: dates,
            axisLabel: {
              rotate: 45,
              interval: 0
            }
          },
          yAxis: {
            type: 'value',
            minInterval: 1
          },
          series: [
            {
              name: '预约数量',
              type: 'line',
              smooth: true,
              data: counts,
              itemStyle: {
                color: '#409EFF'
              },
              lineStyle: {
                color: '#409EFF',
                width: 2
              }
            }
          ]
        }
        
        this.charts.bookingTrend.setOption(option, true)
      } catch (error) {
        console.error('设置预约趋势图表失败:', error)
      }
    },

    async initMap() {
      try {
        await this.$nextTick()
        
        // 检查高德地图 AMap 是否已加载
        if (!window.AMap) {
          console.warn('高德地图未加载，等待加载...')
          // 等待一段时间后重试
          setTimeout(() => {
            if (window.AMap) {
              this.createMap()
            } else {
              console.warn('高德地图加载失败，跳过地图初始化')
              if (this.$refs.deviceMap) {
                this.$refs.deviceMap.innerHTML = '<div style="text-align:center;padding-top:200px;color:#909399;">地图加载失败，请检查网络连接或API Key配置</div>'
              }
            }
          }, 2000)
          return
        }

        this.createMap()
      } catch (error) {
        console.error('初始化地图失败:', error)
        if (this.$refs.deviceMap) {
          this.$refs.deviceMap.innerHTML = '<div style="text-align:center;padding-top:200px;color:#909399;">地图初始化失败: ' + error.message + '</div>'
        }
      }
    },

    createMap() {
      try {
        const AMap = window.AMap
        
        this.map = new AMap.Map(this.$refs.deviceMap, {
          zoom: 5,
          center: [121.48, 31.22], // 默认中心点（上海）
          viewMode: '2D'
        })

        this.map.addControl(new AMap.Scale())
        this.map.addControl(new AMap.ToolBar())

        this.loadDeviceMarkers(AMap)
      } catch (error) {
        console.error('创建地图失败:', error)
        if (this.$refs.deviceMap) {
          this.$refs.deviceMap.innerHTML = '<div style="text-align:center;padding-top:200px;color:#909399;">地图创建失败: ' + error.message + '</div>'
        }
      }
    },

    async loadDeviceMarkers(AMap) {
      try {
        const res = await http.get('/dashboard/device-map')
        if (res.code === 0 && res.data) {
          res.data.forEach(device => {
            // 如果设备有经纬度信息
            if (device.latitude && device.longitude) {
              const marker = new AMap.Marker({
                position: [device.longitude, device.latitude],
                title: device.name
              })

              // 点击标记显示详情
              const infoContent = `
                <div style="padding: 10px;">
                  <h4 style="margin:0 0 10px 0;">${device.name}</h4>
                  <p style="margin:5px 0;">位置: ${device.location || '未知'}</p>
                  <p style="margin:5px 0;">状态: <span style="color:${device.status === '在线' ? '#67C23A' : '#F56C6C'};">${device.status || '未知'}</span></p>
                </div>
              `
              const infoWindow = new AMap.InfoWindow({
                content: infoContent
              })

              marker.on('click', () => {
                infoWindow.open(this.map, marker.getPosition())
              })

              this.map.add(marker)
            }
          })

          // 如果有设备，调整地图视野到第一个设备位置
          if (res.data.length > 0) {
            const firstDevice = res.data.find(d => d.latitude && d.longitude)
            if (firstDevice) {
              this.map.setZoomAndCenter(10, [firstDevice.longitude, firstDevice.latitude])
            }
          }
        }
      } catch (error) {
        console.error('加载设备标记失败:', error)
      }
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stat-card {
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  font-size: 48px;
  margin-right: 20px;
}

.stat-info {
  flex: 1;
}

.stat-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
  line-height: 1;
}

.stat-sub {
  font-size: 12px;
  color: #C0C4CC;
}
</style>
