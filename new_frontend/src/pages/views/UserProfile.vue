<template>
  <div class="user-profile-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">个人中心</span>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" class="profile-tabs">
        <el-tab-pane label="个人信息" name="info">
          <div class="info-section">
            <div class="avatar-section">
              <el-avatar :size="120" :src="userForm.avatar" class="user-avatar">
                <el-icon :size="60"><User /></el-icon>
              </el-avatar>
              <el-upload
                class="avatar-uploader"
                :show-file-list="false"
                :before-upload="beforeAvatarUpload"
                :http-request="handleAvatarUpload"
                :limit="1"
              >
                <el-button type="primary" size="small">
                  <el-icon><Upload /></el-icon>
                  更换头像
                </el-button>
              </el-upload>
            </div>
            <el-form :model="userForm" :rules="userRules" ref="userFormRef" label-width="100px">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="userForm.username" placeholder="请输入用户名" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="userForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item label="地址" prop="address">
                <el-input v-model="userForm.address" placeholder="请输入地址" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="updateUserInfo" :loading="infoLoading">
                  保存修改
                </el-button>
                <el-button @click="resetUserForm">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="修改密码" name="password">
          <div class="password-section">
            <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input 
                  v-model="passwordForm.oldPassword" 
                  type="password" 
                  placeholder="请输入原密码"
                  show-password
                />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input 
                  v-model="passwordForm.newPassword" 
                  type="password" 
                  placeholder="请输入新密码（5-16位）"
                  show-password
                />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input 
                  v-model="passwordForm.confirmPassword" 
                  type="password" 
                  placeholder="请再次输入新密码"
                  show-password
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="changePassword" :loading="pwdLoading">
                  确认修改
                </el-button>
                <el-button @click="resetPasswordForm">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { updateUserInfo, changePassword } from '@/api/user'
import { uploadFile } from '@/api/common'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/utils/auth'
import { User, Upload } from '@element-plus/icons-vue'

export default {
  name: 'UserProfile',
  components: {
    User,
    Upload
  },
  data() {
    return {
      activeTab: 'info',
      userForm: {
        id: null,
        username: '',
        email: '',
        address: '',
        avatar: ''
      },
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      infoLoading: false,
      pwdLoading: false,
      uploadLoading: false,
      userRules: {
        username: [
          { required: true, message: '用户名不能为空', trigger: 'blur' }
        ]
      },
      passwordRules: {
        oldPassword: [
          { required: true, message: '原密码不能为空', trigger: 'blur' },
          { min: 5, max: 16, message: '密码长度为5-16位', trigger: 'blur' }
        ],
        newPassword: [
          { required: true, message: '新密码不能为空', trigger: 'blur' },
          { min: 5, max: 16, message: '密码长度为5-16位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认新密码', trigger: 'blur' },
          {
            validator: (rule, value, callback) => {
              if (value !== this.passwordForm.newPassword) {
                callback(new Error('两次输入的密码不一致'))
              } else {
                callback()
              }
            },
            trigger: 'blur'
          }
        ]
      }
    }
  },
  mounted() {
    this.getUserInfo()
  },
  methods: {
    getUserInfo() {
      const authStore = useAuthStore()
      if (authStore.userInfo) {
        this.userForm = {
          id: authStore.userInfo.id,
          username: authStore.userInfo.username || '',
          email: authStore.userInfo.email || '',
          address: authStore.userInfo.address || '',
          avatar: authStore.userInfo.avatar || ''
        }
      }
    },
    
    beforeAvatarUpload(file) {
      const isJPG = file.type === 'image/jpeg' || file.type === 'image/jpg' || file.type === 'image/png' || file.type === 'image/gif'
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isJPG) {
        ElMessage.error('头像只能是 JPG/PNG/GIF 格式!')
        return false
      }
      if (!isLt2M) {
        ElMessage.error('头像大小不能超过 2MB!')
        return false
      }
      return true
    },
    
    handleAvatarUpload(params) {
      this.uploadLoading = true
      const file = params.file
      uploadFile(file).then(response => {
        if (response.code === 200) {
          this.userForm.avatar = response.data
          ElMessage.success('头像上传成功')
        } else {
          ElMessage.error(response.msg || '头像上传失败')
        }
      }).catch(error => {
        console.error('头像上传失败:', error)
        ElMessage.error('头像上传失败')
      }).finally(() => {
        this.uploadLoading = false
      })
    },
    
    updateUserInfo() {
      this.$refs.userFormRef.validate((valid) => {
        if (valid) {
          this.infoLoading = true
          updateUserInfo(this.userForm).then(response => {
            if (response.code === 200) {
              ElMessage.success('更新个人信息成功')
              const authStore = useAuthStore()
              authStore.updateUserInfo(this.userForm)
              this.getUserInfo()
            } else {
              ElMessage.error(response.msg || '更新个人信息失败')
            }
          }).catch(error => {
            console.error('更新个人信息失败:', error)
            ElMessage.error('更新个人信息失败')
          }).finally(() => {
            this.infoLoading = false
          })
        }
      })
    },
    
    changePassword() {
      this.$refs.passwordFormRef.validate((valid) => {
        if (valid) {
          this.pwdLoading = true
          const pwdData = {
            oldPassword: this.passwordForm.oldPassword,
            newPassword: this.passwordForm.newPassword
          }
          changePassword(pwdData).then(response => {
            if (response.code === 200) {
              ElMessage.success('修改密码成功')
              this.resetPasswordForm()
            } else {
              ElMessage.error(response.msg || '修改密码失败')
            }
          }).catch(error => {
            console.error('修改密码失败:', error)
            ElMessage.error('修改密码失败')
          }).finally(() => {
            this.pwdLoading = false
          })
        }
      })
    },
    
    resetUserForm() {
      this.getUserInfo()
    },
    
    resetPasswordForm() {
      this.$refs.passwordFormRef.resetFields()
    }
  }
}
</script>

<style scoped>
.user-profile-container {
  padding: 20px;
}

.profile-card {
  max-width: 800px;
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

.profile-tabs {
  margin-top: 20px;
}

.info-section,
.password-section {
  max-width: 500px;
  margin: 0 auto;
  padding: 20px 0;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.user-avatar {
  border: 4px solid white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.avatar-uploader {
  display: flex;
  justify-content: center;
}
</style>
