<template>
  <el-container style="height:100vh">
    <el-aside width="200px" style="background:#304156">
      <div class="logo">
        <h3 style="color:#fff;text-align:center;padding:16px 0">智慧海洋</h3>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff">
        <el-menu-item index="/">
          <el-icon><House /></el-icon>
          <span>首页概览</span>
        </el-menu-item>
        <el-menu-item index="/ocean_device">
          <el-icon><Monitor /></el-icon>
          <span>海洋设备</span>
        </el-menu-item>
        <el-menu-item index="/mission_booking">
          <el-icon><Tickets /></el-icon>
          <span>任务预约</span>
        </el-menu-item>
        <el-menu-item index="/mission_record">
          <el-icon><Document /></el-icon>
          <span>观测记录</span>
        </el-menu-item>
        <el-menu-item index="/news">
          <el-icon><Reading /></el-icon>
          <span>新闻资讯</span>
        </el-menu-item>
        <el-menu-item index="/syslog">
          <el-icon><List /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="display:flex;justify-content:space-between;align-items:center;border-bottom:1px solid #e4e7ed">
        <div></div>
        <div>
          <span style="margin-right:16px">{{ username }}</span>
          <el-button size="small" @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      <el-main style="background:#f0f2f5">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { House, Monitor, Tickets, Document, Reading, List } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'LayoutIndex',
  components: { House, Monitor, Tickets, Document, Reading, List },
  data() {
    return {
      username: localStorage.getItem('USERNAME') || '管理员'
    }
  },
  methods: {
    handleLogout() {
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('TOKEN')
        localStorage.removeItem('USERNAME')
        localStorage.removeItem('ROLE')
        this.$store.commit('setToken', '')
        ElMessage.success('已退出登录')
        this.$router.push('/login')
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.logo {
  border-bottom: 1px solid #1f2d3d;
}
</style>
