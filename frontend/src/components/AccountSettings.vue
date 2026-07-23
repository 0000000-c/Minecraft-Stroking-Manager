<script setup>
import { ref, computed } from 'vue'
import { authApi } from '../services/api'

const emit = defineEmits(['logout', 'refresh'])

const currentUser = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user) : null
})

const oldPassword = ref('')
const newPassword = ref('')
const confirmPassword = ref('')
const showDeleteConfirm = ref(false)
const passwordChanged = ref(false)

const isAdmin = computed(() => {
  return currentUser.value?.role === 'ROLE_ADMIN'
})

const changePassword = async () => {
  if (!oldPassword.value || !newPassword.value || !confirmPassword.value) {
    alert('请填写所有密码字段')
    return
  }
  
  if (newPassword.value !== confirmPassword.value) {
    alert('新密码和确认密码不一致')
    return
  }
  
  if (newPassword.value.length < 6) {
    alert('新密码长度至少为6位')
    return
  }
  
  try {
    await authApi.changePassword(oldPassword.value, newPassword.value)
    passwordChanged.value = true
    oldPassword.value = ''
    newPassword.value = ''
    confirmPassword.value = ''
    setTimeout(() => {
      passwordChanged.value = false
    }, 3000)
    alert('密码修改成功')
  } catch (error) {
    console.error('Failed to change password:', error)
    alert('密码修改失败，旧密码不正确')
  }
}

const confirmDeleteAccount = () => {
  showDeleteConfirm.value = true
}

const cancelDeleteAccount = () => {
  showDeleteConfirm.value = false
}

const deleteAccount = async () => {
  try {
    await authApi.deleteUser(currentUser.value?.username)
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    emit('logout')
  } catch (error) {
    console.error('Failed to delete account:', error)
    alert('注销失败')
  }
}
</script>

<template>
  <div class="space-y-6">
    <div class="bg-white/10 rounded-xl p-6">
      <h2 class="text-2xl font-bold mb-6">账号管理</h2>
      
      <div class="bg-white/5 rounded-lg p-4 mb-6">
        <h3 class="text-lg font-semibold mb-4">个人信息</h3>
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div class="flex justify-between items-center">
            <span class="text-gray-400">用户名</span>
            <span class="font-medium">{{ currentUser?.username }}</span>
          </div>
          <div class="flex justify-between items-center">
            <span class="text-gray-400">角色</span>
            <span :class="isAdmin ? 'text-yellow-400 font-medium' : 'font-medium'">
              {{ isAdmin ? '管理员' : '普通用户' }}
            </span>
          </div>
          <div class="flex justify-between items-center">
            <span class="text-gray-400">邮箱</span>
            <span class="font-medium">{{ currentUser?.email || '未设置' }}</span>
          </div>
          <div class="flex justify-between items-center">
            <span class="text-gray-400">注册时间</span>
            <span class="font-medium">{{ currentUser?.createdAt ? new Date(currentUser.createdAt).toLocaleString() : '-' }}</span>
          </div>
        </div>
      </div>
      
      <div class="bg-white/5 rounded-lg p-4">
        <h3 class="text-lg font-semibold mb-4">修改密码</h3>
        <div class="space-y-4">
          <div>
            <label class="block text-gray-400 text-sm mb-2">旧密码</label>
            <input 
              v-model="oldPassword"
              type="password"
              placeholder="请输入旧密码"
              class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green"
            />
          </div>
          <div>
            <label class="block text-gray-400 text-sm mb-2">新密码</label>
            <input 
              v-model="newPassword"
              type="password"
              placeholder="请输入新密码（至少6位）"
              class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green"
            />
          </div>
          <div>
            <label class="block text-gray-400 text-sm mb-2">确认新密码</label>
            <input 
              v-model="confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
              class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green"
            />
          </div>
          <button 
            @click="changePassword"
            class="bg-minecraft-green hover:bg-minecraft-green/80 px-6 py-3 rounded-lg font-medium transition w-full sm:w-auto"
            :class="{ 'opacity-50 cursor-not-allowed': !oldPassword || !newPassword || !confirmPassword }"
            :disabled="!oldPassword || !newPassword || !confirmPassword"
          >
            修改密码
          </button>
          <div v-if="passwordChanged" class="text-green-400 text-sm">
            ✅ 密码修改成功
          </div>
        </div>
      </div>
      
      <div class="bg-red-500/10 rounded-lg p-4 mt-6">
        <h3 class="text-lg font-semibold text-red-400 mb-4">注销账户</h3>
        <p class="text-gray-400 text-sm mb-4">
          此操作将永久删除您的账户及所有相关数据，无法撤销。请谨慎操作。
        </p>
        <button 
          @click="confirmDeleteAccount"
          class="bg-red-500 hover:bg-red-500/80 px-6 py-3 rounded-lg font-medium transition w-full sm:w-auto"
        >
          注销账户
        </button>
      </div>
    </div>

    <div v-if="showDeleteConfirm" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-gray-800 rounded-xl p-6 w-full max-w-md">
        <h3 class="text-xl font-semibold mb-4">确认注销账户</h3>
        <p class="text-gray-300 mb-6">确定要注销您的账户吗？此操作无法撤销，所有数据将被永久删除。</p>
        <div class="flex justify-end gap-3">
          <button 
            @click="cancelDeleteAccount"
            class="px-4 py-2 rounded-lg bg-white/10 hover:bg-white/20 transition"
          >
            取消
          </button>
          <button 
            @click="deleteAccount"
            class="px-4 py-2 rounded-lg bg-red-500 hover:bg-red-500/80 transition"
          >
            确认注销
          </button>
        </div>
      </div>
    </div>
  </div>
</template>