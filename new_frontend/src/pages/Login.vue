<script setup>
import { ref, reactive } from 'vue'
import { User, Lock, Message, Reading, School, Notebook, Medal, Trophy } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { userLogin, userRegister } from '@/api/user'
import { useAuthStore } from '@/utils/auth'

// 是否处于注册模式
const isRegister = ref(false)
const router = useRouter()
const authStore = useAuthStore()

// 统一表单
const form = reactive({
  id: '',
  username: '',
  account: 'huoshan',
  password: '123456',
  confirmPassword: ''
})

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^\S{2,16}$/, message: '用户名长度为2-16位，不能包含空格', trigger: 'blur' }
  ],
  account: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { pattern: /^[\u4e00-\u9fa5a-zA-Z0-9]{2,10}$/, message: '账号长度为2-10位，可包含中文、字母、数字', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { pattern: /^\S{5,16}$/, message: '密码长度为5-16位，不能包含空格', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const loginFormRef = ref(null)

// 处理注册
const handleRegister = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      const res = await userRegister(form.username, form.account, form.password)
      if (res.code === 200) {
        ElMessage.success('注册成功')
        isRegister.value = false
      }
    }
  })
}

// 处理登录
const handleLogin = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      const res = await userLogin(form.account, form.password)
      if (res.code === 200) {
        ElMessage.success('登录成功')
        console.log(res.data.token)
        console.log('用户信息:', res.data.userInfo)
        authStore.login(res.data.token, res.data.userInfo)
        const userRole = res.data.userInfo.role
        if (userRole === 'admin') {
          await router.push('/homepage/default')
        } else if (userRole === 'user') {
          await router.push('/main')
        } else {
          await router.push('/homepage/default')
        }
      }
    }
  })
}

// 处理找回密码
const handleForgotPassword = () => {
  ElMessage.info('请联系管理员或通过邮箱找回密码')
}

// 处理第三方登录
const handleThirdPartyLogin = (type) => {
  ElMessage.info(`使用 ${type.toUpperCase()} 登录`)
}

function getIconStyle(index) {
  const icons = [
    { top: '10%', left: '10%', animationDelay: '0s', fontSize: '36px' },
    { top: '15%', left: '85%', animationDelay: '2s', fontSize: '48px' },
    { top: '30%', left: '5%', animationDelay: '4s', fontSize: '32px' },
    { top: '40%', left: '90%', animationDelay: '1s', fontSize: '40px' },
    { top: '60%', left: '8%', animationDelay: '3s', fontSize: '44px' },
    { top: '70%', left: '88%', animationDelay: '5s', fontSize: '36px' },
    { top: '85%', left: '15%', animationDelay: '2.5s', fontSize: '42px' },
    { top: '20%', left: '45%', animationDelay: '4.5s', fontSize: '38px' },
    { top: '50%', left: '50%', animationDelay: '0.5s', fontSize: '50px' },
    { top: '75%', left: '40%', animationDelay: '3.5s', fontSize: '46px' },
    { top: '25%', left: '70%', animationDelay: '1.5s', fontSize: '34px' },
    { top: '80%', left: '60%', animationDelay: '5.5s', fontSize: '38px' }
  ]
  return icons[index - 1]
}

function getIconType(index) {
  const icons = [Reading, School, Notebook, Medal, Trophy, Reading, School, Notebook, Medal, Trophy, Reading, Notebook]
  return icons[index - 1]
}
</script>

