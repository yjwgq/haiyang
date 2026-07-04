<template>
  <div style="padding: 20px">
    <div class="list_search_view">
      <!-- 搜索表单 -->
      <el-form :model="searchQuery" class="search_form" inline>
        <el-form-item label="任务编号">
          <el-input
            v-model="searchQuery.missionCode"
            placeholder="请输入任务编号"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="设备名称">
          <el-input
            v-model="searchQuery.deviceName"
            placeholder="请输入设备名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="操作人员">
          <el-input
            v-model="searchQuery.operator"
            placeholder="请输入操作人员"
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
        <el-button type="success" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增记录
        </el-button>
        <el-button
          type="danger"
          :disabled="selectedRows.length === 0"
          @click="handleBatchDelete"
        >
          <el-icon><Delete /></el-icon>
          批量删除
        </el-button>
        <el-button type="warning" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出Excel
        </el-button>
        <el-button type="info" @click="handleStatistics">
          <el-icon><DataAnalysis /></el-icon>
          统计分析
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
        prop="deviceCode"
        label="设备编码"
        min-width="140"
        show-overflow-tooltip
      />
      <el-table-column
        prop="username"
        label="用户名"
        min-width="120"
        show-overflow-tooltip
      />
      <el-table-column
        prop="beginTime"
        label="开始时间"
        min-width="160"
        show-overflow-tooltip
      />
      <el-table-column
        prop="finishTime"
        label="结束时间"
        min-width="160"
        show-overflow-tooltip
      />
      <el-table-column
        prop="durationMin"
        label="持续时长(分钟)"
        min-width="130"
        align="center"
      >
        <template #default="{ row }">
          {{ row.durationMin || '-' }}
        </template>
      </el-table-column>
      <el-table-column
        prop="remark"
        label="备注"
        min-width="200"
        show-overflow-tooltip
      />
      <el-table-column label="操作" width="260" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="info" size="small" link @click="handleDetail(row)">
            <el-icon><View /></el-icon>
            详情
          </el-button>
          <el-button
            type="primary"
            size="small"
            link
            @click="handleEdit(row)"
          >
            <el-icon><Edit /></el-icon>
            修改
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-form-item label="设备编码" prop="deviceCode">
          <el-input
            v-model="formData.deviceCode"
            placeholder="请输入设备编码"
            :disabled="dialogType === 'detail'"
          />
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="formData.username"
            placeholder="请输入用户名"
            :disabled="dialogType === 'detail'"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="beginTime">
          <el-date-picker
            v-model="formData.beginTime"
            type="datetime"
            placeholder="选择开始时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
            :disabled="dialogType === 'detail'"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="finishTime">
          <el-date-picker
            v-model="formData.finishTime"
            type="datetime"
            placeholder="选择结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
            :disabled="dialogType === 'detail'"
          />
        </el-form-item>
        <el-form-item v-if="dialogType === 'detail'" label="持续时长">
          <span>{{ formData.durationMin || '-' }} 分钟</span>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="4"
            placeholder="请输入备注"
            :disabled="dialogType === 'detail'"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button
          v-if="dialogType !== 'detail'"
          type="primary"
          @click="handleSubmit"
        >
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 统计分析对话框 -->
    <el-dialog
      v-model="statisticsDialogVisible"
      title="统计分析"
      width="600px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="总记录数">
          {{ statistics.totalRecords }}
        </el-descriptions-item>
        <el-descriptions-item label="总任务时长">
          {{ statistics.totalDuration ? statistics.totalDuration.toFixed(2) : 0 }} 小时
        </el-descriptions-item>
        <el-descriptions-item label="平均时长">
          {{ statistics.avgDuration ? statistics.avgDuration.toFixed(2) : 0 }} 小时
        </el-descriptions-item>
        <el-descriptions-item label="最长时长">
          {{ statistics.maxDuration ? statistics.maxDuration.toFixed(2) : 0 }} 小时
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as XLSX from 'xlsx'

const { proxy } = getCurrentInstance()
const $http = proxy.$http

// 表格数据
const tableData = ref([])
const loading = ref(false)
const selectedRows = ref([])
const tableRef = ref(null)

// 搜索条件
const searchQuery = reactive({
  missionCode: '',
  deviceName: '',
  operator: ''
})

