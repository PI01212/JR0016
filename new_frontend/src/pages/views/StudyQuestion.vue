<template>
  <div class="study-question-container">
    <h1>学习讨论</h1>
    
    <div class="question-actions">
      <el-button type="primary" @click="dialogVisible = true">
        <el-icon><Plus /></el-icon>
        发布问题
      </el-button>
    </div>
    
    <div class="search-filter">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="标题">
          <el-input v-model="searchForm.title" placeholder="输入标题关键词" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getQuestionList">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div v-loading="loading" class="questions-grid">
      <el-card 
        v-for="item in questionList" 
        :key="item.id" 
        class="question-card"
        @click="getQuestionDetail(item)"
        shadow="hover"
      >
        <div class="card-content">
          <div class="card-icon">
            <el-icon :size="40">
              <ChatDotRound />
            </el-icon>
          </div>
          <h3 class="card-title">{{ item.title }}</h3>
          <p class="card-desc">{{ item.content }}</p>
          <div class="card-meta">
            <span class="card-time">{{ formatDate(item.createTime) }}</span>
          </div>
          <div class="card-actions">
            <el-button 
              type="text" 
              :icon="item.isCollected ? StarFilled : Star"
              :class="{ 'collect-button': true, 'collected': item.isCollected }"
              @click.stop="toggleCollect(item)"
            >
              {{ item.isCollected ? '已收藏' : '收藏' }}
            </el-button>
          </div>
        </div>
      </el-card>
    </div>
    
    <div v-if="questionList.length === 0 && !loading" class="empty-state">
      <el-icon :size="60"><ChatDotRound /></el-icon>
      <p>还没有问题，点击上方按钮发布</p>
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
    
    <!-- 发布问题对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="发布问题"
      width="600px"
    >
      <el-form :model="questionForm" :rules="questionRules" ref="questionFormRef">
        <el-form-item label="问题标题" prop="title">
          <el-input v-model="questionForm.title" placeholder="请输入问题标题" />
        </el-form-item>
        <el-form-item label="问题内容" prop="content">
          <el-input 
            v-model="questionForm.content" 
            type="textarea" 
            :rows="6" 
            placeholder="请输入问题内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveQuestion">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="问题详情"
      width="70%"
    >
      <div v-if="currentQuestion">
        <h2>{{ currentQuestion.title }}</h2>
        <div class="detail-meta">
          <span class="detail-time">{{ formatDate(currentQuestion.createTime) }}</span>
        </div>
        <div class="detail-content">
          <p>{{ currentQuestion.content }}</p>
        </div>
        
        <div class="comment-section">
          <h3>评论区</h3>
          
          <el-form :model="commentForm" :rules="commentRules" ref="commentFormRef" class="add-comment-form">
            <el-form-item prop="comment">
              <el-input 
                v-model="commentForm.comment" 
                type="textarea" 
                :rows="3" 
                placeholder="发表你的评论..."
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitComment" :loading="commentLoading">发布评论</el-button>
            </el-form-item>
          </el-form>
          
          <div class="comment-list" v-loading="commentLoading">
            <div v-for="comment in commentList" :key="comment.id" class="comment-item">
              <div class="comment-header">
                <span class="comment-user">{{ comment.userName || '匿名用户' }}</span>
                <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
                <el-button 
                  type="text" 
                  size="small" 
                  :icon="Delete"
                  @click="confirmDeleteComment(comment)"
                  class="delete-btn"
                >
                  删除
                </el-button>
              </div>
              <div class="comment-content">{{ comment.comment }}</div>
            </div>
            
            <div v-if="commentList.length === 0 && !commentLoading" class="empty-comment">
              暂无评论，快来发表第一条评论吧！
            </div>
          </div>
          
          <div v-if="commentTotal > commentPageSize" class="comment-pagination">
            <el-pagination
              v-model:current-page="commentPageNum"
              v-model:page-size="commentPageSize"
              layout="prev, pager, next"
              :total="commentTotal"
              @current-change="getCommentList"
            />
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getPublishedList, addQuestion, addQuestionCollect, removeQuestionCollect, checkQuestionCollect, getCommentList as fetchCommentList, addComment, deleteComment } from '@/api/question'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ChatDotRound, Star, StarFilled, Delete } from '@element-plus/icons-vue'

