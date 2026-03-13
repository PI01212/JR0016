<template>
  <div class="default-container">
    <div class="welcome-section">
      <div class="welcome-icon">
        <el-icon :size="80" color="#4CAF50">
          <School />
        </el-icon>
      </div>
      <h1 class="welcome-title">欢迎使用沉浸式学习系统</h1>
      <p class="welcome-subtitle">开启您的学习之旅，探索知识的海洋</p>
    </div>
    
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <el-icon class="stat-icon" color="#4CAF50">
                <Document />
              </el-icon>
              <div class="stat-info">
                <div class="stat-number">128</div>
                <div class="stat-label">学习资料</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <el-icon class="stat-icon" color="#2196F3">
                <ChatDotRound />
              </el-icon>
              <div class="stat-info">
                <div class="stat-number">256</div>
                <div class="stat-label">问题讨论</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <el-icon class="stat-icon" color="#FF9800">
                <User />
              </el-icon>
              <div class="stat-info">
                <div class="stat-number">64</div>
                <div class="stat-label">注册用户</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <el-icon class="stat-icon" color="#9C27B0">
                <TrendCharts />
              </el-icon>
              <div class="stat-info">
                <div class="stat-number">1024</div>
                <div class="stat-label">学习时长</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { School, Document, ChatDotRound, User, TrendCharts } from '@element-plus/icons-vue'
</script>

<style scoped>
.default-container {
  padding: 40px;
  min-height: calc(100vh - 120px);
  background: linear-gradient(135deg, #f5f7fa 0%, #e8f5e9 100%);
}

.welcome-section {
  text-align: center;
  margin-bottom: 60px;
  padding: 40px;
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.1);
}

.welcome-icon {
  margin-bottom: 24px;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.welcome-title {
  font-size: 36px;
  font-weight: bold;
  background: linear-gradient(120deg, #4CAF50, #81C784);
  -webkit-background-clip: text;
  color: transparent;
  margin-bottom: 12px;
}

.welcome-subtitle {
  font-size: 18px;
  color: #666;
}

.stats-section {
  margin-top: 40px;
}

.stat-card {
  border-radius: 12px;
  border: none;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  font-size: 48px;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #999;
}
</style>
