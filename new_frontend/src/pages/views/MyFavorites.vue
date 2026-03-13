<template>
  <div class="my-favorites-container">
    <el-card class="favorites-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">我的收藏</span>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" class="favorites-tabs">
        <el-tab-pane label="学习资料" name="material">
          <div v-loading="materialLoading" class="material-list">
            <el-card 
              v-for="item in materialList" 
              :key="item.id" 
              class="favorite-item"
              @click="goToMaterialDetail(item)"
              shadow="hover"
            >
              <div class="item-content">
                <div class="item-icon">
                  <el-icon v-if="item.videoUrl" :size="32">
                    <VideoPlay />
                  </el-icon>
                  <el-icon v-else :size="32">
                    <Document />
                  </el-icon>
                </div>
                <div class="item-info">
                  <h3 class="item-title">{{ item.title }}</h3>
                  <p class="item-desc">{{ item.content }}</p>
                  <span class="item-time">{{ formatDate(item.createTime) }}</span>
                </div>
              </div>
            </el-card>
            
            <div v-if="materialList.length === 0 && !materialLoading" class="empty-state">
              <el-icon :size="60"><Document /></el-icon>
              <p>还没有收藏的学习资料</p>
            </div>
          </div>
          
          <div v-if="materialTotal > 10" class="pagination">
            <el-pagination
              v-model:current-page="materialPageNum"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50]"
              layout="total, prev, pager, next"
              :total="materialTotal"
              @current-change="getMaterialList"
              @size-change="handleMaterialSizeChange"
            />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="学习问题" name="question">
          <div v-loading="questionLoading" class="question-list">
            <el-card 
              v-for="item in questionList" 
              :key="item.id" 
              class="favorite-item"
              @click="goToQuestionDetail(item)"
              shadow="hover"
            >
              <div class="item-content">
                <div class="item-icon">
                  <el-icon :size="32">
                    <ChatDotRound />
                  </el-icon>
                </div>
                <div class="item-info">
                  <h3 class="item-title">{{ item.title }}</h3>
                  <p class="item-desc">{{ item.content }}</p>
                  <span class="item-time">{{ formatDate(item.createTime) }}</span>
                </div>
              </div>
            </el-card>
            
            <div v-if="questionList.length === 0 && !questionLoading" class="empty-state">
              <el-icon :size="60"><ChatDotRound /></el-icon>
              <p>还没有收藏的学习问题</p>
            </div>
          </div>
          
          <div v-if="questionTotal > 10" class="pagination">
            <el-pagination
              v-model:current-page="questionPageNum"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50]"
              layout="total, prev, pager, next"
              :total="questionTotal"
              @current-change="getQuestionList"
              @size-change="handleQuestionSizeChange"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { getMaterialCollectList, getMaterialDetail } from '@/api/study'
import { getQuestionCollectList } from '@/api/question'
import { ElMessage } from 'element-plus'
import { VideoPlay, Document, ChatDotRound } from '@element-plus/icons-vue'
import router from '@/router'

export default {
  name: 'MyFavorites',
  components: {
    VideoPlay,
    Document,
    ChatDotRound
  },
  data() {
    return {
      activeTab: 'material',
      pageSize: 10,
      
      materialList: [],
      materialTotal: 0,
      materialPageNum: 1,
      materialLoading: false,
      
      questionList: [],
      questionTotal: 0,
      questionPageNum: 1,
      questionLoading: false
    }
  },
  mounted() {
    this.getMaterialList()
  },
  methods: {
    getMaterialList() {
      this.materialLoading = true
      getMaterialCollectList(this.materialPageNum, this.pageSize).then(response => {
        if (response.code === 200) {
          this.materialList = response.data.rows || []
          this.materialTotal = response.data.total || 0
        } else {
          ElMessage.error(response.msg || '获取学习资料收藏列表失败')
        }
      }).catch(error => {
        console.error('获取学习资料收藏列表失败:', error)
        ElMessage.error('获取学习资料收藏列表失败')
      }).finally(() => {
        this.materialLoading = false
      })
    },
    
    getQuestionList() {
      this.questionLoading = true
      getQuestionCollectList(this.questionPageNum, this.pageSize).then(response => {
        if (response.code === 200) {
          this.questionList = response.data.rows || []
          this.questionTotal = response.data.total || 0
        } else {
          ElMessage.error(response.msg || '获取学习问题收藏列表失败')
        }
      }).catch(error => {
        console.error('获取学习问题收藏列表失败:', error)
        ElMessage.error('获取学习问题收藏列表失败')
      }).finally(() => {
        this.questionLoading = false
      })
    },
    
    goToMaterialDetail(item) {
      this.$emit('open-material-detail', item)
      router.push('/study/materials')
    },
    
    goToQuestionDetail(item) {
      this.$emit('open-question-detail', item)
      router.push('/study/question')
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
    
    handleMaterialSizeChange(size) {
      this.pageSize = size
      this.materialPageNum = 1
      this.getMaterialList()
    },
    
    handleQuestionSizeChange(size) {
      this.pageSize = size
      this.questionPageNum = 1
      this.getQuestionList()
    }
  },
  watch: {
    activeTab(newTab) {
      if (newTab === 'material' && this.materialList.length === 0) {
        this.getMaterialList()
      } else if (newTab === 'question' && this.questionList.length === 0) {
        this.getQuestionList()
      }
    }
  }
}
</script>

<style scoped>
.my-favorites-container {
  padding: 20px;
}

.favorites-card {
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
}

.favorites-tabs {
  margin-top: 20px;
}

.material-list,
.question-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.favorite-item {
  cursor: pointer;
  transition: transform 0.3s ease;
}

.favorite-item:hover {
  transform: translateY(-5px);
}

.item-content {
  display: flex;
  gap: 16px;
}

.item-icon {
  flex-shrink: 0;
  color: #409EFF;
  padding: 8px;
  background-color: #ECF5FF;
  border-radius: 8px;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-title {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-desc {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-time {
  font-size: 12px;
  color: #909399;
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
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

@media (max-width: 900px) {
  .material-list,
  .question-list {
    grid-template-columns: 1fr;
  }
}
</style>