// 分页
const pagination = reactive({
  page: 1,
  limit: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogType = ref('add') // add, edit, detail
const dialogTitle = ref('新增记录')
const formRef = ref(null)
const formData = ref({
  deviceCode: '',
  username: '',
  beginTime: '',
  finishTime: '',
  remark: ''
})

// 表单验证规则
const formRules = {
  deviceCode: [
    { required: true, message: '请输入设备编码', trigger: 'blur' }
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  beginTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  finishTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ]
}

// 统计数据
const statisticsDialogVisible = ref(false)
const statistics = ref({
  totalRecords: 0,
  totalDuration: 0,
  avgDuration: 0,
  maxDuration: 0
})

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
    if (searchQuery.missionCode) {
      params.missionCode = '%' + searchQuery.missionCode + '%'
    }
    if (searchQuery.deviceName) {
      params.deviceName = '%' + searchQuery.deviceName + '%'
    }
    if (searchQuery.operator) {
      params.operator = '%' + searchQuery.operator + '%'
    }

    const res = await $http({
      url: '/mission_record/page',
      method: 'get',
      params
    })

    if (res.code === 0) {
      tableData.value = res.data.rows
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
    missionCode: '',
    deviceName: '',
    operator: ''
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

// 新增
const handleAdd = () => {
  dialogType.value = 'add'
  dialogTitle.value = '新增记录'
  formData.value = {
    deviceCode: '',
    username: '',
    beginTime: '',
    finishTime: '',
    remark: ''
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogType.value = 'edit'
  dialogTitle.value = '编辑记录'
  try {
    const res = await $http({
      url: `/mission_record/detail/${row.id}`,
      method: 'get'
    })
    if (res.code === 0) {
      formData.value = { ...res.data }
      dialogVisible.value = true
    }
  } catch (error) {
    console.error('获取详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 详情
const handleDetail = async (row) => {
  dialogType.value = 'detail'
  dialogTitle.value = '记录详情'
  try {
    const res = await $http({
      url: `/mission_record/detail/${row.id}`,
      method: 'get'
    })
    if (res.code === 0) {
      formData.value = { ...res.data }
      dialogVisible.value = true
    }
  } catch (error) {
    console.error('获取详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    const url = dialogType.value === 'add'
      ? '/mission_record/add'
      : '/mission_record/update'
    
    const res = await $http({
      url,
      method: 'post',
      data: formData.value
    })
    
    if (res.code === 0) {
      ElMessage.success(
        dialogType.value === 'add' ? '新增成功' : '修改成功'
      )
      dialogVisible.value = false
      getList()
    } else {
      ElMessage.error(res.msg || '提交失败')
    }
  } catch (error) {
    if (error && error.message) {
      console.error('提交失败:', error)
      ElMessage.error('提交失败')
    }
  }
}

// 删除
const handleDelete = async (row) => {
  ElMessageBox.confirm('确定要删除该记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        const res = await $http({
          url: '/mission_record/delete',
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
    `确定要删除选中的 ${selectedRows.value.length} 条记录吗？`,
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
          url: '/mission_record/delete',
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

// 导出Excel
const handleExport = () => {
  if (tableData.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }

  // 准备导出数据
  const exportData = tableData.value.map((row, index) => ({
    序号: index + 1,
    任务编号: row.missionCode,
    设备名称: row.deviceName,
    设备类型: row.deviceType,
    操作人员: row.operator,
    开始时间: row.startTime,
    结束时间: row.endTime,
    持续时长: row.duration ? row.duration.toFixed(2) + '小时' : '-',
    观测数据: row.observationData,
    备注: row.remark || ''
  }))

  // 创建工作簿
  const ws = XLSX.utils.json_to_sheet(exportData)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, '观测记录')

  // 导出文件
  const fileName = `观测记录_${new Date().getTime()}.xlsx`
  XLSX.writeFile(wb, fileName)

  ElMessage.success('导出成功')
}

// 统计分析
const handleStatistics = async () => {
  try {
    const res = await $http({
      url: '/mission_record/statistics',
      method: 'get'
    })
    if (res.code === 0) {
      statistics.value = res.data
      statisticsDialogVisible.value = true
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('获取统计数据失败')
  }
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
