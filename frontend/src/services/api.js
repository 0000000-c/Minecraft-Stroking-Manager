import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    
    const user = localStorage.getItem('user')
    if (user) {
      try {
        const parsedUser = JSON.parse(user)
        config.headers['X-Username'] = parsedUser.username
      } catch (e) {
        console.error('Failed to parse user:', e)
      }
    }
    
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  (response) => {
    return response
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.reload()
    }
    return Promise.reject(error)
  }
)

export const authApi = {
  login: (username, password) => api.post('/auth/login', { username, password }),
  register: (data) => api.post('/auth/register', data),
  getAllUsers: () => api.get('/auth/users'),
  deleteUser: (username) => api.delete(`/auth/users/${username}`),
  changePassword: (oldPassword, newPassword) => api.post('/auth/change-password', { oldPassword, newPassword }),
  adminRegister: (data) => api.post('/auth/admin/register', data)
}

export const stockListApi = {
  getAll: () => api.get('/stockLists'),
  getById: (id) => api.get(`/stockLists/${id}`),
  create: (name) => api.post('/stockLists', { name }),
  delete: (id) => api.delete(`/stockLists/${id}`),
  updateItem: (stockListId, itemId, collected) => 
    api.put(`/stockLists/${stockListId}/items/${itemId}`, { collected }),
  deleteItem: (stockListId, itemId) => 
    api.delete(`/stockLists/${stockListId}/items/${itemId}`),
  importText: (stockListId, textContent) => 
    api.post(`/stockLists/${stockListId}/import`, { stockListId, textContent }),
  addItem: (stockListId, itemName, total) => 
    api.post(`/stockLists/${stockListId}/items`, { itemName, total }),
  claimItem: (stockListId, itemId) => 
    api.post(`/stockLists/${stockListId}/items/${itemId}/claim`),
  unclaimItem: (stockListId, itemId) => 
    api.post(`/stockLists/${stockListId}/items/${itemId}/unclaim`),
  completeAllItems: (stockListId) => 
    api.post(`/stockLists/${stockListId}/complete-all`)
}

export default api