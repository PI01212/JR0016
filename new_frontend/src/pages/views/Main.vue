<template>
  <div class="main-container">
    <div class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">沉浸式学习系统</h1>
        <p class="hero-subtitle">融合AI多模态技术，开启智慧学习新纪元</p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="goToMaterials">
            <el-icon><Reading /></el-icon>
            开始学习
          </el-button>
          <el-button size="large" @click="goToAiChat">
            <el-icon><ChatDotRound /></el-icon>
            AI咨询
          </el-button>
        </div>
      </div>
      <div class="hero-image">
        <el-icon :size="120" class="hero-icon">
          <School />
        </el-icon>
      </div>
    </div>

    <div class="features-section">
      <h2 class="section-title">核心功能</h2>
      <div class="features-grid">
        <el-card class="feature-card" shadow="hover">
          <div class="feature-icon">
            <el-icon :size="48"><Reading /></el-icon>
          </div>
          <h3 class="feature-title">丰富的学习资料</h3>
          <p class="feature-desc">视频、文本、文档等多种格式，满足多样化学习需求</p>
        </el-card>

        <el-card class="feature-card" shadow="hover">
          <div class="feature-icon">
            <el-icon :size="48"><Timer /></el-icon>
          </div>
          <h3 class="feature-title">个性化学习计划</h3>
          <p class="feature-desc">智能规划学习路径，高效管理学习进度</p>
        </el-card>

        <el-card class="feature-card" shadow="hover">
          <div class="feature-icon">
            <el-icon :size="48"><ChatDotRound /></el-icon>
          </div>
          <h3 class="feature-title">AI智能咨询</h3>
          <p class="feature-desc">随时解答疑问，提供个性化学习指导</p>
        </el-card>

        <el-card class="feature-card" shadow="hover">
          <div class="feature-icon">
            <el-icon :size="48"><Document /></el-icon>
          </div>
          <h3 class="feature-title">学习记录追踪</h3>
          <p class="feature-desc">完整记录学习过程，助力持续成长</p>
        </el-card>
      </div>
    </div>

    <div class="quick-access-section">
      <h2 class="section-title">快速入口</h2>
      <div class="quick-access-grid">
        <el-button class="quick-btn" type="primary" @click="goToMaterials">
          <el-icon><Reading /></el-icon>
          学习资料
        </el-button>
        <el-button class="quick-btn" type="success" @click="goToPlan">
          <el-icon><Timer /></el-icon>
          学习计划
        </el-button>
        <el-button class="quick-btn" type="warning" @click="goToAiChat">
          <el-icon><ChatDotRound /></el-icon>
          AI咨询
        </el-button>
        <el-button class="quick-btn" type="info" @click="goToLog">
          <el-icon><Document /></el-icon>
          学习记录
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { School, Reading, Timer, ChatDotRound, Document } from '@element-plus/icons-vue'

const router = useRouter()

const goToMaterials = () => {
  router.push('/study/materials')
}

const goToPlan = () => {
  router.push('/study/plan')
}

const goToAiChat = () => {
  router.push('/ai/chat')
}

const goToLog = () => {
  router.push('/study/log')
}
</script>

<style scoped>
.main-container {
  padding: 0;
}

.hero-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 60px 40px;
  background: linear-gradient(135deg, #4CAF50 0%, #2E7D32 100%);
  border-radius: 12px;
  margin-bottom: 40px;
}

.hero-content {
  flex: 1;
  color: white;
}

.hero-title {
  font-size: 42px;
  font-weight: bold;
  margin-bottom: 16px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.hero-subtitle {
  font-size: 18px;
  margin-bottom: 32px;
  opacity: 0.95;
}

.hero-actions {
  display: flex;
  gap: 16px;
}

.hero-actions .el-button {
  border-radius: 8px;
  padding: 12px 32px;
}

.hero-image {
  flex: 0 0 auto;
  padding: 40px;
  opacity: 0.9;
}

.hero-icon {
  color: white;
}

.features-section,
.quick-access-section {
  margin-bottom: 40px;
}

.section-title {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 24px;
  text-align: center;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.feature-card {
  text-align: center;
  padding: 32px 20px;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-8px);
}

.feature-icon {
  color: #4CAF50;
  margin-bottom: 16px;
}

.feature-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 12px;
}

.feature-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.quick-access-grid {
  display: flex;
  justify-content: center;
  gap: 20px;
  flex-wrap: wrap;
}

.quick-btn {
  padding: 20px 40px;
  border-radius: 12px;
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s ease;
}

.quick-btn:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

@media (max-width: 1200px) {
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .hero-section {
    flex-direction: column;
    text-align: center;
    padding: 40px 20px;
  }

  .hero-title {
    font-size: 32px;
  }

  .hero-subtitle {
    font-size: 16px;
  }

  .hero-actions {
    justify-content: center;
  }

  .features-grid {
    grid-template-columns: 1fr;
  }

  .quick-access-grid {
    flex-direction: column;
    align-items: center;
  }

  .quick-btn {
    width: 100%;
    max-width: 300px;
    justify-content: center;
  }
}
</style>
