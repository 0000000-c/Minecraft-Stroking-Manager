<script setup>
import { ref, computed, onMounted, watch, onUnmounted } from 'vue'
import { stockListApi } from '../services/api'
import websocket from '../services/websocket'

const props = defineProps({
  stockList: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['back', 'refresh'])

const items = ref([])
const loading = ref(true)
const showImportModal = ref(false)
const importText = ref('')
const showAddModal = ref(false)
const newItemName = ref('')
const newItemTotal = ref(0)
const showDeleteConfirm = ref(false)
const itemToDelete = ref(null)
const showCompleteAllConfirm = ref(false)

const currentUser = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user) : null
})

const totalItems = computed(() => items.value.length)
const totalCollected = computed(() => items.value.reduce((sum, item) => sum + item.collected, 0))
const totalRequired = computed(() => items.value.reduce((sum, item) => sum + item.total, 0))
const overallProgress = computed(() => {
  return totalRequired.value > 0 
    ? Math.round((totalCollected.value / totalRequired.value) * 100) 
    : 0
})

const formatMinecraftStorage = (num) => {
  if (num === 0) return '0'
  
  const shulkerBox = 54 * 1728
  const chest = 1728
  const stack = 64
  
  const x = Math.floor(num / shulkerBox)
  const remainderAfterShulker = num % shulkerBox
  
  const a = Math.floor(remainderAfterShulker / chest)
  const remainderAfterChest = remainderAfterShulker % chest
  
  const b = Math.floor(remainderAfterChest / stack)
  const c = remainderAfterChest % stack
  
  const parts = []
  if (x > 0) parts.push(`${x}×潜影盒`)
  if (a > 0) parts.push(`${a}×箱子`)
  if (b > 0) parts.push(`${b}×组`)
  if (c > 0) parts.push(`${c}`)
  
  return parts.join(' + ')
}

const fetchStockListDetail = async () => {
  loading.value = true
  try {
    const response = await stockListApi.getById(props.stockList.id)
    items.value = response.data.items || []
  } catch (error) {
    console.error('Failed to fetch stock list detail:', error)
  } finally {
    loading.value = false
  }
}

const handleWebSocketUpdate = (message) => {
  const index = items.value.findIndex(item => item.id === message.item.id)
  if (index !== -1) {
    items.value[index] = { ...items.value[index], ...message.item }
  }
}

const updateCollected = async (item, value) => {
  if (item.claimedBy && item.claimedBy !== currentUser.value?.username) {
    alert(`该物品已被 ${item.claimedBy} 认领，无法修改`)
    return
  }
  
  const newCollected = Math.max(0, Math.min(item.total, parseInt(value) || 0))
  
  try {
    const response = await stockListApi.updateItem(props.stockList.id, item.id, newCollected)
    const index = items.value.findIndex(i => i.id === item.id)
    if (index !== -1) {
      items.value[index] = response.data
    }
  } catch (error) {
    console.error('Failed to update collected:', error)
    alert(error.response?.data?.message || '更新失败，请重试')
  }
}

const askDeleteItem = (itemId) => {
  itemToDelete.value = itemId
  showDeleteConfirm.value = true
}

const confirmDeleteItem = async () => {
  if (!itemToDelete.value) return
  
  try {
    await stockListApi.deleteItem(props.stockList.id, itemToDelete.value)
    items.value = items.value.filter(item => item.id !== itemToDelete.value)
  } catch (error) {
    console.error('Failed to delete item:', error)
    alert('删除失败，请重试')
  } finally {
    showDeleteConfirm.value = false
    itemToDelete.value = null
  }
}

const cancelDeleteItem = () => {
  showDeleteConfirm.value = false
  itemToDelete.value = null
}

