class WebSocketService {
  constructor() {
    this.ws = null
    this.subscriptions = new Map()
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 10
    this.onlineUsersCallback = null
    this.connected = false
  }

  connect(callback) {
    if (this.connected) {
      console.log('WebSocket already connected')
      return
    }
    
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const wsUrl = `${protocol}//${window.location.host}/ws`
    
    this.ws = new WebSocket(wsUrl)
    
    this.ws.onopen = () => {
      console.log('WebSocket connected')
      this.reconnectAttempts = 0
      this.connected = true
      
      const user = localStorage.getItem('user')
      if (user) {
        try {
          const parsedUser = JSON.parse(user)
          this.ws.send(JSON.stringify({ type: 'identify', username: parsedUser.username }))
        } catch (e) {
          console.error('Failed to send username:', e)
        }
      }
      
      if (callback) callback()
    }
    
    this.ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        
        if (data.type === 'onlineUsers') {
          if (this.onlineUsersCallback) {
            this.onlineUsersCallback(data.users)
          }
        } else if (data.stockListId !== undefined) {
          const topic = `/topic/stockList/${data.stockListId}`
          const handler = this.subscriptions.get(topic)
          if (handler) {
            handler(data)
          }
        }
      } catch (e) {
        console.error('WebSocket message parse error:', e)
      }
    }
    
    this.ws.onerror = (error) => {
      console.error('WebSocket error:', error)
    }
    
    this.ws.onclose = () => {
      console.log('WebSocket disconnected')
      this.connected = false
      
      if (this.reconnectAttempts < this.maxReconnectAttempts) {
        this.reconnectAttempts++
        const delay = Math.min(5000, 1000 * this.reconnectAttempts)
        console.log(`Reconnecting in ${delay}ms... (attempt ${this.reconnectAttempts}/${this.maxReconnectAttempts})`)
        setTimeout(() => this.connect(callback), delay)
      } else {
        console.log('Max reconnect attempts reached, stopping')
      }
    }
  }

  subscribe(stockListId, handler) {
    const topic = `/topic/stockList/${stockListId}`
    this.subscriptions.set(topic, handler)
    console.log(`Subscribed to ${topic}`)
  }

  unsubscribe(stockListId) {
    const topic = `/topic/stockList/${stockListId}`
    this.subscriptions.delete(topic)
    console.log(`Unsubscribed from ${topic}`)
  }

  setOnlineUsersCallback(callback) {
    this.onlineUsersCallback = callback
  }

  disconnect() {
    this.maxReconnectAttempts = 0
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
    this.subscriptions.clear()
    this.onlineUsersCallback = null
    this.connected = false
    console.log('WebSocket disconnected')
  }
}

export default new WebSocketService()