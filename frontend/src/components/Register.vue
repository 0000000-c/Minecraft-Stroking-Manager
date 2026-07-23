<script setup>
import { ref } from 'vue'
import { authApi } from '../services/api'

const emit = defineEmits(['register', 'showLogin'])

const username = ref('')
const password = ref('')
const confirmPassword = ref('')
const email = ref('')
const loading = ref(false)
const error = ref('')

const handleRegister = async () => {
  error.value = ''
  
  if (!username.value.trim()) {
    error.value = '请输入用户名'
    return
  }
  
  if (username.value.length < 3 || username.value.length > 50) {
    error.value = '用户名长度应在3-50个字符之间'
    return
  }
  
  if (!password.value) {
    error.value = '请输入密码'
    return
  }
  
  if (password.value.length < 6) {
    error.value = '密码长度应不少于6个字符'
    return
  }
  
  if (password.value !== confirmPassword.value) {
    error.value = '两次输入的密码不一致'
    return
  }
  
  loading.value = true
  
  try {
    const response = await authApi.register({
      username: username.value.trim(),
      password: password.value,
      email: email.value.trim() || null
    })
    
    if (response.data && response.data.token) {
      localStorage.setItem('token', response.data.token)
      localStorage.setItem('user', JSON.stringify(response.data.user))
      emit('register', response.data.user)
    } else {
      error.value = '注册失败，用户名可能已存在'
    }
  } catch (err) {
    error.value = '注册失败，请重试'
    console.error('Register error:', err)
  } finally {
    loading.value = false
  }
}

const handleKeyPress = (e) => {
  if (e.key === 'Enter') {
    handleRegister()
  }
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-gradient-to-br from-minecraft-dark to-minecraft-gray">
    <div class="bg-white/10 backdrop-blur-md rounded-2xl p-8 w-full max-w-md border border-white/20">
      <div class="text-center mb-8">
        <div class="text-6xl mb-4">📝</div>
        <h1 class="text-2xl font-bold text-white">创建账户</h1>
        <p class="text-gray-400 mt-2">注册成为备货团队的一员</p>
      </div>

      <form @submit.prevent="handleRegister" class="space-y-5">
        <div>
          <label class="block text-gray-300 text-sm font-medium mb-2">用户名</label>
          <input
            v-model="username"
            type="text"
            placeholder="请输入用户名"
            class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green text-white placeholder-gray-500"
            @keyup.enter="handleKeyPress"
          />
        </div>

        <div>
          <label class="block text-gray-300 text-sm font-medium mb-2">邮箱（可选）</label>
          <input
            v-model="email"
            type="email"
            placeholder="请输入邮箱地址"
            class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green text-white placeholder-gray-500"
            @keyup.enter="handleKeyPress"
          />
        </div>

        <div>
          <label class="block text-gray-300 text-sm font-medium mb-2">密码</label>
          <input
            v-model="password"
            type="password"
            placeholder="请输入密码（至少6位）"
            class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green text-white placeholder-gray-500"
            @keyup.enter="handleKeyPress"
          />
        </div>

        <div>
          <label class="block text-gray-300 text-sm font-medium mb-2">确认密码</label>
          <input
            v-model="confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green text-white placeholder-gray-500"
            @keyup.enter="handleKeyPress"
          />
        </div>

        <div v-if="error" class="bg-red-500/20 border border-red-500/50 rounded-lg p-3 text-red-400 text-sm">
          {{ error }}
        </div>

        <button
          type="submit"
          :disabled="loading"
          class="w-full bg-minecraft-green hover:bg-minecraft-green/80 disabled:bg-minecraft-green/50 disabled:cursor-not-allowed text-white font-semibold py-3 rounded-lg transition flex items-center justify-center gap-2"
        >
          <span v-if="loading" class="animate-spin rounded-full h-5 w-5 border-b-2 border-white"></span>
          <span>{{ loading ? '注册中...' : '注册' }}</span>
        </button>
      </form>

      <div class="mt-6 text-center">
        <p class="text-gray-400">
          已有账户？
          <button
            @click="emit('showLogin')"
            class="text-minecraft-green hover:text-minecraft-green/80 font-medium ml-1"
          >
            立即登录
          </button>
        </p>
      </div>
    </div>
  </div>
</template>