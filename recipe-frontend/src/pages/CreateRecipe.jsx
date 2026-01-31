import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Typography, Paper, TextField, Button, Select, MenuItem,
  FormControl, InputLabel, Box, Alert  // Make sure Alert is imported
} from '@mui/material';
import { recipeAPI, userAPI } from '../services/api';

function CreateRecipe() {
  const navigate = useNavigate();
  const [users, setUsers] = useState([]);
  const [error, setError] = useState('');  // ADD THIS LINE
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    prepTime: 10,
    cookTime: 15,
    servings: 2,
    difficulty: 'MEDIUM',
    instructions: '',
    user: { id: null }
  });

  useEffect(() => {
    fetchUsers();
  }, []);

  const fetchUsers = async () => {
    try {
      const response = await userAPI.getAll();
      console.log('Users fetched:', response.data);
      setUsers(response.data);
      
      if (response.data.length === 0) {
        setError('Please create a user first!');
      } else {
        setFormData(prev => ({ 
          ...prev, 
          user: { id: response.data[0].id } 
        }));
      }
    } catch (error) {
      console.error('Error fetching users:', error);
      setError('Failed to load users');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');  // Clear previous errors
    
    // Validate user is selected
    if (!formData.user.id) {
      setError('Please select a user');
      return;
    }
    
    // Ensure numbers are actually numbers
    const requestData = {
      name: formData.name,
      description: formData.description,
      prepTime: parseInt(formData.prepTime) || 0,
      cookTime: parseInt(formData.cookTime) || 0,
      servings: parseInt(formData.servings) || 1,
      difficulty: formData.difficulty,
      instructions: formData.instructions,
      user: { 
        id: parseInt(formData.user.id)
      }
    };
    
    console.log('Submitting recipe:', requestData);
    
    try {
      const response = await recipeAPI.create(requestData);
      console.log('Recipe created:', response.data);
      alert('Recipe created successfully!');
      navigate(`/recipes/${response.data.id}`);
    } catch (error) {
      console.error('Error creating recipe:', error);
      console.error('Error response:', error.response?.data);
      setError(error.response?.data || 'Failed to create recipe');
    }
  };

  return (
    <Paper sx={{ p: 4, maxWidth: 600, mx: 'auto' }}>
      <Typography variant="h4" gutterBottom>
        Create New Recipe
      </Typography>

      {/* Error Alert */}
      {error && (
        <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError('')}>
          {error}
        </Alert>
      )}

      {/* Warning if no users */}
      {users.length === 0 && !error && (
        <Alert severity="warning" sx={{ mb: 2 }}>
          No users found. Please create a user first!
        </Alert>
      )}

      <Box component="form" onSubmit={handleSubmit}>
        <TextField
          fullWidth
          required
          label="Recipe Name"
          value={formData.name}
          onChange={(e) => setFormData({ ...formData, name: e.target.value })}
          margin="normal"
        />

        <TextField
          fullWidth
          multiline
          rows={3}
          label="Description"
          value={formData.description}
          onChange={(e) => setFormData({ ...formData, description: e.target.value })}
          margin="normal"
        />

        <Box sx={{ display: 'flex', gap: 2 }}>
          <TextField
            type="number"
            label="Prep Time (min)"
            value={formData.prepTime}
            onChange={(e) => setFormData({ ...formData, prepTime: e.target.value })}
            margin="normal"
            InputProps={{ inputProps: { min: 0 } }}
          />
          <TextField
            type="number"
            label="Cook Time (min)"
            value={formData.cookTime}
            onChange={(e) => setFormData({ ...formData, cookTime: e.target.value })}
            margin="normal"
            InputProps={{ inputProps: { min: 0 } }}
          />
          <TextField
            type="number"
            label="Servings"
            value={formData.servings}
            onChange={(e) => setFormData({ ...formData, servings: e.target.value })}
            margin="normal"
            InputProps={{ inputProps: { min: 1 } }}
          />
        </Box>

        <FormControl fullWidth margin="normal" required>
          <InputLabel>Difficulty</InputLabel>
          <Select
            value={formData.difficulty}
            label="Difficulty"
            onChange={(e) => setFormData({ ...formData, difficulty: e.target.value })}
          >
            <MenuItem value="EASY">Easy</MenuItem>
            <MenuItem value="MEDIUM">Medium</MenuItem>
            <MenuItem value="HARD">Hard</MenuItem>
          </Select>
        </FormControl>

        <FormControl fullWidth margin="normal" required>
          <InputLabel>User</InputLabel>
          <Select
            value={formData.user.id || ''}
            label="User"
            onChange={(e) => setFormData({ ...formData, user: { id: e.target.value } })}
          >
            {users.map((user) => (
              <MenuItem key={user.id} value={user.id}>
                {user.username} ({user.email})
              </MenuItem>
            ))}
          </Select>
        </FormControl>

        <TextField
          fullWidth
          multiline
          rows={6}
          label="Instructions"
          value={formData.instructions}
          onChange={(e) => setFormData({ ...formData, instructions: e.target.value })}
          margin="normal"
        />

        <Box sx={{ mt: 3, display: 'flex', gap: 2 }}>
          <Button 
            type="submit" 
            variant="contained" 
            fullWidth
            disabled={users.length === 0}
          >
            Create Recipe
          </Button>
          <Button variant="outlined" fullWidth onClick={() => navigate('/recipes')}>
            Cancel
          </Button>
        </Box>
      </Box>
    </Paper>
  );
}

export default CreateRecipe;