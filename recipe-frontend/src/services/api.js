import axios from 'axios';

// WHY: Central API configuration - change URL once, affects everywhere
const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});
const fetchUsers = async () => {
  try {
    const response = await userAPI.getAll();
    setUsers(response.data);
    
    // ADD THIS CHECK:
    if (response.data.length === 0) {
      alert('Please create a user first!');
    } else {
      setFormData({ ...formData, user: { id: response.data[0].id } });
    }
  } catch (error) {
    console.error('Error fetching users:', error);
  }
};

// ==================== USER API ====================
export const userAPI = {
  getAll: () => api.get('/users'),
  getById: (id) => api.get(`/users/${id}`),
  create: (userData) => api.post('/users', userData),
  update: (id, userData) => api.put(`/users/${id}`, userData),
  delete: (id) => api.delete(`/users/${id}`),
};

// ==================== INGREDIENT API ====================
export const ingredientAPI = {
  getAll: () => api.get('/ingredients'),
  getById: (id) => api.get(`/ingredients/${id}`),
  search: (keyword) => api.get(`/ingredients/search?keyword=${keyword}`),
  getByCategory: (category) => api.get(`/ingredients/category/${category}`),
  create: (ingredientData) => api.post('/ingredients', ingredientData),
  update: (id, ingredientData) => api.put(`/ingredients/${id}`, ingredientData),
  delete: (id) => api.delete(`/ingredients/${id}`),
};

// ==================== RECIPE API ====================
export const recipeAPI = {
  getAll: () => api.get('/recipes'),
  getById: (id) => api.get(`/recipes/${id}`),
  getByUserId: (userId) => api.get(`/recipes/user/${userId}`),
  search: (keyword) => api.get(`/recipes/search?keyword=${keyword}`),
  getByDifficulty: (difficulty) => api.get(`/recipes/difficulty/${difficulty}`),
  create: (recipeData) => api.post('/recipes', recipeData),
  update: (id, recipeData) => api.put(`/recipes/${id}`, recipeData),
  delete: (id) => api.delete(`/recipes/${id}`),
  addIngredient: (recipeId, ingredientData) => 
    api.post(`/recipes/${recipeId}/ingredients`, ingredientData),
};

export default api;