const claimItem = async (item) => {
  if (item.claimedBy) {
    alert(`该物品已被 ${item.claimedBy} 认领`)
    return
  }
  
  try {
    const response = await stockListApi.claimItem(props.stockList.id, item.id)
    const index = items.value.findIndex(i => i.id === item.id)
    if (index !== -1) {
      items.value[index] = response.data
    }
  } catch (error) {
    console.error('Failed to claim item:', error)
    alert(error.response?.data?.message || '认领失败，请重试')
  }
}

const unclaimItem = async (item) => {
  if (item.claimedBy !== currentUser.value?.username) {
    alert('只能取消自己认领的物品')
    return
  }
  
  try {
    const response = await stockListApi.unclaimItem(props.stockList.id, item.id)
    const index = items.value.findIndex(i => i.id === item.id)
    if (index !== -1) {
      items.value[index] = response.data
    }
  } catch (error) {
    console.error('Failed to unclaim item:', error)
    alert(error.response?.data?.message || '取消认领失败，请重试')
  }
}

const completeItem = async (item) => {
  if (item.claimedBy && item.claimedBy !== currentUser.value?.username) {
    alert(`该物品已被 ${item.claimedBy} 认领，无法修改`)
    return
  }
  
  try {
    const response = await stockListApi.updateItem(props.stockList.id, item.id, item.total)
    const index = items.value.findIndex(i => i.id === item.id)
    if (index !== -1) {
      items.value[index] = response.data
    }
  } catch (error) {
    console.error('Failed to complete item:', error)
    alert(error.response?.data?.message || '操作失败，请重试')
  }
}

const resetItem = async (item) => {
  if (item.claimedBy && item.claimedBy !== currentUser.value?.username) {
    alert(`该物品已被 ${item.claimedBy} 认领，无法修改`)
    return
  }
  
  try {
    const response = await stockListApi.updateItem(props.stockList.id, item.id, 0)
    const index = items.value.findIndex(i => i.id === item.id)
    if (index !== -1) {
      items.value[index] = response.data
    }
  } catch (error) {
    console.error('Failed to reset item:', error)
    alert(error.response?.data?.message || '操作失败，请重试')
  }
}

const confirmCompleteAllItems = () => {
  showCompleteAllConfirm.value = true
}

const cancelCompleteAllItems = () => {
  showCompleteAllConfirm.value = false
}

const executeCompleteAllItems = async () => {
  try {
    const response = await stockListApi.completeAllItems(props.stockList.id)
    items.value = response.data.items || []
  } catch (error) {
    console.error('Failed to complete all items:', error)
    alert(error.response?.data?.message || '操作失败，请重试')
  } finally {
    showCompleteAllConfirm.value = false
  }
}

const importFromText = async () => {
  if (!importText.value.trim()) return
  
  try {
    const response = await stockListApi.importText(props.stockList.id, importText.value)
    items.value = response.data.items || []
    importText.value = ''
    showImportModal.value = false
    alert('导入成功！')
  } catch (error) {
    console.error('Failed to import:', error)
    alert('导入失败，请检查格式')
  }
}

const addItem = async () => {
  if (!newItemName.value.trim() || newItemTotal.value <= 0) return
  
  try {
    const response = await stockListApi.addItem(props.stockList.id, newItemName.value.trim(), newItemTotal.value)
    items.value.push(response.data)
    newItemName.value = ''
    newItemTotal.value = 0
    showAddModal.value = false
  } catch (error) {
    console.error('Failed to add item:', error)
    alert('添加失败，请重试')
  }
}

const getProgressColor = (progress) => {
  if (progress >= 100) return 'bg-green-500'
  if (progress >= 50) return 'bg-yellow-500'
  return 'bg-red-500'
}

const isItemEditable = (item) => {
  return item.claimedBy === currentUser.value?.username
}

watch(() => props.stockList.id, (newId) => {
  if (newId) {
    fetchStockListDetail()
    websocket.subscribe(newId, handleWebSocketUpdate)
  }
})

onMounted(() => {
  if (props.stockList.id) {
    fetchStockListDetail()
    websocket.subscribe(props.stockList.id, handleWebSocketUpdate)
  }
})

