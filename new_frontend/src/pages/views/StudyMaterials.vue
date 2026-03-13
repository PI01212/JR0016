<template>
  <div class="study-materials-container">
    <h1>学习资料</h1>
    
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
        </el-form-item>
      </el-form>
    </div>
    
    <div v-loading="loading" class="materials-grid">
      <el-card 
        v-for="item in materialsList" 
        :key="item.id" 
        class="material-card"
        @click="getMaterialDetail(item.id)"
        shadow="hover"
      >
        <div class="card-content">
          <div class="card-icon">
            <el-icon v-if="item.videoUrl" :size="40">
              <VideoPlay />
            </el-icon>
            <el-icon v-else :size="40">
              <Document />
            </el-icon>
          </div>
          <h3 class="card-title">{{ item.title }}</h3>
          <p class="card-desc">{{ item.content }}</p>
          <div class="card-meta">
            <span class="card-time">{{ formatDate(item.createTime) }}</span>
            <el-tag v-if="item.videoUrl" type="primary" size="small">视频</el-tag>
            <el-tag v-else type="success" size="small">文本</el-tag>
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
    
    <el-dialog
      v-model="dialogVisible"
      title="学习资料详情"
      width="70%"
    >
      <div v-if="currentMaterial">
        <h2>{{ currentMaterial.title }}</h2>
        <div class="content">{{ currentMaterial.content }}</div>
        <div v-if="currentMaterial.videoUrl" class="video-container">
          <video :src="cleanVideoUrl(currentMaterial.videoUrl)" controls width="100%" height="400"></video>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getMaterialList, getMaterialDetail, addCollect, removeCollect, checkCollectStatus } from '@/api/study'
import { ElMessage } from 'element-plus'
import { VideoPlay, Document, Star, StarFilled } from '@element-plus/icons-vue'

export default {
  name: 'StudyMaterials',
  components: {
    VideoPlay,
    Document,
    Star,
    StarFilled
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
      dialogVisible: false,
      currentMaterial: null,
      loading: false
    }
  },
  mounted() {
    this.getMaterialList()
  },
  methods: {
    getMaterialList() {
      this.loading = true
      getMaterialList(this.searchForm).then(response => {
        if (response.code === 200) {
          this.materialsList = response.data.rows || []
          this.total = response.data.total || 0
          this.checkAllCollectStatus()
        } else {
          ElMessage.error(response.msg || '获取学习资料列表失败')
        }
      }).catch(error => {
        console.error('获取学习资料列表失败:', error)
        ElMessage.error('获取学习资料列表失败')
        this.loadMockData()
      }).finally(() => {
        this.loading = false
      })
    },
    checkAllCollectStatus() {
      this.materialsList.forEach(item => {
        checkCollectStatus(item.id).then(response => {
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
      addCollect(item.id).then(response => {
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
      removeCollect(item.id).then(response => {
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
    getMaterialDetail(id) {
      getMaterialDetail(id).then(response => {
        if (response.code === 200) {
          this.currentMaterial = response.data
          this.dialogVisible = true
        } else {
          ElMessage.error(response.msg || '获取学习资料详情失败')
        }
      }).catch(error => {
        console.error('获取学习资料详情失败:', error)
        ElMessage.error('获取学习资料详情失败')
        const material = this.materialsList.find(item => item.id === id)
        if (material) {
          this.currentMaterial = material
          this.dialogVisible = true
        }
      })
    },
    loadMockData() {
      this.materialsList = [
        {
          id: 1,
          title: 'Java 基础入门教程',
          videoUrl: 'https://example.com/videos/java_basic.mp4',
          content: '本章介绍 Java 的历史、环境搭建及 Hello World。',
          createTime: '2026-03-13T03:33:13',
          isCollected: false
        },
        {
          id: 2,
          title: 'MySQL 高级查询技巧',
          videoUrl: 'https://example.com/videos/mysql_adv.mp4',
          content: '深入讲解 Join, Subquery, Index 优化等知识点。',
          createTime: '2026-03-13T03:33:13',
          isCollected: true
        },
        {
          id: 3,
          title: 'Spring Boot 实战项目',
          videoUrl: 'https://example.com/videos/spring_boot.mp4',
          content: '从零开始构建一个电商后台管理系统。',
          createTime: '2026-03-13T03:33:13',
          isCollected: false
        },
        {
          id: 4,
          title: '前端 Vue3 组件化开发',
          videoUrl: 'https://example.com/videos/vue3_comp.mp4',
          content: '学习 Composition API 及组件通信机制。',
          createTime: '2026-03-13T03:33:13',
          isCollected: false
        },
        {
          id: 5,
          title: '数据结构与算法精讲',
          videoUrl: null,
          content: '文本版教程：链表、栈、队列、排序算法详解。',
          createTime: '2026-03-13T03:33:13',
          isCollected: true
        }
      ]
      this.total = 5
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
      })
    },
    cleanVideoUrl(url) {
      if (!url) return ''
      return url.replace(/`/g, '').trim()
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
.study-materials-container {
  padding: 20px;
}

.search-filter {
  margin-bottom: 30px;
}

.materials-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.material-card {
  cursor: pointer;
  transition: transform 0.3s ease;
}

.material-card:hover {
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
  -webkit-line-clamp: 2;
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

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.content {
  margin: 20px 0;
  line-height: 1.8;
  color: #606266;
}

.video-container {
  margin-top: 20px;
}

@media (max-width: 1400px) {
  .materials-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 1100px) {
  .materials-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 850px) {
  .materials-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 550px) {
  .materials-grid {
    grid-template-columns: 1fr;
  }
}
</style>