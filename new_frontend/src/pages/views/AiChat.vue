<template>
  <div class="ai-chat-container">
    <div class="chat-header">
      <h2>
        <el-icon><ChatDotRound /></el-icon>
        AI 智能咨询
      </h2>
      <el-button type="danger" size="small" @click="clearChat">清空对话</el-button>
    </div>

    <div class="chat-messages" ref="messagesContainer">
      <div v-if="messages.length === 0" class="empty-state">
        <el-icon :size="60"><ChatDotRound /></el-icon>
        <p>你好！我是智能助手，有什么可以帮你的吗？</p>
      </div>
      
      <div 
        v-for="(message, index) in messages" 
        :key="index"
        :class="['message-item', message.role]"
      >
        <div class="message-avatar">
          <el-icon v-if="message.role === 'user'" :size="32"><User /></el-icon>
          <el-icon v-else :size="32"><Monitor /></el-icon>
        </div>
        <div class="message-content">
          <div class="message-role">
            {{ message.role === 'user' ? '你' : 'AI助手' }}
          </div>
          <div class="message-text" v-html="formatMessage(message.content)"></div>
          <div v-if="message.role === 'ai' && message.loading" class="typing-indicator">
            <span></span>
            <span></span>
            <span></span>
          </div>
        </div>
      </div>
    </div>

    <div class="chat-input-area">
      <el-input
        v-model="inputMessage"
        type="textarea"
        :rows="3"
        placeholder="请输入你的问题..."
        @keydown.ctrl.enter="sendMessage"
        :disabled="loading"
      />
      <div class="input-actions">
        <span class="hint">按 Ctrl+Enter 发送</span>
        <el-button 
          type="primary" 
          @click="sendMessage" 
          :loading="loading"
          :disabled="!inputMessage.trim()"
        >
          发送
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { ChatDotRound, User, Monitor } from '@element-plus/icons-vue'

export default {
  name: 'AiChat',
  components: {
    ChatDotRound,
    User,
    Monitor
  },
  data() {
    return {
      messages: [],
      inputMessage: '',
      loading: false,
      eventSource: null
    }
  },
  mounted() {
    this.loadFromLocalStorage()
  },
  beforeUnmount() {
    this.closeEventSource()
  },
  methods: {
    formatMessage(content) {
      if (!content) return ''
      return content.replace(/\n/g, '<br>')
    },
    
    sendMessage() {
      if (!this.inputMessage.trim() || this.loading) return
      
      const userMessage = {
        role: 'user',
        content: this.inputMessage.trim()
      }
      
      this.messages.push(userMessage)
      const messageToSend = this.inputMessage.trim()
      this.inputMessage = ''
      this.loading = true
      
      const aiMessage = {
        role: 'ai',
        content: '',
        loading: true
      }
      this.messages.push(aiMessage)
      
      this.scrollToBottom()
      this.sendChatRequest(messageToSend)
    },
    
    sendChatRequest(message) {
      const history = this.messages
        .slice(0, -1)
        .map(msg => ({
          role: msg.role,
          content: msg.content
        }))
      
      const requestData = {
        message: message,
        history: history
      }
      
      this.closeEventSource()
      
      fetch('/api/ai/chat/stream', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': 'Bearer ' + this.getToken()
        },
        body: JSON.stringify(requestData)
      }).then(response => {
        if (!response.ok) {
          throw new Error('请求失败')
        }
        
        const reader = response.body.getReader()
        const decoder = new TextDecoder()
        
        const readStream = () => {
          reader.read().then(({ done, value }) => {
            if (done) {
              this.loading = false
              this.messages[this.messages.length - 1].loading = false
              this.saveToLocalStorage()
              this.scrollToBottom()
              return
            }
            
            const chunk = decoder.decode(value, { stream: true })
            const lines = chunk.split('\n')
            
            lines.forEach(line => {
              let data = ''
              if (line.startsWith('data: ')) {
                data = line.substring(6)
              } else if (line.startsWith('data:')) {
                data = line.substring(5)
              }
              
              if (data && data !== '[DONE]') {
                this.messages[this.messages.length - 1].content += data
                this.scrollToBottom()
              }
            })
            
            readStream()
          }).catch(error => {
            console.error('读取流失败:', error)
            this.loading = false
            this.messages[this.messages.length - 1].loading = false
          })
        }
        
        readStream()
      }).catch(error => {
        console.error('发送请求失败:', error)
        this.loading = false
        this.messages[this.messages.length - 1].loading = false
        this.messages[this.messages.length - 1].content = '抱歉，发生了错误，请稍后再试。'
      })
    },
    
    getToken() {
      return localStorage.getItem('userToken') || ''
    },
    
    closeEventSource() {
      if (this.eventSource) {
        this.eventSource.close()
        this.eventSource = null
      }
    },
    
    clearChat() {
      this.$confirm('确定要清空所有对话记录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.messages = []
        this.saveToLocalStorage()
        this.$message.success('已清空对话')
      }).catch(() => {})
    },
    
    saveToLocalStorage() {
      localStorage.setItem('aiChatHistory', JSON.stringify(this.messages))
    },
    
    loadFromLocalStorage() {
      const saved = localStorage.getItem('aiChatHistory')
      if (saved) {
        try {
          this.messages = JSON.parse(saved)
        } catch (e) {
          console.error('加载历史记录失败:', e)
        }
      }
    },
    
    scrollToBottom() {
      this.$nextTick(() => {
        const container = this.$refs.messagesContainer
        if (container) {
          container.scrollTop = container.scrollHeight
        }
      })
    }
  }
}
</script>

<style scoped>
.ai-chat-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 120px);
  background-color: #f5f7fa;
  border-radius: 8px;
  overflow: hidden;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.chat-header h2 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.empty-state .el-icon {
  color: #409EFF;
  margin-bottom: 16px;
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #409EFF;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.message-item.user .message-avatar {
  background-color: #67C23A;
}

.message-content {
  max-width: 70%;
}

.message-role {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.message-item.user .message-role {
  text-align: right;
}

.message-text {
  padding: 12px 16px;
  border-radius: 8px;
  background-color: #fff;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.message-item.user .message-text {
  background-color: #409EFF;
  color: #fff;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 8px 0;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  background-color: #909399;
  border-radius: 50%;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-8px);
  }
}

.chat-input-area {
  background-color: #fff;
  padding: 16px 24px;
  border-top: 1px solid #e4e7ed;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.hint {
  font-size: 12px;
  color: #909399;
}
</style>