onUnmounted(() => {
  if (props.stockList.id) {
    websocket.unsubscribe(props.stockList.id)
  }
})
</script>

<template>
  <div class="space-y-6">
    <div class="bg-white/10 rounded-xl p-6">
      <div class="flex justify-between items-center mb-4 flex-wrap gap-4">
        <h2 class="text-2xl font-bold">{{ stockList.name }}</h2>
        <div class="flex gap-3 flex-wrap">
          <button 
            @click="confirmCompleteAllItems"
            class="bg-green-500 hover:bg-green-500/80 px-4 py-2 rounded-lg font-medium transition flex items-center gap-2"
          >
            <span>✅</span>
            一键完成全部
          </button>
          <button 
            @click="showAddModal = true"
            class="bg-minecraft-green hover:bg-minecraft-green/80 px-4 py-2 rounded-lg font-medium transition flex items-center gap-2"
          >
            <span>+</span>
            添加物品
          </button>
          <button 
            @click="showImportModal = true"
            class="bg-blue-500 hover:bg-blue-500/80 px-4 py-2 rounded-lg font-medium transition flex items-center gap-2"
          >
            <span>📥</span>
            导入材料
          </button>
        </div>
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 mb-6">
        <div class="bg-white/10 rounded-lg p-4 text-center">
          <div class="text-3xl font-bold text-minecraft-green">{{ totalItems }}</div>
          <div class="text-sm text-gray-400">物品数量</div>
        </div>
        <div class="bg-white/10 rounded-lg p-4 text-center">
          <div class="text-3xl font-bold text-blue-400">{{ totalCollected }} / {{ totalRequired }}</div>
          <div class="text-sm text-gray-400">已备/总计</div>
        </div>
        <div class="bg-white/10 rounded-lg p-4 text-center">
          <div class="text-3xl font-bold" :class="overallProgress >= 100 ? 'text-green-400' : 'text-yellow-400'">{{ overallProgress }}%</div>
          <div class="text-sm text-gray-400">完成进度</div>
        </div>
      </div>

      <div class="w-full bg-white/10 rounded-full h-3 mb-6">
        <div 
          class="h-3 rounded-full transition-all duration-500"
          :class="getProgressColor(overallProgress)"
          :style="{ width: overallProgress + '%' }"
        ></div>
      </div>
    </div>

    <div v-if="loading" class="text-center py-12">
      <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-minecraft-green mx-auto"></div>
      <p class="mt-4">加载中...</p>
    </div>

    <div v-else-if="items.length === 0" class="bg-white/10 rounded-xl p-12 text-center">
      <span class="text-6xl block mb-4">📦</span>
      <p class="text-gray-400">暂无物品</p>
      <p class="text-gray-500 text-sm mt-2">点击上方按钮导入材料或添加物品</p>
    </div>

    <div v-else class="space-y-3">
      <div 
        v-for="item in items" 
        :key="item.id"
        class="bg-white/10 rounded-xl p-4 border-t border-white/5 hover:bg-white/5 transition"
        :class="{ 'bg-yellow-500/10': item.claimedBy && item.claimedBy !== currentUser?.username }"
      >
        <div class="flex flex-col sm:flex-row sm:items-center gap-4">
          <div class="flex-1 min-w-0">
            <h3 class="text-lg font-semibold truncate">{{ item.itemName }}</h3>
            <div class="flex flex-wrap gap-4 mt-2 text-sm">
              <span class="text-gray-400">
                <span class="text-gray-500">总量:</span> {{ item.total }}
                <span class="text-xs text-gray-600 ml-1">({{ formatMinecraftStorage(item.total) }})</span>
              </span>
              <span class="text-blue-400">
                <span class="text-gray-500">已备:</span> {{ item.collected }}
                <span class="text-xs text-gray-600 ml-1">({{ formatMinecraftStorage(item.collected) }})</span>
              </span>
              <span class="text-yellow-400">
                <span class="text-gray-500">剩余:</span> {{ item.remaining }}
                <span class="text-xs text-gray-600 ml-1">({{ formatMinecraftStorage(item.remaining) }})</span>
              </span>
            </div>
          </div>
          
          <div class="flex items-center gap-3">
            <div class="flex items-center gap-2">
              <span 
                v-if="item.claimedBy"
                class="inline-flex items-center gap-1 px-2 py-1 rounded text-xs"
                :class="item.claimedBy === currentUser?.username ? 'bg-green-500/20 text-green-400' : 'bg-yellow-500/20 text-yellow-400'"
              >
                <span>👤</span>
                {{ item.claimedBy }}
              </span>
              <span v-else class="text-gray-500 text-xs px-2 py-1">未认领</span>
            </div>
            
            <div class="flex gap-2">
              <button 
                v-if="!item.claimedBy"
                @click="claimItem(item)"
                class="bg-blue-500 hover:bg-blue-500/80 px-3 py-1.5 rounded text-xs font-medium transition"
              >
                认领
              </button>
              <button 
                v-else-if="item.claimedBy === currentUser?.username"
                @click="unclaimItem(item)"
                class="bg-gray-500 hover:bg-gray-500/80 px-3 py-1.5 rounded text-xs font-medium transition"
              >
                取消认领
              </button>
              
              <button 
                v-if="item.claimedBy === currentUser?.username && item.collected < item.total"
                @click="completeItem(item)"
                class="bg-green-500 hover:bg-green-500/80 px-3 py-1.5 rounded text-xs font-medium transition"
              >
                完成
              </button>
              <button 
                v-if="item.claimedBy === currentUser?.username && item.collected > 0"
                @click="resetItem(item)"
                class="bg-orange-500 hover:bg-orange-500/80 px-3 py-1.5 rounded text-xs font-medium transition"
              >
                取消
              </button>
              
              <button 
                @click="askDeleteItem(item.id)"
                class="text-red-400 hover:text-red-300 px-3 py-1.5 text-xs font-medium"
              >
                删除
              </button>
            </div>
          </div>
        </div>
        
        <div class="mt-3 pt-3 border-t border-white/5">
          <div class="flex items-center gap-2 mb-3">
            <div class="flex-1 bg-white/10 rounded-full h-2">
              <div 
                class="h-2 rounded-full transition-all duration-300"
                :class="getProgressColor(item.progress)"
                :style="{ width: item.progress + '%' }"
              ></div>
            </div>
            <span class="text-sm text-gray-400 w-8">{{ Math.round(item.progress) }}%</span>
          </div>
          <div class="flex items-center justify-end gap-2 flex-wrap">
            <div class="flex gap-1">
              <button 
                v-if="isItemEditable(item) && item.collected < item.total"
                @click="updateCollected(item, item.collected + 1)"
                class="bg-white/10 hover:bg-white/20 px-2 py-1 rounded text-xs transition"
              >
                +1
              </button>
              <button 
                v-if="isItemEditable(item) && item.collected + 8 <= item.total"
                @click="updateCollected(item, item.collected + 8)"
                class="bg-white/10 hover:bg-white/20 px-2 py-1 rounded text-xs transition"
              >
                +8
              </button>
              <button 
                v-if="isItemEditable(item) && item.collected + 64 <= item.total"
                @click="updateCollected(item, item.collected + 64)"
                class="bg-white/10 hover:bg-white/20 px-2 py-1 rounded text-xs transition"
              >
                +64
              </button>
              <button 
                v-if="isItemEditable(item) && item.collected + 1728 <= item.total"
                @click="updateCollected(item, item.collected + 1728)"
                class="bg-white/10 hover:bg-white/20 px-2 py-1 rounded text-xs transition"
              >
                +1728
              </button>
            </div>
            <input 
              type="number"
              :value="item.collected"
              @input="updateCollected(item, $event.target.value)"
              @change="updateCollected(item, $event.target.value)"
              :min="0"
              :max="item.total"
              :disabled="!isItemEditable(item)"
              class="w-20 bg-white/10 border border-white/20 rounded px-3 py-1.5 text-center focus:outline-none focus:border-minecraft-green text-sm"
              :class="{ 'opacity-50 cursor-not-allowed': !isItemEditable(item) }"
              placeholder="数量"
            />
          </div>
        </div>
      </div>
    </div>

    <div v-if="showImportModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-gray-800 rounded-xl p-6 w-full max-w-2xl max-h-[80vh] flex flex-col">
        <h3 class="text-xl font-semibold mb-4">导入材料列表</h3>
        <p class="text-sm text-gray-400 mb-4">粘贴从投影导出的材料列表txt内容</p>
        <textarea 
          v-model="importText"
          rows="10"
          placeholder="在此粘贴材料列表内容...&#10;&#10;示例格式：&#10;+--------+-------+---------+-----------+&#10;| Item   | Total | Missing | Available |&#10;+--------+-------+---------+-----------+&#10;| 平滑石头台阶 |  1807 |    1807 |         0 |"
          class="flex-1 bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green overflow-auto"
        ></textarea>
        <div class="flex justify-end gap-3 mt-4">
          <button 
            @click="showImportModal = false"
            class="px-4 py-2 rounded-lg bg-white/10 hover:bg-white/20 transition"
          >
            取消
          </button>
          <button 
            @click="importFromText"
            class="px-4 py-2 rounded-lg bg-minecraft-green hover:bg-minecraft-green/80 transition"
          >
            导入
          </button>
        </div>
      </div>
    </div>

    <div v-if="showAddModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-gray-800 rounded-xl p-6 w-full max-w-md">
        <h3 class="text-xl font-semibold mb-4">添加物品</h3>
        <div class="space-y-4">
          <input 
            v-model="newItemName"
            type="text" 
            placeholder="物品名称"
            class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green"
          />
          <input 
            v-model.number="newItemTotal"
            type="number" 
            placeholder="所需数量"
            min="1"
            class="w-full bg-white/10 border border-white/20 rounded-lg px-4 py-3 focus:outline-none focus:border-minecraft-green"
          />
        </div>
        <div class="flex justify-end gap-3 mt-4">
          <button 
            @click="showAddModal = false"
            class="px-4 py-2 rounded-lg bg-white/10 hover:bg-white/20 transition"
          >
            取消
          </button>
          <button 
            @click="addItem"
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
        <p class="text-gray-300 mb-6">确定要删除这个物品吗？此操作无法撤销。</p>
        <div class="flex justify-end gap-3">
          <button 
            @click="cancelDeleteItem"
            class="px-4 py-2 rounded-lg bg-white/10 hover:bg-white/20 transition"
          >
            取消
          </button>
          <button 
            @click="confirmDeleteItem"
            class="px-4 py-2 rounded-lg bg-red-500 hover:bg-red-500/80 transition"
          >
            确认删除
          </button>
        </div>
      </div>
    </div>

    <div v-if="showCompleteAllConfirm" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-gray-800 rounded-xl p-6 w-full max-w-md">
        <h3 class="text-xl font-semibold mb-4">确认一键完成</h3>
        <p class="text-gray-300 mb-6">确定要将所有可编辑物品标记为已完成吗？此操作将把未认领和你认领的物品的已备数量设置为总量。</p>
        <div class="flex justify-end gap-3">
          <button 
            @click="cancelCompleteAllItems"
            class="px-4 py-2 rounded-lg bg-white/10 hover:bg-white/20 transition"
          >
            取消
          </button>
          <button 
            @click="executeCompleteAllItems"
            class="px-4 py-2 rounded-lg bg-green-500 hover:bg-green-500/80 transition"
          >
            确认完成
          </button>
        </div>
      </div>
    </div>
  </div>
</template>