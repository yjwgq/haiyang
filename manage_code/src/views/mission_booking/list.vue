<template>
  <div style="padding: 20px">
    <div class="list_search_view">
      <!-- 搜索表单 -->
      <el-form :model="searchQuery" class="search_form" inline>
        <el-form-item label="关键词">
          <el-input
            v-model="searchQuery.keywords"
            placeholder="设备编码/用户名"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input
            v-model="searchQuery.username"
            placeholder="请输入用户名"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchQuery.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="待审核" value="待审核" />
            <el-option label="已通过" value="已通过" />
            <el-option label="已拒绝" value="已拒绝" />
            <el-option label="已取消" value="已取消" />
          </el-select>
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
          新增预约
        </el-button>
        <el-button
          type="danger"
          :disabled="selectedRows.length === 0"
          @click="handleBatchDelete"
        >
          <el-icon><Delete /></el-icon>
          批量删除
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
        prop="timeWindow"
        label="预约时段"
        min-width="120"
        show-overflow-tooltip
      />
      <el-table-column
        prop="realname"
        label="申请人"
        min-width="100"
        show-overflow-tooltip
      />
      <el-table-column
        prop="username"
        label="用户账号"
        min-width="120"
        show-overflow-tooltip
      />
      <el-table-column
        prop="startTime"
        label="预约开始时间"
        min-width="160"
        show-overflow-tooltip
      />
      <el-table-column
        prop="endTime"
        label="预约结束时间"
        min-width="160"
        show-overflow-tooltip
      />
      <el-table-column label="状态" min-width="100" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.status === '待审核'" type="info">
            待审核
          </el-tag>
          <el-tag v-else-if="row.status === '已通过' || row.status === '通过'" type="success">
            已通过
          </el-tag>
          <el-tag v-else-if="row.status === '已拒绝' || row.status === '拒绝'" type="danger">
            已拒绝
          </el-tag>
          <el-tag v-else-if="row.status === '已取消' || row.status === '取消'" type="warning">
            已取消
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column
        prop="reply"
        label="审核意见"
        min-width="140"
        show-overflow-tooltip
      />
      <el-table-column label="操作" width="360" align="center" fixed="right">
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
            v-if="row.status === '待审核'"
            type="success"
            size="small"
            link
            @click="handleApproval(row)"
          >
            <el-icon><Select /></el-icon>
            审核
          </el-button>
          <el-button
            v-if="row.status === '已通过' || row.status === '通过'"
            type="warning"
            size="small"
            link
            @click="handleCancel(row)"
          >
            <el-icon><CircleClose /></el-icon>
            取消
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
        <el-form-item label="预约时段" prop="timeWindow">
          <el-input
            v-model="formData.timeWindow"
            placeholder="请输入预约时段"
            :disabled="dialogType === 'detail'"
          />
        </el-form-item>
        <el-form-item label="申请人姓名" prop="realname">
          <el-input
            v-model="formData.realname"
            placeholder="请输入申请人姓名"
            :disabled="dialogType === 'detail'"
          />
        </el-form-item>
        <el-form-item label="用户账号" prop="username">
          <el-input
            v-model="formData.username"
            placeholder="请输入用户账号"
            :disabled="dialogType === 'detail'"
          />
        </el-form-item>
        <el-form-item label="预约开始时间" prop="startTime">
          <el-date-picker
            v-model="formData.startTime"
            type="datetime"
            placeholder="选择预约开始时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
            :disabled="dialogType === 'detail'"
          />
        </el-form-item>
        <el-form-item label="预约结束时间" prop="endTime">
          <el-date-picker
            v-model="formData.endTime"
            type="datetime"
            placeholder="选择预约结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
            :disabled="dialogType === 'detail'"
          />
        </el-form-item>
        <el-form-item v-if="dialogType === 'detail'" label="状态">
          <el-tag v-if="formData.status === '待审核'" type="info">
            待审核
          </el-tag>
          <el-tag
            v-else-if="formData.status === '已通过' || formData.status === '通过'"
            type="success"
          >
            已通过
          </el-tag>
          <el-tag
            v-else-if="formData.status === '已拒绝' || formData.status === '拒绝'"
            type="danger"
          >
            已拒绝
          </el-tag>
          <el-tag
            v-else-if="formData.status === '已取消' || formData.status === '取消'"
            type="warning"
          >
            已取消
          </el-tag>
        </el-form-item>
        <el-form-item
          v-if="dialogType === 'detail' && formData.reply"
          label="审核意见"
        >
          <div>{{ formData.reply }}</div>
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

    <!-- 审核对话框 -->
    <el-dialog
      v-model="approvalDialogVisible"
      title="预约审核"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="approvalFormRef"
        :model="approvalFormData"
        :rules="approvalFormRules"
        label-width="100px"
      >
        <el-form-item label="审核结果" prop="status">
          <el-radio-group v-model="approvalFormData.status">
            <el-radio label="通过">通过</el-radio>
            <el-radio label="拒绝">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见" prop="reply">
          <el-input
            v-model="approvalFormData.reply"
            type="textarea"
            :rows="4"
            placeholder="请输入审核意见"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approvalDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleApprovalSubmit">
          提交审核
        </el-button>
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
  keywords: '',
  username: '',
  status: ''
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
const dialogTitle = ref('新增预约')
const formRef = ref(null)
const formData = ref({
  deviceCode: '',
  timeWindow: '',
  realname: '',
  username: '',
  startTime: '',
  endTime: '',
  status: '待审核'
})