export default {
  name: 'StudyQuestion',
  components: {
    Plus,
    ChatDotRound,
    Star,
    StarFilled,
    Delete
  },
  data() {
    return {
      searchForm: {
        pageNum: 1,
        pageSize: 10,
        title: ''
      },
      questionList: [],
      total: 0,
      dialogVisible: false,
      detailDialogVisible: false,
      questionForm: {
        title: '',
        content: ''
      },
      currentQuestion: null,
      loading: false,
      commentList: [],
      commentPageNum: 1,
      commentPageSize: 20,
      commentTotal: 0,
      commentForm: {
        studyQuestionId: null,
        comment: ''
      },
      commentLoading: false,
      questionRules: {
        title: [
          { required: true, message: '问题标题不能为空', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '问题内容不能为空', trigger: 'blur' }
        ]
      },
      commentRules: {
        comment: [
          { required: true, message: '评论内容不能为空', trigger: 'blur' }
        ]
      }
    }
  },
  mounted() {
    this.getQuestionList()
  },
  methods: {
    getQuestionList() {
      this.loading = true
      getPublishedList(this.searchForm.pageNum, this.searchForm.pageSize, this.searchForm.title).then(response => {
        if (response.code === 200) {
          this.questionList = response.data.rows || []
          this.total = response.data.total || 0
          this.checkAllCollectStatus()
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
    
    checkAllCollectStatus() {
      this.questionList.forEach(item => {
        checkQuestionCollect(item.id).then(response => {
          if (response.code === 200) {
            item.isCollected = response.data.isCollected
          }
        }).catch(error => {
          console.error('检查收藏状态失败:', error)
        })
      })
    },
    
    toggleCollect(item) {
      if (item.isCollected) {
        this.unCollectItem(item)
      } else {
        this.collectItem(item)
      }
    },
    
    collectItem(item) {
      addQuestionCollect(item.id).then(response => {
        if (response.code === 200) {
          item.isCollected = true
          ElMessage.success('收藏成功')
        } else {
          ElMessage.error(response.msg || '收藏失败')
        }
      }).catch(error => {
        console.error('收藏失败:', error)
        ElMessage.error('收藏失败')
      })
    },
    
    unCollectItem(item) {
      removeQuestionCollect(item.id).then(response => {
        if (response.code === 200) {
          item.isCollected = false
          ElMessage.success('取消收藏成功')
        } else {
          ElMessage.error(response.msg || '取消收藏失败')
        }
      }).catch(error => {
        console.error('取消收藏失败:', error)
        ElMessage.error('取消收藏失败')
      })
    },
    
    saveQuestion() {
      this.$refs.questionFormRef.validate((valid) => {
        if (valid) {
          const requestData = { ...this.questionForm }
          
          addQuestion(requestData).then(response => {
            if (response.code === 200) {
              ElMessage.success('发布问题成功')
              this.dialogVisible = false
              this.getQuestionList()
              this.resetForm()
            } else {
              ElMessage.error(response.msg || '发布问题失败')
            }
          }).catch(error => {
            console.error('发布问题失败:', error)
            ElMessage.error('发布问题失败')
          })
        }
      })
    },
    
    getQuestionDetail(item) {
      this.currentQuestion = item
      this.commentForm.studyQuestionId = item.id
      this.commentPageNum = 1
      this.getCommentList()
      this.detailDialogVisible = true
    },
    
    getCommentList() {
      if (!this.currentQuestion) return
      this.commentLoading = true
      fetchCommentList(this.currentQuestion.id, this.commentPageNum, this.commentPageSize).then(response => {
        if (response.code === 200) {
          this.commentList = response.data.rows || []
          this.commentTotal = response.data.total || 0
        } else {
          ElMessage.error(response.msg || '获取评论列表失败')
        }
      }).catch(error => {
        console.error('获取评论列表失败:', error)
        ElMessage.error('获取评论列表失败')
      }).finally(() => {
        this.commentLoading = false
      })
    },
    
    submitComment() {
      this.$refs.commentFormRef.validate((valid) => {
        if (valid) {
          this.commentLoading = true
          addComment(this.commentForm).then(response => {
            if (response.code === 200) {
              ElMessage.success('发布评论成功')
              this.commentForm.comment = ''
              this.commentPageNum = 1
              this.getCommentList()
            } else {
              ElMessage.error(response.msg || '发布评论失败')
            }
          }).catch(error => {
            console.error('发布评论失败:', error)
            ElMessage.error('发布评论失败')
          }).finally(() => {
            this.commentLoading = false
          })
        }
      })
    },
    
    confirmDeleteComment(comment) {
      ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteComment(comment.id).then(response => {
          if (response.code === 200) {
            ElMessage.success('删除评论成功')
            this.getCommentList()
          } else {
            ElMessage.error(response.msg || '删除评论失败')
          }
        }).catch(error => {
          console.error('删除评论失败:', error)
          ElMessage.error('删除评论失败')
        })
      }).catch(() => {})
    },
    
    resetForm() {
      this.questionForm = {
        title: '',
        content: ''
      }
    },
    
    resetFilters() {
      this.searchForm = {
        pageNum: 1,
        pageSize: 10,
        title: ''
      }
      this.getQuestionList()
    },
    
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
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
.study-question-container {
  padding: 20px;
}

.question-actions {
  margin-bottom: 24px;
  display: flex;
  justify-content: flex-start;
}

.search-filter {
  margin-bottom: 30px;
}

.questions-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.question-card {
  cursor: pointer;
  transition: transform 0.3s ease;
}

.question-card:hover {
  transform: translateY(-5px);
}

.card-content {
  text-align: center;
}

.card-icon {
  margin-bottom: 15px;
  color: #409EFF;
}

.card-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 10px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-desc {
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
  margin-bottom: 15px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
}

.card-time {
  color: #C0C4CC;
}

.card-actions {
  margin-top: 12px;
  display: flex;
  justify-content: center;
}

.collect-button {
  color: #909399;
  transition: color 0.3s;
}

.collect-button:hover {
  color: #F7BA2A;
}

.collect-button.collected {
  color: #F7BA2A;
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
  margin: 16px 0;
  font-size: 14px;
  color: #909399;
}

.detail-content {
  margin: 20px 0;
  line-height: 1.8;
  color: #606266;
}

.comment-section {
  margin-top: 40px;
  border-top: 1px solid #E4E7ED;
  padding-top: 30px;
}

.comment-section h3 {
  margin-bottom: 20px;
  color: #303133;
}

.add-comment-form {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #F5F7FA;
  border-radius: 8px;
}

.comment-list {
  margin-bottom: 20px;
}

.comment-item {
  padding: 20px;
  border-bottom: 1px solid #EBEEF5;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.comment-user {
  font-weight: bold;
  color: #303133;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.delete-btn {
  color: #F56C6C;
  padding: 0;
}

.comment-content {
  line-height: 1.6;
  color: #606266;
}

.empty-comment {
  text-align: center;
  color: #909399;
  padding: 40px 0;
}

.comment-pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

@media (max-width: 1400px) {
  .questions-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 1100px) {
  .questions-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 850px) {
  .questions-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 550px) {
  .questions-grid {
    grid-template-columns: 1fr;
  }
}
</style>
