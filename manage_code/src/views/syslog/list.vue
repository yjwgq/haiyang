<template>
  <div style="padding: 20px">
    <div class="list_search_view">
      <!-- 搜索表单 -->
      <el-form :model="searchQuery" class="search_form" inline>
        <el-form-item label="操作用户">
          <el-input
            v-model="searchQuery.username"
            placeholder="请输入用户名"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="操作描述">
          <el-input
            v-model="searchQuery.operation"
            placeholder="请输入操作描述"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><RefreshLeft /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 操作按钮 -->
      <div class="btn_view" style="margin-bottom: 16px">
        <el-button
          type="danger"
          :disabled="selectedRows.length === 0"
          @click="handleBatchDelete"
        >
          <el-icon><Delete /></el-icon>
          批量删除
        </el-button>
        <el-button type="warning" @click="handleClearAll">
          <el-icon><DeleteFilled /></el-icon>
          清空日志
        </el-button>
      </div>
    </div>

    <!-- 数据表格 -->
    <el-table
      ref="tableRef"
      v-loading="loading"
      :data="tableData"
      border
      stripe
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" label="序号" width="70" align="center" />
      <el-table-column
        prop="username"
        label="操作用户"
        min-width="120"
        show-overflow-tooltip
      />
      <el-table-column
        prop="operation"
        label="操作描述"
        min-width="150"
        show-overflow-tooltip
      />
      <el-table-column
        prop="method"
        label="请求方法"
        min-width="250"
        show-overflow-tooltip
      />
      <el-table-column
        prop="params"
        label="请求参数"
        min-width="200"
        show-overflow-tooltip
      >
        <template #default="{ row }">
          <el-tooltip
            v-if="row.params && row.params.length > 50"
            :content="row.params"
            placement="top"
          >
            <span>{{ row.params.substring(0, 50) }}...</span>
          </el-tooltip>
          <span v-else>{{ row.params || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column
        prop="time"
        label="执行时长(ms)"
        min-width="120"
        align="center"
        sortable
      >
        <template #default="{ row }">
          <el-tag v-if="row.time < 100" type="success" size="small">
            {{ row.time }}
          </el-tag>
          <el-tag
            v-else-if="row.time >= 100 && row.time < 500"
            type="warning"
            size="small"
          >
            {{ row.time }}
          </el-tag>
          <el-tag v-else type="danger" size="small">{{ row.time }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column
        prop="ip"
        label="IP地址"
        min-width="140"
        show-overflow-tooltip
      />
      <el-table-column
        prop="addtime"
        label="操作时间"
        min-width="160"
        show-overflow-tooltip
        sortable
      />
      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="info" size="small" link @click="handleDetail(row)">
            <el-icon><View /></el-icon>
            详情
          </el-button>
          <el-button
            type="danger"
            size="small"
            link
            @click="handleDelete(row)"
          >
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pagination.page"
      v-model:page-size="pagination.limit"
      :total="pagination.total"
      :page-sizes="[10, 20, 30, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      background
      style="margin-top: 20px; justify-content: flex-end"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />

    <!-- 详情对话框 -->
    <el-dialog v-model="dialogVisible" title="日志详情" width="700px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="操作用户">
          {{ detailData.username }}
        </el-descriptions-item>
        <el-descriptions-item label="操作描述">
          {{ detailData.operation }}
        </el-descriptions-item>
        <el-descriptions-item label="请求方法">
          {{ detailData.method }}
        </el-descriptions-item>
        <el-descriptions-item label="请求参数">
          <div style="max-height: 200px; overflow-y: auto; word-break: break-all">
            {{ detailData.params }}
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="执行时长">
          {{ detailData.time }} 毫秒
        </el-descriptions-item>
        <el-descriptions-item label="IP地址">
          {{ detailData.ip }}
        </el-descriptions-item>
        <el-descriptions-item label="操作时间">
          {{ detailData.addtime }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const { proxy } = getCurrentInstance()
const $http = proxy.$http

// 表格数据
const tableData = ref([])
const loading = ref(false)
const selectedRows = ref([])
const tableRef = ref(null)

// 搜索条件
const searchQuery = reactive({
  username: '',
  operation: ''
})

// 分页
const pagination = reactive({
  page: 1,
  limit: 10,
  total: 0
})

// 详情对话框
const dialogVisible = ref(false)
const detailData = ref({})

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      limit: pagination.limit,
      sort: 'id',
      order: 'desc'
    }

    // 添加搜索条件
    if (searchQuery.username) {
      params.username = '%' + searchQuery.username + '%'
    }
    if (searchQuery.operation) {
      params.operation = '%' + searchQuery.operation + '%'
    }

    const res = await $http({
      url: '/syslog/page',
      method: 'get',
      params
    })

    if (res.code === 0) {
      tableData.value = res.data.list
      pagination.total = res.data.total
    }
  } catch (error) {
    console.error('获取列表失败:', error)
    ElMessage.error('获取列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  getList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(searchQuery, {
    username: '',
    operation: ''
  })
  pagination.page = 1
  getList()
}

// 分页事件
const handleSizeChange = (size) => {
  pagination.limit = size
  getList()
}

const handleCurrentChange = (page) => {
  pagination.page = page
  getList()
}

// 表格选择
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 详情
const handleDetail = async (row) => {
  try {
    const res = await $http({
      url: `/syslog/detail/${row.id}`,
      method: 'get'
    })
    if (res.code === 0) {
      detailData.value = res.data
      dialogVisible.value = true
    }
  } catch (error) {
    console.error('获取详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 删除
const handleDelete = async (row) => {
  ElMessageBox.confirm('确定要删除该日志吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        const res = await $http({
          url: '/syslog/delete',
          method: 'post',
          data: [row.id]
        })
        if (res.code === 0) {
          ElMessage.success('删除成功')
          getList()
        }
      } catch (error) {
        console.error('删除失败:', error)
        ElMessage.error('删除失败')
      }
    })
    .catch(() => {})
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的数据')
    return
  }
  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedRows.value.length} 条日志吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )
    .then(async () => {
      try {
        const ids = selectedRows.value.map((row) => row.id)
        const res = await $http({
          url: '/syslog/delete',
          method: 'post',
          data: ids
        })
        if (res.code === 0) {
          ElMessage.success('删除成功')
          getList()
        }
      } catch (error) {
        console.error('删除失败:', error)
        ElMessage.error('删除失败')
      }
    })
    .catch(() => {})
}

// 清空所有日志
const handleClearAll = () => {
  ElMessageBox.confirm(
    '确定要清空所有操作日志吗？此操作不可恢复！',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    }
  )
    .then(async () => {
      try {
        // 获取所有ID并删除
        const allIds = tableData.value.map((row) => row.id)
        if (allIds.length === 0) {
          ElMessage.warning('当前没有日志可清空')
          return
        }
        const res = await $http({
          url: '/syslog/delete',
          method: 'post',
          data: allIds
        })
        if (res.code === 0) {
          ElMessage.success('清空成功')
          getList()
        }
      } catch (error) {
        console.error('清空失败:', error)
        ElMessage.error('清空失败')
      }
    })
    .catch(() => {})
}

// 初始化
onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.list_search_view {
  margin-bottom: 16px;
  background: #fff;
  padding: 16px;
  border-radius: 4px;

  .search_form {
    margin-bottom: 0;
  }
}
</style>
