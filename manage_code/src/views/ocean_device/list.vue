<template>
  <div>
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>海洋设备管理</span>
          <el-button type="primary" @click="handleAdd">新增设备</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keywords" placeholder="设备名称/编码/位置" clearable style="width:200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 数据表格 -->
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="deviceCode" label="设备编码" width="120" />
        <el-table-column prop="deviceName" label="设备名称" min-width="150" />
        <el-table-column prop="deviceLocation" label="设备位置" min-width="150" />
        <el-table-column prop="model" label="型号" width="120" />
        <el-table-column prop="deviceStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.deviceStatus === '正常' ? 'success' : 'warning'">{{ row.deviceStatus }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="图片预览" width="120">
          <template #default="{ row }">
            <el-image v-if="row.pictures" :src="row.pictures" :preview-src-list="[row.pictures]" fit="cover" style="width: 80px; height: 60px; border-radius: 4px" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        style="margin-top:16px;text-align:right"
        v-model:current-page="query.page"
        v-model:page-size="query.limit"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="设备编码" prop="deviceCode">
          <el-input v-model="form.deviceCode" placeholder="请输入设备编码" />
        </el-form-item>
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="form.deviceName" placeholder="请输入设备名称" />
        </el-form-item>
        <el-form-item label="设备位置" prop="deviceLocation">
          <el-input v-model="form.deviceLocation" placeholder="请输入设备位置" />
        </el-form-item>
        <el-form-item label="型号" prop="model">
          <el-input v-model="form.model" placeholder="请输入型号" />
        </el-form-item>
        <el-form-item label="设备状态" prop="deviceStatus">
          <el-select v-model="form.deviceStatus" placeholder="请选择" style="width:100%">
            <el-option label="正常" value="正常" />
            <el-option label="维护中" value="维护中" />
            <el-option label="故障" value="故障" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备图片">
          <el-upload
            class="avatar-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
          >
            <img
              v-if="form.pictures"
              :src="form.pictures"
              class="avatar"
            />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="设备说明" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入设备说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'OceanDeviceList',
  data() {
    return {
      query: {
        keywords: '',
        page: 1,
        limit: 10,
        sort: 'id',
        order: 'desc'
      },
      tableData: [],
      total: 0,
      loading: false,
      dialogVisible: false,
      dialogTitle: '',
      form: {},
      rules: {
        deviceCode: [{ required: true, message: '请输入设备编码', trigger: 'blur' }],
        deviceName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
        deviceStatus: [{ required: true, message: '请选择设备状态', trigger: 'change' }]
      },
      submitting: false,
      uploadUrl: process.env.VUE_APP_BASE_API + '/file/upload',
      uploadHeaders: { token: localStorage.getItem('TOKEN') }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.loading = true
      this.$http.get('/ocean_device/page', { params: this.query })
        .then(res => {
          if (res.code === 0) {
            this.tableData = res.data.rows
            this.total = res.data.total
          } else {
            ElMessage.error(res.message || '加载失败')
          }
        })
        .catch(() => {
          ElMessage.error('网络错误')
        })
        .finally(() => {
          this.loading = false
        })
    },
    resetQuery() {
      this.query = {
        keywords: '',
        page: 1,
        limit: 10,
        sort: 'id',
        order: 'desc'
      }
      this.loadData()
    },
    handleAdd() {
      this.dialogTitle = '新增设备'
      this.form = { deviceStatus: '正常' }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑设备'
      this.form = { ...row }
      this.dialogVisible = true
    },
    handleSubmit() {
      this.$refs.formRef.validate(valid => {
        if (!valid) return
        
        this.submitting = true
        const url = this.form.id ? '/ocean_device/update' : '/ocean_device/add'
        this.$http.post(url, this.form)
          .then(res => {
            if (res.code === 0) {
              ElMessage.success('操作成功')
              this.dialogVisible = false
              this.loadData()
            } else {
              ElMessage.error(res.message || '操作失败')
            }
          })
          .catch(() => {
            ElMessage.error('网络错误')
          })
          .finally(() => {
            this.submitting = false
          })
      })
    },
    handleDelete(row) {
      ElMessageBox.confirm(`确定要删除设备【${row.deviceName}】吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http.post('/ocean_device/delete', [row.id])
          .then(res => {
            if (res.code === 0) {
              ElMessage.success('删除成功')
              this.loadData()
            } else {
              ElMessage.error(res.message || '删除失败')
            }
          })
          .catch(() => {
            ElMessage.error('网络错误')
          })
      }).catch(() => {})
    },
    resetForm() {
      this.form = {}
      this.$refs.formRef?.clearValidate()
    },
    handleUploadSuccess(res) {
      if (res.code === 0) {
        this.form.pictures = res.data.url
        ElMessage.success('上传成功')
      } else {
        ElMessage.error(res.message || '上传失败')
      }
    },
    beforeUpload(file) {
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
  }
}
</script>

<style scoped>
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
