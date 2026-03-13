<template>
  <div class="study-log-container">
    <h1>学习过程反馈与记录</h1>
    
    <div class="log-actions">
      <el-button type="primary" @click="dialogVisible = true">
        <el-icon><Plus /></el-icon>
        添加学习记录
      </el-button>
    </div>
    
    <div class="log-filters">
      <el-form :inline="true" :model="filterForm" class="demo-form-inline">
        <el-form-item label="资料ID">
          <el-input v-model="filterForm.materialId" placeholder="输入资料ID（可选）" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getLogList">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="log-list" v-loading="loading">
      <el-card v-for="log in logList" :key="log.id" shadow="hover">
        <div class="log-header">
          <h3>{{ log.title }}</h3>
          <div class="log-meta">
            <span class="log-time">{{ formatDate(log.createTime) }}</span>
            <div class="log-score">
              <el-rate v-model="log.feedbackScore" disabled :max="5" />
              <span class="score-text">{{ log.feedbackScore }}分</span>
            </div>
          </div>
        </div>
        
        <div class="log-content">
          <p>{{ log.content }}</p>
        </div>
        
        <div class="log-info">
          <span class="log-duration">学习时长：{{ log.durationMinutes }}分钟</span>
        </div>
        
        <div class="log-actions">
          <el-button type="primary" size="small" @click="openDetailDialog(log)">
            查看详情
          </el-button>
          <el-button type="success" size="small" @click="openEditDialog(log)">
            编辑
          </el-button>
          <el-button type="danger" size="small" @click="confirmDelete(log)">
            删除
          </el-button>
        </div>
      </el-card>
      
      <div v-if="logList.length === 0 && !loading" class="empty-state">
        <el-icon :size="60"><DocumentAdd /></el-icon>
        <p>还没有学习记录，点击上方按钮添加</p>
      </div>
    </div>
    
    <div class="pagination">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 添加记录对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑学习记录' : '添加学习记录'"
      width="600px"
    >
      <el-form :model="logForm" :rules="logRules" ref="logFormRef">
        <el-form-item label="记录标题" prop="title">
          <el-input v-model="logForm.title" placeholder="请输入记录标题" />
        </el-form-item>
        <el-form-item label="学习内容" prop="content">
          <el-input 
            v-model="logForm.content" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入学习内容和反馈"
          />
        </el-form-item>
        <el-form-item label="学习时长" prop="durationMinutes">
          <el-input-number 
            v-model="logForm.durationMinutes" 
            :min="0" 
            :step="5" 
            placeholder="学习时长（分钟）"
          />
        </el-form-item>
        <el-form-item label="自我评分" prop="feedbackScore">
          <el-rate v-model="logForm.feedbackScore" :max="5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveLog">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="学习记录详情"
      width="600px"
    >
      <div v-if="currentLog">
        <h3>{{ currentLog.title }}</h3>
        <div class="detail-meta">
          <span class="detail-time">{{ formatDate(currentLog.createTime) }}</span>
          <div class="detail-score">
            <el-rate v-model="currentLog.feedbackScore" disabled :max="5" />
            <span class="score-text">{{ currentLog.feedbackScore }}分</span>
          </div>
        </div>
        <div class="detail-content">
          <p>{{ currentLog.content }}</p>
        </div>
        <div class="detail-info">
          <span class="detail-duration">学习时长：{{ currentLog.durationMinutes }}分钟</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { Plus, DocumentAdd } from '@element-plus/icons-vue'
import { createLog, getLogList, getLogDetail, updateLog, deleteLog } from '@/api/studyLog'
import { ElMessage } from 'element-plus'