<template>
  <div class="login-container">
    <div class="animated-bg">
      <div class="floating-icon" v-for="i in 12" :key="i" :style="getIconStyle(i)">
        <el-icon>
          <component :is="getIconType(i)" />
        </el-icon>
      </div>
      <div class="gradient-overlay"></div>
    </div>
    
    <el-card class="login-card" shadow="hover">
      <div class="header-section">
        <div class="logo-section">
          <el-icon :size="60" color="#4CAF50">
            <School />
          </el-icon>
        </div>
        <h1 class="system-title">沉浸式学习系统</h1>
        <h2 class="login-title">{{ isRegister ? '用户注册' : '欢迎登录' }}</h2>
      </div>

      <el-form ref="loginFormRef" :model="form" :rules="rules" class="login-form" label-width="0">
        <el-form-item prop="account">
          <el-input 
            v-model="form.account" 
            placeholder="账号" 
            :prefix-icon="User" 
            clearable 
            class="custom-input"
          />
        </el-form-item>
        <el-form-item prop="username" v-if="isRegister">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="User"
            clearable
            class="custom-input"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
            clearable
            class="custom-input"
          />
        </el-form-item>

        <el-form-item v-if="isRegister" prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password" 
            placeholder="确认密码" 
            :prefix-icon="Lock"
            show-password 
            clearable 
            class="custom-input"
          />
        </el-form-item>

        <el-form-item class="button-container">
          <el-button 
            type="primary" 
            @click="isRegister ? handleRegister() : handleLogin()" 
            class="submit-button"
          >
            {{ isRegister ? '注册' : '登录' }}
          </el-button>
        </el-form-item>

        <div class="operation-links">
          <el-link type="primary" @click="isRegister = !isRegister">
            {{ isRegister ? '已有账号？去登录' : '没有账号？去注册' }}
          </el-link>
          <el-link v-if="!isRegister" type="primary" @click="handleForgotPassword">
            忘记密码？
          </el-link>
        </div>

        <template v-if="!isRegister">
          <div class="divider">
            <span class="divider-text">其他登录方式</span>
          </div>

          <div class="third-party-login">
            <el-button @click="handleThirdPartyLogin('email')" class="third-party-button">
              <el-icon><Message /></el-icon>
            </el-button>
            <el-button @click="handleThirdPartyLogin('qq')" class="third-party-button">
              <el-icon><Reading /></el-icon>
            </el-button>
            <el-button @click="handleThirdPartyLogin('wechat')" class="third-party-button">
              <el-icon><Notebook /></el-icon>
            </el-button>
          </div>
        </template>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

.animated-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 50%, #a5d6a7 100%);
  overflow: hidden;
}

.gradient-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(ellipse at center, transparent 0%, rgba(76, 175, 80, 0.1) 100%);
}

.floating-icon {
  position: absolute;
  color: rgba(76, 175, 80, 0.3);
  animation: float 15s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
    opacity: 0.3;
  }
  25% {
    transform: translateY(-30px) rotate(90deg);
    opacity: 0.6;
  }
  50% {
    transform: translateY(0) rotate(180deg);
    opacity: 0.3;
  }
  75% {
    transform: translateY(30px) rotate(270deg);
    opacity: 0.6;
  }
}

.login-card {
  width: 420px;
  padding: 40px;
  border-radius: 20px;
  backdrop-filter: blur(20px);
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 8px 32px rgba(76, 175, 80, 0.15);
  transition: all 0.3s ease;
  animation: cardFloat 6s ease-in-out infinite;
  position: relative;
  z-index: 10;
}

@keyframes cardFloat {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-15px);
  }
}

.login-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 40px rgba(76, 175, 80, 0.2);
}

.header-section {
  text-align: center;
  margin-bottom: 40px;
}

.logo-section {
  margin-bottom: 20px;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

.system-title {
  font-size: 32px;
  font-weight: bold;
  background: linear-gradient(120deg, #4CAF50, #81C784);
  -webkit-background-clip: text;
  color: transparent;
  margin-bottom: 12px;
  letter-spacing: 2px;
}

.login-title {
  font-size: 24px;
  color: #2c3e50;
  font-weight: 500;
  margin: 0;
}

.login-form {
  margin-top: 20px;
}

.custom-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  height: 50px;
  box-shadow: 0 2px 8px rgba(76, 175, 80, 0.1);
  transition: all 0.3s ease;
}

.custom-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.2);
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 4px 16px rgba(76, 175, 80, 0.3);
}

.button-container {
  margin-top: 30px;
}

.submit-button {
  width: 100%;
  height: 50px;
  font-size: 18px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(120deg, #4CAF50, #81C784);
  border: none;
  transition: all 0.3s ease;
  letter-spacing: 2px;
}

.submit-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(76, 175, 80, 0.4);
}

.operation-links {
  display: flex;
  justify-content: space-between;
  margin: 20px 0;
  padding: 0 10px;
}

.divider {
  position: relative;
  text-align: center;
  margin: 30px 0;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 35%;
  height: 2px;
  background: linear-gradient(90deg, transparent, #e8f5e9, transparent);
}

.divider::before {
  left: 0;
}

.divider::after {
  right: 0;
}

.divider-text {
  background-color: #fff;
  padding: 0 15px;
  color: #81C784;
  font-size: 14px;
  font-weight: 500;
}

.third-party-login {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-top: 20px;
}

.third-party-button {
  width: 50px;
  height: 50px;
  padding: 0;
  border-radius: 50%;
  transition: all 0.3s ease;
  background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
  border: none;
}

.third-party-button:hover {
  transform: translateY(-4px) scale(1.1);
  box-shadow: 0 6px 16px rgba(76, 175, 80, 0.3);
}

.third-party-button i {
  font-size: 24px;
  color: #4CAF50;
}
</style>
