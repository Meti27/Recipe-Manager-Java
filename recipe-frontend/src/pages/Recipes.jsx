import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import {
  Typography, Grid, Card, CardContent, CardActions, Button,
  TextField, Select, MenuItem, FormControl, InputLabel, Chip, Box,
  Paper, Stack, CircularProgress, InputAdornment
} from '@mui/material';
import SearchIcon from '@mui/icons-material/Search';
import FilterListIcon from '@mui/icons-material/FilterList';
import AccessTimeIcon from '@mui/icons-material/AccessTime';
import PeopleIcon from '@mui/icons-material/People';
import DeleteIcon from '@mui/icons-material/Delete';
import VisibilityIcon from '@mui/icons-material/Visibility';
import { recipeAPI } from '../services/api';

function Recipes() {
  const [recipes, setRecipes] = useState([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [difficultyFilter, setDifficultyFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchRecipes();
  }, []);

  const fetchRecipes = async () => {
    try {
      const response = await recipeAPI.getAll();
      setRecipes(response.data);
      setLoading(false);
    } catch (error) {
      console.error('Error fetching recipes:', error);
      setLoading(false);
    }
  };

  const handleSearch = async () => {
    if (searchTerm.trim()) {
      try {
        const response = await recipeAPI.search(searchTerm);
        setRecipes(response.data);
      } catch (error) {
        console.error('Error searching recipes:', error);
      }
    } else {
      fetchRecipes();
    }
  };

  const handleDifficultyFilter = async (difficulty) => {
    setDifficultyFilter(difficulty);
    if (difficulty === 'ALL') {
      fetchRecipes();
    } else {
      try {
        const response = await recipeAPI.getByDifficulty(difficulty);
        setRecipes(response.data);
      } catch (error) {
        console.error('Error filtering recipes:', error);
      }
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this recipe?')) {
      try {
        await recipeAPI.delete(id);
        fetchRecipes();
      } catch (error) {
        console.error('Error deleting recipe:', error);
        alert('Error deleting recipe.');
      }
    }
  };

  const getDifficultyColor = (difficulty) => {
    switch (difficulty) {
      case 'EASY': return 'success';
      case 'MEDIUM': return 'warning';
      case 'HARD': return 'error';
      default: return 'default';
    }
  };

  if (loading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '60vh' }}>
        <CircularProgress size={60} />
      </Box>
    );
  }

  return (
    <Box>
      {/* Header */}
      <Paper 
        elevation={0}
        sx={{ 
          p: 4, 
          mb: 4,
          background: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
          color: 'white',
          borderRadius: 3,
        }}
      >
        <Typography variant="h4" gutterBottom fontWeight={700}>
          🍽️ Recipe Collection
        </Typography>
        <Typography variant="body1" sx={{ opacity: 0.9 }}>
          Browse and manage your delicious recipes (sorted alphabetically)
        </Typography>
      </Paper>

      {/* Search and Filter Bar */}
      <Paper sx={{ p: 3, mb: 4, borderRadius: 3 }}>
        <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} alignItems="center">
          <TextField
            label="Search recipes"
            variant="outlined"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
            sx={{ flexGrow: 1 }}
            InputProps={{
              startAdornment: (
                <InputAdornment position="start">
                  <SearchIcon />
                </InputAdornment>
              ),
            }}
          />
          <Button 
            variant="contained" 
            onClick={handleSearch}
            size="large"
            startIcon={<SearchIcon />}
          >
            Search
          </Button>
          <FormControl sx={{ minWidth: 180 }}>
            <InputLabel>
              <FilterListIcon sx={{ mr: 1, verticalAlign: 'middle' }} />
              Difficulty
            </InputLabel>
            <Select
              value={difficultyFilter}
              label="Difficulty"
              onChange={(e) => handleDifficultyFilter(e.target.value)}
            >
              <MenuItem value="ALL">All Levels</MenuItem>
              <MenuItem value="EASY">🟢 Easy</MenuItem>
              <MenuItem value="MEDIUM">🟡 Medium</MenuItem>
              <MenuItem value="HARD">🔴 Hard</MenuItem>
            </Select>
          </FormControl>
        </Stack>
      </Paper>

      {/* Recipe Grid */}
      {recipes.length === 0 ? (
        <Paper sx={{ p: 6, textAlign: 'center', borderRadius: 3 }}>
          <Typography variant="h6" color="text.secondary" gutterBottom>
            No recipes found
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
            Start by creating your first recipe!
          </Typography>
          <Button 
            variant="contained" 
            component={Link} 
            to="/recipes/create"
            size="large"
          >
            Create Recipe
          </Button>
        </Paper>
      ) : (
        <Grid container spacing={3}>
          {recipes.map((recipe) => (
            <Grid item xs={12} sm={6} md={4} key={recipe.id}>
              <Card 
                sx={{ 
                  height: '100%',
                  display: 'flex',
                  flexDirection: 'column',
                  position: 'relative',
                  overflow: 'visible',
                }}
              >
                {/* Difficulty Badge */}
                <Chip
                  label={recipe.difficulty}
                  color={getDifficultyColor(recipe.difficulty)}
                  size="small"
                  sx={{ 
                    position: 'absolute',
                    top: 16,
                    right: 16,
                    fontWeight: 600,
                    zIndex: 1,
                  }}
                />

                <CardContent sx={{ flexGrow: 1, pt: 3 }}>
                  <Typography variant="h6" gutterBottom fontWeight={700} sx={{ pr: 8 }}>
                    {recipe.name}
                  </Typography>
                  <Typography 
                    variant="body2" 
                    color="text.secondary" 
                    sx={{ 
                      mb: 2,
                      display: '-webkit-box',
                      WebkitLineClamp: 2,
                      WebkitBoxOrient: 'vertical',
                      overflow: 'hidden',
                    }}
                  >
                    {recipe.description || 'No description available'}
                  </Typography>
                  
                  <Stack direction="row" spacing={2} sx={{ mt: 2 }}>
                    <Chip 
                      icon={<AccessTimeIcon />}
                      label={`${(recipe.prepTime || 0) + (recipe.cookTime || 0)} min`}
                      size="small"
                      variant="outlined"
                    />
                    <Chip 
                      icon={<PeopleIcon />}
                      label={`${recipe.servings} servings`}
                      size="small"
                      variant="outlined"
                    />
                  </Stack>
                </CardContent>

                <CardActions sx={{ p: 2, pt: 0 }}>
                  <Button
                    size="small"
                    component={Link}
                    to={`/recipes/${recipe.id}`}
                    startIcon={<VisibilityIcon />}
                    variant="contained"
                    fullWidth
                  >
                    View
                  </Button>
                  <Button
                    size="small"
                    color="error"
                    onClick={() => handleDelete(recipe.id)}
                    startIcon={<DeleteIcon />}
                    variant="outlined"
                  >
                    Delete
                  </Button>
                </CardActions>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}
    </Box>
  );
}

export default Recipes;