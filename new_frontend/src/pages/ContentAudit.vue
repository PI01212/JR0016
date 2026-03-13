<template>
  <div class="content-audit-container">
    <h1>内容审核管理</h1>
    
    <div class="search-filter">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="标题">
          <el-input v-model="searchForm.title" placeholder="输入标题关键词" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getQuestionList">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div v-loading="loading" class="question-table">
      <el-table :data="questionList" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" size="small" @click="handleAudit(row, 1)">
                通过
              </el-button>
              <el-button type="warning" size="small" @click="handleAudit(row, 2)">
                拒绝
              </el-button>
            </template>
            <template v-else>
              <span style="color: #909399;">已处理</span>
            </template>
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
    
    <!-- 审核确认对话框 -->
    <el-dialog
      v-model="auditDialogVisible"
      :title="auditStatus === 1 ? '审核通过' : '审核拒绝'"
      width="400px"
    >
      <p>确定要{{ auditStatus === 1 ? '通过' : '拒绝' }}该问题的审核吗？</p>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="auditDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAudit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { getAllQuestionList, auditQuestion, deleteQuestion } from '@/api/question'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'ContentAudit',
  data() {
    return {
      searchForm: {
        pageNum: 1,
        pageSize: 10,
        title: '',
        status: null
      },
      questionList: [],
      total: 0,
      loading: false,
      auditDialogVisible: false,
      currentAuditQuestion: null,
      auditStatus: null
    }
  },
  mounted() {
    this.getQuestionList()
  },
  methods: {
    getQuestionList() {
      this.loading = true
      getAllQuestionList(this.searchForm.pageNum, this.searchForm.pageSize, this.searchForm.title).then(response => {
        if (response.code === 200) {
          this.questionList = response.data.rows || []
          if (this.searchForm.status !== null) {
            this.questionList = this.questionList.filter(item => item.status === this.searchForm.status)
          }
          this.total = response.data.total || 0
        } else {
          ElMessage.error(response.msg || '获取问题列表失败')
        }
      }).catch(error => {
        console.error('获取问题列表失败:', error)
        ElMessage.error('获取问题列表失败')
      }).finally(() => {
        this.loading = false
      })
    },
    handleAudit(row, status) {
      this.currentAuditQuestion = row
      this.auditStatus = status
      this.auditDialogVisible = true
    },
    submitAudit() {
      auditQuestion(this.currentAuditQuestion.id, this.auditStatus).then(response => {
        if (response.code === 200) {
          ElMessage.success(this.auditStatus === 1 ? '审核通过成功' : '审核拒绝成功')
          this.auditDialogVisible = false
          this.getQuestionList()
        } else {
          ElMessage.error(response.msg || '审核失败')
        }
      }).catch(error => {
        console.error('审核失败:', error)
        ElMessage.error('审核失败')
      })
    },
    confirmDelete(row) {
      ElMessageBox.confirm(`确定要删除问题 "${row.title}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteQuestion(row.id).then(response => {
          if (response.code === 200) {
            ElMessage.success('删除问题成功')
            this.getQuestionList()
          } else {
            ElMessage.error(response.msg || '删除问题失败')
          }
        }).catch(error => {
          console.error('删除问题失败:', error)
          ElMessage.error('删除问题失败')
        })
      }).catch(() => {})
    },
    resetSearch() {
      this.searchForm = {
        pageNum: 1,
        pageSize: 10,
        title: '',
        status: null
      }
      this.getQuestionList()
    },
    getStatusType(status) {
      switch (status) {
        case 0: return 'warning'
        case 1: return 'success'
        case 2: return 'danger'
        default: return 'info'
      }
    },
    getStatusText(status) {
      switch (status) {
        case 0: return '待审核'
        case 1: return '已通过'
        case 2: return '已拒绝'
        default: return '未知'
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    handleSizeChange(size) {
      this.searchForm.pageSize = size
      this.getQuestionList()
    },
    handleCurrentChange(current) {
      this.searchForm.pageNum = current
      this.getQuestionList()
    }
  }
}
</script>

<style scoped>
.content-audit-container {
  padding: 20px;
}

.search-filter {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.question-table {
  margin-bottom: 30px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
