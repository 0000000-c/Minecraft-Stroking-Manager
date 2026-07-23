<script setup>
import { ref, onMounted, computed } from 'vue'
import StockListList from './components/StockListList.vue'
import StockListDetail from './components/StockListDetail.vue'
import Login from './components/Login.vue'
import Register from './components/Register.vue'
import AccountSettings from './components/AccountSettings.vue'
import UserManagement from './components/UserManagement.vue'
import websocket from './services/websocket'
import { authApi } from './services/api'

const currentView = ref('list')
const selectedStockList = ref(null)
const currentPage = ref('dashboard')
const currentUser = ref(null)
const allUsers = ref([])

const isAuthenticated = computed(() => {
  return currentUser.value !== null
})

const isAdmin = computed(() => {
  return currentUser.value?.role === 'ROLE_ADMIN'
})

const onlineCount = computed(() => {
  return allUsers.value.filter(u => u.online).length
})

const fetchAllUsers = async () => {
  try {
    const response = await authApi.getAllUsers()
    allUsers.value = response.data || []
  } catch (error) {
    console.error('Failed to fetch users:', error)
  }
}

onMounted(() => {
  const savedUser = localStorage.getItem('user')
  const savedToken = localStorage.getItem('token')
  
  if (savedUser && savedToken) {
    try {
      currentUser.value = JSON.parse(savedUser)
      currentPage.value = 'dashboard'
      
      if (currentUser.value.firstLogin) {
        alert('欢迎首次登录！请尽快修改您的密码。')
      }
      
      websocket.connect()
      websocket.setOnlineUsersCallback((users) => {
        allUsers.value.forEach(user => {
          user.online = users.includes(user.username)
        })
      })
      fetchAllUsers()
    } catch (e) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      currentPage.value = 'login'
    }
  } else {
    currentPage.value = 'login'
  }
})

const handleLogin = (user) => {
  currentUser.value = user
  currentPage.value = 'dashboard'
  
  if (user.firstLogin) {
    alert('欢迎首次登录！请尽快修改您的密码。')
  }
  
  websocket.connect()
  websocket.setOnlineUsersCallback((users) => {
    allUsers.value.forEach(u => {
      u.online = users.includes(u.username)
    })
  })
  fetchAllUsers()
}

const handleRegister = (user) => {
  currentUser.value = user
  currentPage.value = 'dashboard'
  websocket.connect()
  websocket.setOnlineUsersCallback((users) => {
    allUsers.value.forEach(u => {
      u.online = users.includes(u.username)
    })
  })
  fetchAllUsers()
}

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  currentUser.value = null
  currentPage.value = 'login'
  allUsers.value = []
  websocket.disconnect()
}

const viewStockList = (stockList) => {
  selectedStockList.value = stockList
  currentView.value = 'detail'
}

const backToList = () => {
  selectedStockList.value = null
  currentView.value = 'list'
}

const refreshList = () => {
  currentView.value = 'list'
}

const showRegister = () => {
  currentPage.value = 'register'
}

const showLogin = () => {
  currentPage.value = 'login'
}

const showAccountSettings = () => {
  currentView.value = 'account'
}

const showUserManagement = () => {
  currentView.value = 'users'
}
</script>

<template>
  <div class="min-h-screen text-white">
    <Login 
      v-if="currentPage === 'login'" 
      @login="handleLogin"
      @show-register="showRegister"
    />
    
    <Register 
      v-else-if="currentPage === 'register'" 
      @register="handleRegister"
      @show-login="showLogin"
    />
    
    <template v-else>
      <header class="bg-gradient-to-r from-minecraft-green to-minecraft-purple py-4 px-6 shadow-lg">
        <div class="max-w-7xl mx-auto flex items-center justify-between flex-wrap gap-4">
          <div class="flex items-center gap-3">
            <span class="text-3xl">⛏️</span>
            <h1 class="text-2xl font-bold">Minecraft 备货管理</h1>
          </div>
          
          <div class="flex items-center gap-4 flex-wrap">
            <span class="text-gray-200">欢迎, {{ currentUser?.username }}</span>
            <span v-if="isAdmin" class="text-yellow-400 text-sm">管理员</span>
            
            <div class="flex items-center gap-2">
              <button 
                @click="showAccountSettings"
                class="bg-white/20 hover:bg-white/30 px-4 py-2 rounded-lg transition"
              >
                账号设置
              </button>
              <button 
                v-if="isAdmin"
                @click="showUserManagement"
                class="bg-yellow-500/80 hover:bg-yellow-500 px-4 py-2 rounded-lg transition"
              >
                用户管理
              </button>
              <button 
                v-if="currentView !== 'list'"
                @click="backToList"
                class="bg-white/20 hover:bg-white/30 px-4 py-2 rounded-lg transition"
              >
                返回列表
              </button>
              <button 
                @click="handleLogout"
                class="bg-red-500/80 hover:bg-red-500 px-4 py-2 rounded-lg transition"
              >
                退出登录
              </button>
            </div>
          </div>
        </div>
      </header>
      
      <div class="max-w-7xl mx-auto px-6 py-8 flex gap-6 flex-col lg:flex-row">
        <aside class="w-full lg:w-64 flex-shrink-0">
          <div class="bg-white/10 rounded-xl p-4">
            <h3 class="text-lg font-semibold mb-4 flex items-center gap-2">
              <span>👥</span>
              用户列表
              <span class="bg-green-500 text-white text-xs px-2 py-0.5 rounded-full">
                {{ onlineCount }}/{{ allUsers.length }}
              </span>
            </h3>
            <div v-if="allUsers.length === 0" class="text-gray-500 text-sm">
              暂无用户
            </div>
            <div v-else class="space-y-2">
              <div 
                v-for="user in allUsers" 
                :key="user.username"
                class="flex items-center justify-between p-2 rounded-lg"
                :class="{ 'bg-green-500/20': user.username === currentUser?.username }"
              >
                <div class="flex items-center gap-2">
                  <span 
                    class="w-2 h-2 rounded-full"
                    :class="user.online ? 'bg-green-500 animate-pulse' : 'bg-gray-500'"
                  ></span>
                  <span class="text-sm" :class="{ 'text-green-400': user.username === currentUser?.username }">
                    {{ user.username }}
                    <span v-if="user.username === currentUser?.username" class="text-xs text-gray-400">(你)</span>
                    <span v-if="user.role === 'ROLE_ADMIN'" class="text-xs text-yellow-400 ml-1">管理员</span>
                  </span>
                </div>
              </div>
            </div>
          </div>
        </aside>
        
        <main class="flex-1">
          <StockListList 
            v-if="currentView === 'list'" 
            @select="viewStockList"
            @refresh="refreshList"
          />
          <StockListDetail 
            v-else-if="currentView === 'detail'" 
            :stockList="selectedStockList"
            @back="backToList"
            @refresh="refreshList"
          />
          <AccountSettings 
            v-else-if="currentView === 'account'"
            @logout="handleLogout"
          />
          <UserManagement 
            v-else-if="currentView === 'users'"
            @refresh="fetchAllUsers"
          />
        </main>
      </div>
    </template>
  </div>
</template>