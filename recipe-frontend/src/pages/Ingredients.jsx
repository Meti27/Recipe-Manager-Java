import React, { useState, useEffect } from 'react';
import {
  Typography, Grid, Card, CardContent, CardActions, Button,
  TextField, Dialog, DialogTitle, DialogContent, DialogActions, Box
} from '@mui/material';
import { ingredientAPI } from '../services/api';

function Ingredients() {
  const [ingredients, setIngredients] = useState([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [openDialog, setOpenDialog] = useState(false);
  const [newIngredient, setNewIngredient] = useState({
    name: '',
    category: '',
    unitOfMeasure: ''
  });

  useEffect(() => {
    fetchIngredients();
  }, []);

  const fetchIngredients = async () => {
    try {
      const response = await ingredientAPI.getAll();
      setIngredients(response.data);
      console.log('Ingredients are sorted alphabetically:', response.data);
    } catch (error) {
      console.error('Error fetching ingredients:', error);
    }
  };

  const handleSearch = async () => {
    if (searchTerm.trim()) {
      try {
        const response = await ingredientAPI.search(searchTerm);
        setIngredients(response.data);
      } catch (error) {
        console.error('Error searching:', error);
      }
    } else {
      fetchIngredients();
    }
  };

  const handleCreate = async () => {
    try {
      await ingredientAPI.create(newIngredient);
      setOpenDialog(false);
      setNewIngredient({ name: '', category: '', unitOfMeasure: '' });
      fetchIngredients(); // Refresh list
    } catch (error) {
      console.error('Error creating ingredient:', error);
      alert('Error: ' + (error.response?.data?.message || 'Failed to create ingredient'));
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Delete this ingredient?')) {
      try {
        await ingredientAPI.delete(id);
        fetchIngredients();
      } catch (error) {
        console.error('Error deleting:', error);
        alert('Cannot delete - ingredient is used in recipes');
      }
    }
  };

  return (
    <Box>
      <Typography variant="h4" gutterBottom>
        Ingredients (Sorted A-Z with Comparable!)
      </Typography>

      <Box sx={{ mb: 3, display: 'flex', gap: 2 }}>
        <TextField
          label="Search ingredients"
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
          sx={{ flexGrow: 1 }}
        />
        <Button variant="contained" onClick={handleSearch}>
          Search
        </Button>
        <Button variant="contained" color="success" onClick={() => setOpenDialog(true)}>
          Add Ingredient
        </Button>
      </Box>

      <Grid container spacing={2}>
        {ingredients.map((ingredient) => (
          <Grid item xs={12} sm={6} md={4} key={ingredient.id}>
            <Card>
              <CardContent>
                <Typography variant="h6">{ingredient.name}</Typography>
                <Typography color="text.secondary">
                  Category: {ingredient.category || 'N/A'}
                </Typography>
                <Typography variant="caption">
                  Unit: {ingredient.unitOfMeasure || 'N/A'}
                </Typography>
              </CardContent>
              <CardActions>
                <Button size="small" color="error" onClick={() => handleDelete(ingredient.id)}>
                  Delete
                </Button>
              </CardActions>
            </Card>
          </Grid>
        ))}
      </Grid>

      {/* Create Dialog */}
      <Dialog open={openDialog} onClose={() => setOpenDialog(false)}>
        <DialogTitle>Add New Ingredient</DialogTitle>
        <DialogContent>
          <TextField
            autoFocus
            margin="dense"
            label="Name"
            fullWidth
            value={newIngredient.name}
            onChange={(e) => setNewIngredient({ ...newIngredient, name: e.target.value })}
          />
          <TextField
            margin="dense"
            label="Category"
            fullWidth
            value={newIngredient.category}
            onChange={(e) => setNewIngredient({ ...newIngredient, category: e.target.value })}
          />
          <TextField
            margin="dense"
            label="Unit of Measure"
            fullWidth
            value={newIngredient.unitOfMeasure}
            onChange={(e) => setNewIngredient({ ...newIngredient, unitOfMeasure: e.target.value })}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpenDialog(false)}>Cancel</Button>
          <Button onClick={handleCreate} variant="contained">Create</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}

export default Ingredients;