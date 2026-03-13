<template>
  <div class="comment-manage-container">
    <h1>评论管理</h1>
    
    <div class="search-filter">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="问题ID">
          <el-input v-model="searchForm.studyQuestionId" placeholder="请输入问题ID" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="用户ID">
          <el-input v-model="searchForm.userId" placeholder="请输入用户ID" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getCommentList">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div v-loading="loading" class="comment-table">
      <el-table :data="commentList" border style="width: 100%">
        <el-table-column prop="id" label="评论ID" width="100" />
        <el-table-column prop="comment" label="评论内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="studyQuestionId" label="问题ID" width="100" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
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
  </div>
</template>

<script>
import { adminGetAllComments, adminDeleteComment } from '@/api/question'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'CommentManage',
  data() {
    return {
      searchForm: {
        pageNum: 1,
        pageSize: 20,
        studyQuestionId: null,
        userId: null
      },
      commentList: [],
      total: 0,
      loading: false
    }
  },
  mounted() {
    this.getCommentList()
  },
  methods: {
    getCommentList() {
      this.loading = true
      const dto = {
        pageNum: this.searchForm.pageNum,
        pageSize: this.searchForm.pageSize
      }
      if (this.searchForm.studyQuestionId) {
        dto.studyQuestionId = this.searchForm.studyQuestionId
      }
      if (this.searchForm.userId) {
        dto.userId = this.searchForm.userId
      }
      
      adminGetAllComments(dto).then(response => {
        if (response.code === 200) {
          this.commentList = response.data.rows || []
          this.total = response.data.total || 0
        } else {
          ElMessage.error(response.msg || '获取评论列表失败')
        }
      }).catch(error => {
        console.error('获取评论列表失败:', error)
        ElMessage.error('获取评论列表失败')
      }).finally(() => {
        this.loading = false
      })
    },
    confirmDelete(row) {
      ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        adminDeleteComment(row.id).then(response => {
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
    resetSearch() {
      this.searchForm = {
        pageNum: 1,
        pageSize: 20,
        studyQuestionId: null,
        userId: null
      }
      this.getCommentList()
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    handleSizeChange(size) {
      this.searchForm.pageSize = size
      this.getCommentList()
    },
    handleCurrentChange(current) {
      this.searchForm.pageNum = current
      this.getCommentList()
    }
  }
}
</script>

<style scoped>
.comment-manage-container {
  padding: 20px;
}

.search-filter {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.comment-table {
  margin-bottom: 30px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