export default {
  name: 'StudyProcessLog',
  components: {
    Plus,
    DocumentAdd
  },
  data() {
    return {
      logList: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      loading: false,
      dialogVisible: false,
      detailDialogVisible: false,
      isEdit: false,
      filterForm: {
        materialId: ''
      },
      logForm: {
        id: null,
        title: '',
        content: '',
        durationMinutes: 0,
        feedbackScore: 3
      },
      currentLog: null,
      logRules: {
        title: [
          { required: true, message: '记录标题不能为空', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '学习内容不能为空', trigger: 'blur' }
        ],
        durationMinutes: [
          { required: true, message: '学习时长不能为空', trigger: 'blur' },
          { type: 'number', min: 0, message: '耗时不能为负数', trigger: 'blur' }
        ],
        feedbackScore: [
          { required: true, message: '请选择评分', trigger: 'change' },
          { type: 'number', min: 1, max: 5, message: '评分必须在1-5之间', trigger: 'change' }
        ]
      }
    }
  },
  mounted() {
    this.getLogList()
  },
  methods: {
    getLogList() {
      this.loading = true
      const materialId = this.filterForm.materialId ? Number(this.filterForm.materialId) : null
      getLogList(this.pageNum, this.pageSize, materialId).then(response => {
        if (response.code === 200) {
          this.logList = response.data.rows || []
          this.total = response.data.total || 0
        } else {
          ElMessage.error(response.msg || '获取学习记录列表失败')
        }
      }).catch(error => {
        console.error('获取学习记录列表失败:', error)
        ElMessage.error('获取学习记录列表失败')
      }).finally(() => {
        this.loading = false
      })
    },
    
    saveLog() {
      this.$refs.logFormRef.validate((valid) => {
        if (valid) {
          const requestData = { ...this.logForm }
          
          if (this.isEdit) {
            updateLog(requestData).then(response => {
              if (response.code === 200) {
                ElMessage.success('更新学习记录成功')
                this.dialogVisible = false
                this.getLogList()
              } else {
                ElMessage.error(response.msg || '更新学习记录失败')
              }
            }).catch(error => {
              console.error('更新学习记录失败:', error)
              ElMessage.error('更新学习记录失败')
            })
          } else {
            createLog(requestData).then(response => {
              if (response.code === 200) {
                ElMessage.success('添加学习记录成功')
                this.dialogVisible = false
                this.getLogList()
                this.resetForm()
              } else {
                ElMessage.error(response.msg || '添加学习记录失败')
              }
            }).catch(error => {
              console.error('添加学习记录失败:', error)
              ElMessage.error('添加学习记录失败')
            })
          }
        }
      })
    },
    
    openEditDialog(log) {
      this.isEdit = true
      this.logForm = {
        id: log.id,
        title: log.title,
        content: log.content,
        durationMinutes: log.durationMinutes,
        feedbackScore: log.feedbackScore
      }
      this.dialogVisible = true
    },
    
    openDetailDialog(log) {
      getLogDetail(log.id).then(response => {
        if (response.code === 200) {
          this.currentLog = response.data
          this.detailDialogVisible = true
        } else {
          ElMessage.error(response.msg || '获取学习记录详情失败')
        }
      }).catch(error => {
        console.error('获取学习记录详情失败:', error)
        ElMessage.error('获取学习记录详情失败')
      })
    },
    
    confirmDelete(log) {
      this.$confirm(`确定要删除记录 "${log.title}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteLog(log.id).then(response => {
          if (response.code === 200) {
            ElMessage.success('删除学习记录成功')
            this.getLogList()
          } else {
            ElMessage.error(response.msg || '删除学习记录失败')
          }
        }).catch(error => {
          console.error('删除学习记录失败:', error)
          ElMessage.error('删除学习记录失败')
        })
      }).catch(() => {})
    },
    
    resetForm() {
      this.logForm = {
        id: null,
        title: '',
        content: '',
        durationMinutes: 0,
        feedbackScore: 3
      }
      this.isEdit = false
    },
    
    resetFilters() {
      this.filterForm = {
        materialId: ''
      }
      this.getLogList()
    },
    
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    
    handleSizeChange(size) {
      this.pageSize = size
      this.getLogList()
    },
    
    handleCurrentChange(current) {
      this.pageNum = current
      this.getLogList()
    }
  }
}
</script>

<style scoped>
.study-log-container {
  padding: 20px;
}

.log-actions {
  margin-bottom: 24px;
  display: flex;
  justify-content: flex-start;
}

.log-filters {
  margin-bottom: 24px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.log-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(500px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.log-header {
  margin-bottom: 16px;
}

.log-header h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.log-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: #909399;
}

.log-score {
  display: flex;
  align-items: center;
  gap: 8px;
}

.log-content {
  margin-bottom: 16px;
  line-height: 1.6;
  color: #606266;
}

.log-info {
  margin-bottom: 16px;
  font-size: 14px;
  color: #909399;
}

.log-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
  margin-top: 16px;
}

.empty-state {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
  color: #909399;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.empty-state .el-icon {
  color: #409EFF;
  margin-bottom: 16px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.detail-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 16px 0;
  font-size: 14px;
  color: #909399;
}

.detail-content {
  margin: 20px 0;
  line-height: 1.8;
  color: #606266;
}

.detail-info {
  margin-top: 20px;
  font-size: 14px;
  color: #909399;
}

@media (max-width: 1100px) {
  .log-list {
    grid-template-columns: 1fr;
  }
}
</style>