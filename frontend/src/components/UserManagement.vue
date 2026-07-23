<script setup>
import { ref, onMounted } from 'vue'
import { authApi } from '../services/api'

const emit = defineEmits(['refresh'])

const users = ref([])
const loading = ref(true)
const showAddModal = ref(false)
const showDeleteConfirm = ref(false)
const userToDelete = ref(null)
const newUsername = ref('')
const newPassword = ref('')
const newEmail = ref('')
const newRole = ref('ROLE_USER')

const fetchUsers = async () => {
  loading.value = true
  try {
    const response = await authApi.getAllUsers()
    users.value = response.data || []
  } catch (error) {
    console.error('Failed to fetch users:', error)
  } finally {
    loading.value = false
  }
}

const addUser = async () => {
  if (!newUsername.value || !newPassword.value) {
    alert('请填写用户名和密码')
    return
  }
  
  if (newPassword.value.length < 6) {
    alert('密码长度至少为6位')
    return
  }
  
  try {
    await authApi.adminRegister({
      username: newUsername.value,
      password: newPassword.value,
      email: newEmail.value || null,
      role: newRole.value
    })
    newUsername.value = ''
    newPassword.value = ''
    newEmail.value = ''
    newRole.value = 'ROLE_USER'
    showAddModal.value = false
    await fetchUsers()
    alert('用户创建成功')
  } catch (error) {
    console.error('Failed to add user:', error)
    alert('创建失败，用户名可能已存在')
  }
}

const askDeleteUser = (username) => {
  userToDelete.value = username
  showDeleteConfirm.value = true
}

const confirmDeleteUser = async () => {
  if (!userToDelete.value) return
  
  try {
    await authApi.deleteUser(userToDelete.value)
    users.value = users.value.filter(u => u.username !== userToDelete.value)
  } catch (error) {
    console.error('Failed to delete user:', error)
    alert('删除失败')
  } finally {
    showDeleteConfirm.value = false
    userToDelete.value = null
  }
}

const cancelDeleteUser = () => {
  showDeleteConfirm.value = false
  userToDelete.value = null
}

const getRoleLabel = (role) => {
  return role === 'ROLE_ADMIN' ? '管理员' : '普通用户'
}

onMounted(() => {
  fetchUsers()
})
</script>

<template>
  <div class="space-y-6">
    <div class="bg-white/10 rounded-xl p-6">
      <div class="flex justify-between items-center mb-6 flex-wrap gap-4">
        <h2 class="text-2xl font-bold">用户管理</h2>
        <button 
          @click="showAddModal = true"
          class="bg-minecraft-green hover:bg-minecraft-green/80 px-4 py-2 rounded-lg font-medium transition flex items-center gap-2"
        >
          <span>+</span>
          添加用户
        </button>
      </div>
      
      <div v-if="loading" class="text-center py-12">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-minecraft-green mx-auto"></div>
        <p class="mt-4">加载中...</p>
      </div>
      
      <div v-else-if="users.length === 0" class="bg-white/10 rounded-xl p-12 text-center">
        <span class="text-6xl block mb-4">👥</span>
        <p class="text-gray-400">暂无用户</p>
      </div>
      
      <div v-else class="bg-white/10 rounded-xl overflow-hidden overflow-x-auto">
        <table class="w-full min-w-[640px]">
          <thead class="bg-white/10">
            <tr>
              <th class="px-4 py-3 text-left font-semibold text-sm">用户名</th>
              <th class="px-4 py-3 text-left font-semibold text-sm">邮箱</th>
              <th class="px-4 py-3 text-center font-semibold text-sm">角色</th>
              <th class="px-4 py-3 text-center font-semibold text-sm">在线状态</th>
              <th class="px-4 py-3 text-center font-semibold text-sm">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr 
              v-for="user in users" 
              :key="user.username"
              class="border-t border-white/5 hover:bg-white/5 transition"
            >
              <td class="px-4 py-3 font-medium">{{ user.username }}</td>
              <td class="px-4 py-3">{{ user.email || '-' }}</td>
              <td class="px-4 py-3 text-center">
                <span 
                  class="inline-flex items-center gap-1 px-2 py-1 rounded text-xs"
                  :class="user.role === 'ROLE_ADMIN' ? 'bg-yellow-500/20 text-yellow-400' : 'bg-blue-500/20 text-blue-400'"
                >
                  {{ getRoleLabel(user.role) }}
                </span>
              </td>
              <td class="px-4 py-3 text-center">
                <span 
                  class="inline-flex items-center gap-1 text-xs"
                  :class="user.online ? 'text-green-400' : 'text-gray-500'"
                >
                  <span class="w-2 h-2 rounded-full" :class="user.online ? 'bg-green-500' : 'bg-gray-500'"></span>
                  {{ user.online ? '在线' : '离线' }}
                </span>
              </td>
              <td class="px-4 py-3 text-center">
                <button 
                  @click="askDeleteUser(user.username)"
                  class="text-red-400 hover:text-red-300 px-2 py-1 text-xs"
                  :disabled="user.role === 'ROLE_ADMIN'"
                  :class="{ 'opacity-50 cursor-not-allowed': user.role === 'ROLE_ADMIN' }"
                >
                  删除
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="showAddModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-gray-800 rounded-xl p-6 w-full max-w-md">
        <h3 class="text-xl font-semibold mb-4">添加用户</h3>
        <div class="space-y-4">
          <div>
            <label class="block text-gray-400 text-sm mb-2">用户名</label>
            <input 
              v-model="newUsername"
              type="text"
              placeholder="请输入用户名"
              class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green"
            />
          </div>
          <div>
            <label class="block text-gray-400 text-sm mb-2">密码</label>
            <input 
              v-model="newPassword"
              type="password"
              placeholder="请输入密码（至少6位）"
              class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green"
            />
          </div>
          <div>
            <label class="block text-gray-400 text-sm mb-2">邮箱（可选）</label>
            <input 
              v-model="newEmail"
              type="email"
              placeholder="请输入邮箱"
              class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green"
            />
          </div>
          <div>
            <label class="block text-gray-400 text-sm mb-2">角色</label>
            <select 
              v-model="newRole"
              class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green"
            >
              <option value="ROLE_USER">普通用户</option>
              <option value="ROLE_ADMIN">管理员</option>
            </select>
          </div>
        </div>
        <div class="flex justify-end gap-3 mt-4">
          <button 
            @click="showAddModal = false"
            class="px-4 py-2 rounded-lg bg-white/10 hover:bg-white/20 transition"
          >
            取消
          </button>
          <button 
            @click="addUser"
            class="px-4 py-2 rounded-lg bg-minecraft-green hover:bg-minecraft-green/80 transition"
          >
            添加
          </button>
        </div>
      </div>
    </div>

    <div v-if="showDeleteConfirm" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-gray-800 rounded-xl p-6 w-full max-w-md">
        <h3 class="text-xl font-semibold mb-4">确认删除</h3>
        <p class="text-gray-300 mb-6">确定要删除用户 <span class="text-white font-medium">{{ userToDelete }}</span> 吗？此操作无法撤销。</p>
        <div class="flex justify-end gap-3">
          <button 
            @click="cancelDeleteUser"
            class="px-4 py-2 rounded-lg bg-white/10 hover:bg-white/20 transition"
          >
            取消
          </button>
          <button 
            @click="confirmDeleteUser"
            class="px-4 py-2 rounded-lg bg-red-500 hover:bg-red-500/80 transition"
          >
            确认删除
          </button>
        </div>
      </div>
    </div>
  </div>
</template>