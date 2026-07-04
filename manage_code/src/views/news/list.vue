<template>
  <div style="padding: 20px">
    <div class="list_search_view">
      <!-- 搜索表单 -->
      <el-form :model="searchQuery" class="search_form" inline>
        <el-form-item label="标题">
          <el-input
            v-model="searchQuery.title"
            placeholder="请输入标题"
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
          新增资讯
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
        prop="title"
        label="标题"
        min-width="200"
        show-overflow-tooltip
      />
      <el-table-column label="封面图片" width="120" align="center">
        <template #default="{ row }">
          <el-image
            v-if="row.picture"
            :src="row.picture"
            :preview-src-list="[row.picture]"
            fit="cover"
            style="width: 80px; height: 60px; border-radius: 4px"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column
        prop="introduction"
        label="简介"
        min-width="250"
        show-overflow-tooltip
      />
      <el-table-column
        prop="addtime"
        label="创建时间"
        min-width="160"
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
      width="900px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="formData.title"
            placeholder="请输入标题"
            :disabled="dialogType === 'detail'"
          />
        </el-form-item>
        <el-form-item label="简介" prop="introduction">
          <el-input
            v-model="formData.introduction"
            type="textarea"
            :rows="3"
            placeholder="请输入简介"
            maxlength="200"
            show-word-limit
            :disabled="dialogType === 'detail'"
          />
        </el-form-item>
        <el-form-item label="封面图片" prop="picture">
          <el-upload
            v-if="dialogType !== 'detail'"
            class="avatar-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
          >
            <img
              v-if="formData.picture"
              :src="formData.picture"
              class="avatar"
            />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <el-image
            v-else-if="formData.picture"
            :src="formData.picture"
            style="width: 200px"
          />
          <span v-else>-</span>
        </el-form-item>
        <el-form-item label="正文内容" prop="content">
          <div v-if="dialogType === 'detail'" v-html="formData.content" style="border: 1px solid #dcdfe6; padding: 10px; min-height: 200px; border-radius: 4px;"></div>
          <div v-else style="border: 1px solid #ccc; width: 100%">
            <Toolbar
              style="border-bottom: 1px solid #ccc"
              :editor="editorRef"
              :default-config="toolbarConfig"
              mode="default"
            />
            <Editor
              style="height: 400px; overflow-y: hidden"
              v-model="formData.content"
              :default-config="editorConfig"
              mode="default"
              @onCreated="handleCreated"
            />
          </div>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance, shallowRef, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import '@wangeditor/editor/dist/css/style.css'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

const { proxy } = getCurrentInstance()
const $http = proxy.$http

// 上传配置
const uploadUrl = ref(process.env.VUE_APP_BASE_API + '/file/upload')
const uploadHeaders = ref({ token: localStorage.getItem('TOKEN') })

// 富文本编辑器
const editorRef = shallowRef()
const toolbarConfig = {}
const editorConfig = {
  placeholder: '请输入内容...',
  MENU_CONF: {
    uploadImage: {
      server: uploadUrl.value,
      headers: uploadHeaders.value,
      fieldName: 'file',
      customInsert(res, insertFn) {
        if (res.code === 0) {
          insertFn(res.data.url, '', res.data.url)
        } else {
          ElMessage.error(res.message || '图片上传失败')
        }
      }
    }
  }
}

const handleCreated = (editor) => {
  editorRef.value = editor
}

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor == null) return
  editor.destroy()
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
const selectedRows = ref([])
const tableRef = ref(null)

// 搜索条件
const searchQuery = reactive({
  title: ''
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
const dialogTitle = ref('新增资讯')
const formRef = ref(null)
const formData = ref({
  title: '',
  introduction: '',
  picture: '',
  content: ''
})

// 表单验证规则
const formRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  introduction: [{ required: true, message: '请输入简介', trigger: 'blur' }],
  content: [{ required: true, message: '请输入正文内容', trigger: 'blur' }]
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
    if (searchQuery.title) {
      params.title = '%' + searchQuery.title + '%'
    }

    const res = await $http({
      url: '/news/page',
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
  searchQuery.title = ''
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
  dialogTitle.value = '新增资讯'
  formData.value = {
    title: '',
    introduction: '',
    picture: '',
    content: ''
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogType.value = 'edit'
  dialogTitle.value = '编辑资讯'
  try {
    const res = await $http({
      url: `/news/detail/${row.id}`,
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
  dialogTitle.value = '资讯详情'
  try {
    const res = await $http({
      url: `/news/detail/${row.id}`,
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

// 上传图片成功
const handleUploadSuccess = (res) => {
  if (res.code === 0) {
    formData.value.picture = res.data.url
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

// 上传前校验
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    const url = dialogType.value === 'add' ? '/news/add' : '/news/update'
    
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
  ElMessageBox.confirm('确定要删除该资讯吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        const res = await $http({
          url: '/news/delete',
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
    `确定要删除选中的 ${selectedRows.value.length} 条资讯吗？`,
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
          url: '/news/delete',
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

.avatar-uploader {
  :deep(.el-upload) {
    border: 1px dashed var(--el-border-color);
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);

    &:hover {
      border-color: var(--el-color-primary);
    }
  }

  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 178px;
    height: 178px;
    text-align: center;
    line-height: 178px;
  }

  .avatar {
    width: 178px;
    height: 178px;
    display: block;
    object-fit: cover;
  }
}
</style>
