<template>
  <div class="study-plan-container">
    <h1>我的学习计划</h1>
    
    <div class="plan-actions">
      <el-button type="primary" @click="dialogVisible = true">
        <el-icon><Plus /></el-icon>
        添加学习计划
      </el-button>
    </div>
    
    <div class="plan-list" v-loading="loading">
      <el-card v-for="plan in planList" :key="plan.id" shadow="hover">
        <div class="plan-header">
          <h3>{{ plan.planName }}</h3>
          <div class="plan-status">
            <el-tag :type="getStatusType(plan.status)">
              {{ getStatusText(plan.status) }}
            </el-tag>
          </div>
        </div>
        
        <div class="plan-progress">
          <el-progress 
            :percentage="plan.progress" 
            :status="plan.progress === 100 ? 'success' : ''" 
            :color="getProgressColor(plan.progress)"
          />
          <!-- <span class="progress-text">{{ plan.progress }}%</span> -->
        </div>
        
        <div class="plan-meta">
          <span class="create-time">创建时间：{{ formatDate(plan.createTime) }}</span>
        </div>
        
        <div class="plan-actions">
          <el-button 
            type="primary" 
            size="small" 
            @click="openProgressDialog(plan)"
            :disabled="plan.status === 1"
          >
            更新进度
          </el-button>
          <el-button 
            type="danger" 
            size="small" 
            @click="confirmRemove(plan)"
          >
            移除计划
          </el-button>
        </div>
      </el-card>
      
      <div v-if="planList.length === 0 && !loading" class="empty-state">
        <el-icon :size="60"><DocumentAdd /></el-icon>
        <p>还没有学习计划，点击上方按钮添加</p>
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
    
    <!-- 添加计划对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="添加学习计划"
      width="500px"
    >
      <el-form :model="addForm" :rules="addRules" ref="addFormRef">
        <el-form-item label="学习资料" prop="studyMaterialsId">
          <el-select v-model="addForm.studyMaterialsId" placeholder="请选择学习资料" style="width: 100%">
            <el-option 
              v-for="material in materials" 
              :key="material.id" 
              :label="material.title" 
              :value="material.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="计划名称" prop="planName">
          <el-input v-model="addForm.planName" placeholder="请输入计划名称（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="addPlan">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 更新进度对话框 -->
    <el-dialog
      v-model="progressDialogVisible"
      title="更新学习进度"
      width="400px"
    >
      <el-form :model="progressForm" :rules="progressRules" ref="progressFormRef">
        <el-form-item label="当前进度" prop="progress">
          <el-slider 
            v-model="progressForm.progress" 
            :min="0" 
            :max="100" 
            :step="5"
          />
        </el-form-item>
        <el-form-item label="学习状态" prop="status">
          <el-select v-model="progressForm.status" placeholder="请选择状态">
            <el-option label="学习中" :value="0" />
            <el-option label="已完成" :value="1" />
            <el-option label="已放弃" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="progressDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="updatePlanProgress">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { Plus, DocumentAdd } from '@element-plus/icons-vue'
import { addToPlan, getMyPlanList, updateProgress, removeFromPlan } from '@/api/plan'
import { getSimpleMaterialList } from '@/api/study'
import { ElMessage } from 'element-plus'

