<template>
  <div class="study-materials-manage-container">
    <h1>学习资料管理</h1>
    
    <div class="manage-actions">
      <el-button type="primary" @click="openAddDialog">
        <el-icon><Plus /></el-icon>
        添加学习资料
      </el-button>
    </div>
    
    <div class="search-filter">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="标题">
          <el-input v-model="searchForm.title" placeholder="输入标题关键词" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="searchForm.content" placeholder="输入内容关键词" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getMaterialList">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div v-loading="loading" class="materials-table">
      <el-table :data="materialsList" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column label="视频链接" min-width="200">
          <template #default="{ row }">
            <span v-if="row.videoUrl" style="color: #409EFF;">已上传</span>
            <span v-else style="color: #909399;">无</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openEditDialog(row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="confirmDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <div class="pagination">
      <el-pagination
        v-model:current-page="searchForm.pageNum"
        v-model:page-size="searchForm.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑学习资料' : '添加学习资料'"
      width="600px"
    >
      <el-form :model="materialForm" :rules="materialRules" ref="materialFormRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="materialForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="materialForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入内容"
          />
        </el-form-item>
        <el-form-item label="视频上传">
          <el-upload
            class="video-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleVideoSuccess"
            :before-upload="beforeVideoUpload"
            accept="video/*"
          >
            <el-button v-if="!materialForm.videoUrl" type="primary">
              点击上传视频
            </el-button>
            <div v-else class="video-preview">
              <el-button type="primary">
                重新上传
              </el-button>
              <p class="video-url">{{ materialForm.videoUrl }}</p>
            </div>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveMaterial">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { Plus } from '@element-plus/icons-vue'
import { getMaterialList, addMaterial, updateMaterial, deleteMaterial } from '@/api/study'
import { uploadFile } from '@/api/common'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/utils/auth'

export default {
  name: 'StudyMaterialsManage',
  components: {
    Plus
  },
  data() {
    return {
      searchForm: {
        pageNum: 1,
        pageSize: 10,
        title: '',
        content: ''
      },
      materialsList: [],
      total: 0,
      loading: false,
      dialogVisible: false,
      isEdit: false,
      materialForm: {
        id: null,
        title: '',
        content: '',
        videoUrl: ''
      },
      materialRules: {
        title: [
          { required: true, message: '标题不能为空', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '内容不能为空', trigger: 'blur' }
        ]
      },
      uploadUrl: '/api/common/file/upload',
      uploadHeaders: {}
    }
  },
  mounted() {
    this.getMaterialList()
    this.setUploadHeaders()
  },
  methods: {
    setUploadHeaders() {
      const authStore = useAuthStore()
      this.uploadHeaders = {
        'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
      }
    },
    getMaterialList() {
      this.loading = true
      getMaterialList(this.searchForm).then(response => {
        if (response.code === 200) {
          this.materialsList = response.data.rows || []
          this.total = response.data.total || 0
        } else {
          ElMessage.error(response.msg || '获取学习资料列表失败')
        }
      }).catch(error => {
        console.error('获取学习资料列表失败:', error)
        ElMessage.error('获取学习资料列表失败')
      }).finally(() => {
        this.loading = false
      })
    },
    openAddDialog() {
      this.isEdit = false
      this.materialForm = {
        id: null,
        title: '',
        content: '',
        videoUrl: ''
      }
      this.dialogVisible = true
    },
    openEditDialog(row) {
      this.isEdit = true
      this.materialForm = {
        id: row.id,
        title: row.title,
        content: row.content,
        videoUrl: row.videoUrl || ''
      }
      this.dialogVisible = true
    },
    beforeVideoUpload(file) {
      const isVideo = file.type.startsWith('video/')
      const isLt500M = file.size / 1024 / 1024 < 500
      
      if (!isVideo) {
        ElMessage.error('只能上传视频文件!')
        return false
      }
      if (!isLt500M) {
        ElMessage.error('视频文件大小不能超过 500MB!')
        return false
      }
      return true
    },
    handleVideoSuccess(response) {
      if (response.code === 200) {
        this.materialForm.videoUrl = response.data
        ElMessage.success('视频上传成功')
      } else {
        ElMessage.error(response.msg || '视频上传失败')
      }
    },
    saveMaterial() {
      this.$refs.materialFormRef.validate((valid) => {
        if (valid) {
          const requestData = { ...this.materialForm }
          
          if (this.isEdit) {
            updateMaterial(requestData).then(response => {
              if (response.code === 200) {
                ElMessage.success('更新学习资料成功')
                this.dialogVisible = false
                this.getMaterialList()
              } else {
                ElMessage.error(response.msg || '更新学习资料失败')
              }
            }).catch(error => {
              console.error('更新学习资料失败:', error)
              ElMessage.error('更新学习资料失败')
            })
          } else {
            addMaterial(requestData).then(response => {
              if (response.code === 200) {
                ElMessage.success('添加学习资料成功')
                this.dialogVisible = false
                this.getMaterialList()
              } else {
                ElMessage.error(response.msg || '添加学习资料失败')
              }
            }).catch(error => {
              console.error('添加学习资料失败:', error)
              ElMessage.error('添加学习资料失败')
            })
          }
        }
      })
    },
    confirmDelete(row) {
      ElMessageBox.confirm(`确定要删除学习资料 "${row.title}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteMaterial(row.id).then(response => {
          if (response.code === 200) {
            ElMessage.success('删除学习资料成功')
            this.getMaterialList()
          } else {
            ElMessage.error(response.msg || '删除学习资料失败')
          }
        }).catch(error => {
          console.error('删除学习资料失败:', error)
          ElMessage.error('删除学习资料失败')
        })
      }).catch(() => {})
    },
    resetSearch() {
      this.searchForm = {
        pageNum: 1,
        pageSize: 10,
        title: '',
        content: ''
      }
      this.getMaterialList()
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    handleSizeChange(size) {
      this.searchForm.pageSize = size
      this.getMaterialList()
    },
    handleCurrentChange(current) {
      this.searchForm.pageNum = current
      this.getMaterialList()
    }
  }
}
</script>

<style scoped>
.study-materials-manage-container {
  padding: 20px;
}

.manage-actions {
  margin-bottom: 24px;
}

.search-filter {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.materials-table {
  margin-bottom: 30px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.video-uploader {
  width: 100%;
}

.video-preview {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.video-url {
  font-size: 12px;
  color: #909399;
  word-break: break-all;
  margin: 0;
}
</style>
