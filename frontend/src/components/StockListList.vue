<script setup>
import { ref, onMounted } from 'vue'
import { stockListApi } from '../services/api'

const emit = defineEmits(['select', 'refresh'])

const stockLists = ref([])
const loading = ref(true)
const showCreateModal = ref(false)
const newListName = ref('')
const showDeleteConfirm = ref(false)
const listToDelete = ref(null)

const fetchStockLists = async () => {
  loading.value = true
  try {
    const response = await stockListApi.getAll()
    stockLists.value = response.data
  } catch (error) {
    console.error('Failed to fetch stock lists:', error)
  } finally {
    loading.value = false
  }
}

const createStockList = async () => {
  if (!newListName.value.trim()) return
  
  try {
    await stockListApi.create(newListName.value.trim())
    newListName.value = ''
    showCreateModal.value = false
    await fetchStockLists()
  } catch (error) {
    console.error('Failed to create stock list:', error)
    alert('创建失败，请重试')
  }
}

const askDeleteStockList = (id) => {
  listToDelete.value = id
  showDeleteConfirm.value = true
}

const confirmDeleteStockList = async () => {
  if (!listToDelete.value) return
  
  try {
    await stockListApi.delete(listToDelete.value)
    await fetchStockLists()
  } catch (error) {
    console.error('Failed to delete stock list:', error)
    alert('删除失败，请重试')
  } finally {
    showDeleteConfirm.value = false
    listToDelete.value = null
  }
}

const cancelDeleteStockList = () => {
  showDeleteConfirm.value = false
  listToDelete.value = null
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getItemCount = (list) => {
  return list.items ? list.items.length : 0
}

const getTotalProgress = (list) => {
  if (!list.items || list.items.length === 0) return 0
  
  const total = list.items.reduce((sum, item) => sum + item.total, 0)
  const collected = list.items.reduce((sum, item) => sum + item.collected, 0)
  
  return total > 0 ? Math.round((collected / total) * 100) : 0
}

onMounted(() => {
  fetchStockLists()
})
</script>

<template>
  <div class="space-y-6">
    <div class="flex justify-between items-center">
      <h2 class="text-xl font-semibold">备货清单列表</h2>
      <button 
        @click="showCreateModal = true"
        class="bg-minecraft-green hover:bg-minecraft-green/80 px-4 py-2 rounded-lg font-medium transition flex items-center gap-2"
      >
        <span>+</span>
        新建清单
      </button>
    </div>

    <div v-if="loading" class="text-center py-12">
      <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-minecraft-green mx-auto"></div>
      <p class="mt-4">加载中...</p>
    </div>

    <div v-else-if="stockLists.length === 0" class="text-center py-12">
      <span class="text-6xl block mb-4">📋</span>
      <p class="text-gray-400">暂无备货清单</p>
      <p class="text-gray-500 text-sm mt-2">点击上方按钮创建新清单</p>
    </div>

    <div v-else class="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
      <div 
        v-for="list in stockLists" 
        :key="list.id"
        @click="emit('select', list)"
        class="bg-white/10 hover:bg-white/15 rounded-xl p-5 cursor-pointer transition border border-white/10"
      >
        <div class="flex justify-between items-start mb-3">
          <h3 class="text-lg font-semibold truncate flex-1">{{ list.name }}</h3>
          <button 
            @click.stop.prevent="askDeleteStockList(list.id)"
            class="text-red-400 hover:text-red-300 p-1"
          >
            ✕
          </button>
        </div>
        
        <div class="space-y-2 text-sm text-gray-300">
          <div class="flex justify-between">
            <span>物品数量</span>
            <span>{{ getItemCount(list) }}</span>
          </div>
          <div class="flex justify-between">
            <span>完成进度</span>
            <span>{{ getTotalProgress(list) }}%</span>
          </div>
          <div class="w-full bg-white/10 rounded-full h-2">
            <div 
              class="bg-minecraft-green h-2 rounded-full transition-all duration-300"
              :style="{ width: getTotalProgress(list) + '%' }"
            ></div>
          </div>
        </div>
        
        <div class="mt-4 text-xs text-gray-500">
          创建于 {{ formatDate(list.createdAt) }}
        </div>
      </div>
    </div>

    <div v-if="showCreateModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-gray-800 rounded-xl p-6 w-full max-w-md">
        <h3 class="text-xl font-semibold mb-4">新建备货清单</h3>
        <input 
          v-model="newListName"
          type="text" 
          placeholder="输入清单名称"
          class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green"
          @keyup.enter="createStockList"
        />
        <div class="flex justify-end gap-3 mt-4">
          <button 
            @click="showCreateModal = false"
            class="px-4 py-2 rounded-lg bg-white/10 hover:bg-white/20 transition"
          >
            取消
          </button>
          <button 
            @click="createStockList"
            class="px-4 py-2 rounded-lg bg-minecraft-green hover:bg-minecraft-green/80 transition"
          >
            创建
          </button>
        </div>
      </div>
    </div>

    <div v-if="showDeleteConfirm" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-gray-800 rounded-xl p-6 w-full max-w-md">
        <h3 class="text-xl font-semibold mb-4">确认删除</h3>
        <p class="text-gray-300 mb-6">确定要删除这个备货清单吗？此操作无法撤销。</p>
        <div class="flex justify-end gap-3">
          <button 
            @click="cancelDeleteStockList"
            class="px-4 py-2 rounded-lg bg-white/10 hover:bg-white/20 transition"
          >
            取消
          </button>
          <button 
            @click="confirmDeleteStockList"
            class="px-4 py-2 rounded-lg bg-red-500 hover:bg-red-500/80 transition"
          >
            确认删除
          </button>
        </div>
      </div>
    </div>
  </div>
</template>