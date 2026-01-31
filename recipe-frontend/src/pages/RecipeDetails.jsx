import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Typography, Paper, Box, Chip, Divider, List, ListItem, ListItemText, Button
} from '@mui/material';
import { recipeAPI } from '../services/api';

function RecipeDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [recipe, setRecipe] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchRecipe();
  }, [id]);

  const fetchRecipe = async () => {
    try {
      const response = await recipeAPI.getById(id);
      setRecipe(response.data);
      setLoading(false);
    } catch (error) {
      console.error('Error fetching recipe:', error);
      setLoading(false);
    }
  };

  if (loading) return <Typography>Loading...</Typography>;
  if (!recipe) return <Typography>Recipe not found</Typography>;

  return (
    <Paper sx={{ p: 4 }}>
      <Button onClick={() => navigate('/recipes')} sx={{ mb: 2 }}>
        ← Back to Recipes
      </Button>

      <Typography variant="h3" gutterBottom>
        {recipe.name}
      </Typography>

      <Chip label={recipe.difficulty} color="primary" sx={{ mb: 2 }} />

      <Typography variant="body1" paragraph>
        {recipe.description}
      </Typography>

      <Box sx={{ display: 'flex', gap: 3, mb: 3 }}>
        <Typography><strong>Prep Time:</strong> {recipe.prepTime} min</Typography>
        <Typography><strong>Cook Time:</strong> {recipe.cookTime} min</Typography>
        <Typography><strong>Servings:</strong> {recipe.servings}</Typography>
      </Box>

      <Divider sx={{ my: 3 }} />

      <Typography variant="h5" gutterBottom>Ingredients</Typography>
      {recipe.recipeIngredients && recipe.recipeIngredients.length > 0 ? (
        <List>
          {recipe.recipeIngredients.map((ri) => (
            <ListItem key={ri.id}>
              <ListItemText
                primary={`${ri.quantity} ${ri.unit || ri.ingredient.unitOfMeasure} - ${ri.ingredient.name}`}
              />
            </ListItem>
          ))}
        </List>
      ) : (
        <Typography color="text.secondary">No ingredients added yet</Typography>
      )}

      <Divider sx={{ my: 3 }} />

      <Typography variant="h5" gutterBottom>Instructions</Typography>
      <Typography style={{ whiteSpace: 'pre-line' }}>
        {recipe.instructions || 'No instructions provided'}
      </Typography>
    </Paper>
  );
}

export default RecipeDetail;