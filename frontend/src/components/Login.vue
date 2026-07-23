<script setup>
import { ref } from 'vue'
import { authApi } from '../services/api'

const emit = defineEmits(['login', 'showRegister'])

const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')

const handleLogin = async () => {
  error.value = ''
  
  if (!username.value.trim()) {
    error.value = '请输入用户名'
    return
  }
  
  if (!password.value.trim()) {
    error.value = '请输入密码'
    return
  }
  
  loading.value = true
  
  try {
    const response = await authApi.login(username.value.trim(), password.value)
    if (response.data && response.data.token) {
      localStorage.setItem('token', response.data.token)
      localStorage.setItem('user', JSON.stringify(response.data.user))
      emit('login', response.data.user)
    } else {
      error.value = '用户名或密码错误'
    }
  } catch (err) {
    error.value = '登录失败，请重试'
    console.error('Login error:', err)
  } finally {
    loading.value = false
  }
}

const handleKeyPress = (e) => {
  if (e.key === 'Enter') {
    handleLogin()
  }
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-gradient-to-br from-minecraft-dark to-minecraft-gray">
    <div class="bg-white/10 backdrop-blur-md rounded-2xl p-8 w-full max-w-md border border-white/20">
      <div class="text-center mb-8">
        <div class="text-6xl mb-4">⛏️</div>
        <h1 class="text-2xl font-bold text-white">Minecraft 备货管理</h1>
        <p class="text-gray-400 mt-2">登录您的账户</p>
      </div>

      <form @submit.prevent="handleLogin" class="space-y-6">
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
          <label class="block text-gray-300 text-sm font-medium mb-2">密码</label>
          <input
            v-model="password"
            type="password"
            placeholder="请输入密码"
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
          <span>{{ loading ? '登录中...' : '登录' }}</span>
        </button>
      </form>

      <div class="mt-6 text-center">
        <p class="text-gray-400">
          还没有账户？
          <button
            @click="emit('showRegister')"
            class="text-minecraft-green hover:text-minecraft-green/80 font-medium ml-1"
          >
            立即注册
          </button>
        </p>
      </div>
    </div>
  </div>
</template>