// 表单验证规则
const formRules = {
  deviceCode: [
    { required: true, message: '请输入设备编码', trigger: 'blur' }
  ],
  timeWindow: [
    { required: true, message: '请输入预约时段', trigger: 'blur' }
  ],
  realname: [{ required: true, message: '请输入申请人姓名', trigger: 'blur' }],
  username: [{ required: true, message: '请输入用户账号', trigger: 'blur' }],
  startTime: [
    { required: true, message: '请选择预约开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择预约结束时间', trigger: 'change' }
  ]
}

// 审核对话框
const approvalDialogVisible = ref(false)
const approvalFormRef = ref(null)
const approvalFormData = ref({
  id: null,
  status: '通过',
  reply: ''
})

const approvalFormRules = {
  status: [
    { required: true, message: '请选择审核结果', trigger: 'change' }
  ],
  reply: [
    { required: true, message: '请输入审核意见', trigger: 'blur' }
  ]
}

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
    if (searchQuery.keywords) {
      params.keywords = searchQuery.keywords
    }
    if (searchQuery.username) {
      params.username = searchQuery.username
    }
    if (searchQuery.status) {
      params.status = searchQuery.status
    }

    const res = await $http({
      url: '/mission_booking/page',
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
    keywords: '',
    username: '',
    status: ''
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
  dialogTitle.value = '新增预约'
  formData.value = {
    deviceCode: '',
    timeWindow: '',
    realname: '',
    username: '',
    startTime: '',
    endTime: '',
    status: '待审核'
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogType.value = 'edit'
  dialogTitle.value = '编辑预约'
  try {
    const res = await $http({
      url: `/mission_booking/detail/${row.id}`,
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
  dialogTitle.value = '预约详情'
  try {
    const res = await $http({
      url: `/mission_booking/detail/${row.id}`,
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
    // Element Plus validate 返回 Promise
    await formRef.value.validate()
    
    // 验证通过，提交表单
    const url = dialogType.value === 'add'
      ? '/mission_booking/add'
      : '/mission_booking/update'
    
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
    // 验证失败或请求失败
    if (error && error.message) {
      console.error('提交失败:', error)
      ElMessage.error('提交失败')
    }
    // 如果是表单验证失败，Element Plus 会自动提示，不需要额外处理
  }
}

// 删除
const handleDelete = async (row) => {
  ElMessageBox.confirm('确定要删除该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        const res = await $http({
          url: '/mission_booking/delete',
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
    `确定要删除选中的 ${selectedRows.value.length} 条预约吗？`,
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
          url: '/mission_booking/delete',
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

// 审核
const handleApproval = (row) => {
  approvalFormData.value = {
    id: row.id,
    status: '通过',
    reply: ''
  }
  approvalDialogVisible.value = true
}

// 提交审核
const handleApprovalSubmit = async () => {
  if (!approvalFormRef.value) return
  
  try {
    // Element Plus validate 返回 Promise
    await approvalFormRef.value.validate()
    
    // 验证通过，提交审核
    const res = await $http({
      url: '/mission_booking/audit',
      method: 'post',
      data: approvalFormData.value
    })
    
    if (res.code === 0) {
      ElMessage.success('审核成功')
      approvalDialogVisible.value = false
      getList()
    } else {
      ElMessage.error(res.msg || '审核失败')
    }
  } catch (error) {
    // 验证失败或请求失败
    if (error && error.message) {
      console.error('审核失败:', error)
      ElMessage.error('审核失败')
    }
    // 如果是表单验证失败，Element Plus 会自动提示，不需要额外处理
  }
}

// 取消预约
const handleCancel = async (row) => {
  ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        const res = await $http({
          url: `/mission_booking/cancel/${row.id}`,
          method: 'post'
        })
        if (res.code === 0) {
          ElMessage.success('取消成功')
          getList()
        } else {
          ElMessage.error(res.msg || '取消失败')
        }
      } catch (error) {
        console.error('取消失败:', error)
        ElMessage.error('取消失败')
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