export default {
  name: 'MyStudyPlan',
  components: {
    Plus,
    DocumentAdd
  },
  data() {
    return {
      planList: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      loading: false,
      dialogVisible: false,
      progressDialogVisible: false,
      addForm: {
        studyMaterialsId: '',
        planName: ''
      },
      materials: [],
      progressForm: {
        planId: null,
        progress: 0,
        status: 0
      },
      addRules: {
        studyMaterialsId: [
          { required: true, message: '请选择学习资料', trigger: 'change' }
        ]
      },
      progressRules: {
        progress: [
          { required: true, message: '进度不能为空', trigger: 'blur' },
          { type: 'number', min: 0, max: 100, message: '进度必须在0-100之间', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '状态不能为空', trigger: 'blur' }
        ]
      }
    }
  },
  mounted() {
    this.getPlanList()
    this.getMaterialsList()
  },
  methods: {
    getMaterialsList() {
      getSimpleMaterialList().then(response => {
        if (response.code === 200) {
          this.materials = response.data || []
        }
      }).catch(error => {
        console.error('获取学习资料列表失败:', error)
      })
    },
    getPlanList() {
      this.loading = true
      getMyPlanList(this.pageNum, this.pageSize).then(response => {
        if (response.code === 200) {
          this.planList = response.data.rows || []
          this.total = response.data.total || 0
        } else {
          ElMessage.error(response.msg || '获取计划列表失败')
        }
      }).catch(error => {
        console.error('获取计划列表失败:', error)
        ElMessage.error('获取计划列表失败')
      }).finally(() => {
        this.loading = false
      })
    },
    
    addPlan() {
      this.$refs.addFormRef.validate((valid) => {
        if (valid) {
          addToPlan({
            studyMaterialsId: Number(this.addForm.studyMaterialsId),
            planName: this.addForm.planName
          }).then(response => {
            if (response.code === 200) {
              ElMessage.success('添加计划成功')
              this.dialogVisible = false
              this.getPlanList()
              this.addForm = { studyMaterialsId: '', planName: '' }
            } else {
              ElMessage.error(response.msg || '添加计划失败')
            }
          }).catch(error => {
            console.error('添加计划失败:', error)
            ElMessage.error('添加计划失败')
          })
        }
      })
    },
    
    openProgressDialog(plan) {
      console.log('当前计划:', plan)
      console.log('计划ID:', plan.planId)
      this.progressForm = {
        planId: plan.planId,
        progress: plan.progress,
        status: plan.status
      }
      console.log('progressForm:', this.progressForm)
      this.progressDialogVisible = true
    },
    
    updatePlanProgress() {
      console.log('提交前的 progressForm:', this.progressForm)
      this.$refs.progressFormRef.validate((valid) => {
        if (valid) {
          console.log('提交的对象:', this.progressForm)
          updateProgress(this.progressForm).then(response => {
            if (response.code === 200) {
              ElMessage.success('更新进度成功')
              this.progressDialogVisible = false
              this.getPlanList()
            } else {
              ElMessage.error(response.msg || '更新进度失败')
            }
          }).catch(error => {
            console.error('更新进度失败:', error)
            ElMessage.error('更新进度失败')
          })
        }
      })
    },
    
    confirmRemove(plan) {
      this.$confirm(`确定要移除计划 "${plan.planName}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        removeFromPlan(plan.planId).then(response => {
          if (response.code === 200) {
            ElMessage.success('移除计划成功')
            this.getPlanList()
          } else {
            ElMessage.error(response.msg || '移除计划失败')
          }
        }).catch(error => {
          console.error('移除计划失败:', error)
          ElMessage.error('移除计划失败')
        })
      }).catch(() => {})
    },
    
    getStatusType(status) {
      switch (status) {
        case 0: return 'info'
        case 1: return 'success'
        case 2: return 'danger'
        default: return 'info'
      }
    },
    
    getStatusText(status) {
      switch (status) {
        case 0: return '学习中'
        case 1: return '已完成'
        case 2: return '已放弃'
        default: return '未知'
      }
    },
    
    getProgressColor(progress) {
      if (progress === 100) return '#67C23A'
      if (progress >= 75) return '#E6A23C'
      if (progress >= 50) return '#F56C6C'
      return '#409EFF'
    },
    
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    
    handleSizeChange(size) {
      this.pageSize = size
      this.getPlanList()
    },
    
    handleCurrentChange(current) {
      this.pageNum = current
      this.getPlanList()
    }
  }
}
</script>

<style scoped>
.study-plan-container {
  padding: 20px;
}

.plan-actions {
  margin-bottom: 24px;
  display: flex;
  justify-content: flex-start;
}

.plan-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.plan-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.plan-progress {
  margin-bottom: 16px;
  position: relative;
}

.progress-text {
  position: absolute;
  right: 0;
  top: 0;
  font-size: 14px;
  color: #606266;
}

.plan-meta {
  margin-bottom: 16px;
  font-size: 14px;
  color: #909399;
}

.plan-actions {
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

@media (max-width: 900px) {
  .plan-list {
    grid-template-columns: 1fr;
  }
}
</style>