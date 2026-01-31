import React from 'react';
import { Link } from 'react-router-dom';
import { 
  Typography, Paper, Box, Grid, Card, CardContent, Button,
  Container, Stack
} from '@mui/material';
import RestaurantMenuIcon from '@mui/icons-material/RestaurantMenu';
import KitchenIcon from '@mui/icons-material/Kitchen';
import CalendarTodayIcon from '@mui/icons-material/CalendarToday';
import AddCircleOutlineIcon from '@mui/icons-material/AddCircleOutline';

function Home() {
  return (
    <Box>
      {/* Hero Section */}
      <Paper 
        elevation={0}
        sx={{ 
          p: 6, 
          mb: 6, 
          background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
          color: 'white',
          borderRadius: 4,
          textAlign: 'center',
        }}
      >
        <Typography variant="h3" gutterBottom sx={{ fontWeight: 800 }}>
          Welcome to RecipeHub 🍳
        </Typography>
        <Typography variant="h6" sx={{ mb: 3, opacity: 0.9 }}>
          Organize your recipes, manage ingredients, and plan your meals effortlessly!
        </Typography>
        <Stack direction="row" spacing={2} justifyContent="center">
          <Button 
            variant="contained" 
            size="large"
            component={Link}
            to="/recipes"
            sx={{ 
              backgroundColor: 'white',
              color: '#667eea',
              '&:hover': { backgroundColor: 'rgba(255,255,255,0.9)' }
            }}
          >
            Browse Recipes
          </Button>
          <Button 
            variant="outlined" 
            size="large"
            component={Link}
            to="/recipes/create"
            sx={{ 
              borderColor: 'white',
              color: 'white',
              '&:hover': { 
                borderColor: 'white',
                backgroundColor: 'rgba(255,255,255,0.1)'
              }
            }}
          >
            Create Recipe
          </Button>
        </Stack>
      </Paper>

      {/* Feature Cards */}
      <Grid container spacing={4}>
        <Grid item xs={12} md={4}>
          <Card 
            sx={{ 
              height: '100%',
              background: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
              color: 'white',
            }}
          >
            <CardContent sx={{ textAlign: 'center', p: 4 }}>
              <RestaurantMenuIcon sx={{ fontSize: 80, mb: 2, opacity: 0.9 }} />
              <Typography variant="h5" gutterBottom fontWeight={700}>
                Recipe Library
              </Typography>
              <Typography variant="body1" sx={{ opacity: 0.9, mb: 3 }}>
                Create, browse, and manage your favorite recipes with difficulty levels and cooking times
              </Typography>
              <Button 
                variant="contained" 
                component={Link}
                to="/recipes"
                sx={{ 
                  backgroundColor: 'white',
                  color: '#f5576c',
                  '&:hover': { backgroundColor: 'rgba(255,255,255,0.9)' }
                }}
              >
                View Recipes
              </Button>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={4}>
          <Card 
            sx={{ 
              height: '100%',
              background: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
              color: 'white',
            }}
          >
            <CardContent sx={{ textAlign: 'center', p: 4 }}>
              <KitchenIcon sx={{ fontSize: 80, mb: 2, opacity: 0.9 }} />
              <Typography variant="h5" gutterBottom fontWeight={700}>
                Smart Ingredients
              </Typography>
              <Typography variant="body1" sx={{ opacity: 0.9, mb: 3 }}>
                Maintain a master list of ingredients sorted alphabetically for quick and easy access
              </Typography>
              <Button 
                variant="contained"
                component={Link}
                to="/ingredients"
                sx={{ 
                  backgroundColor: 'white',
                  color: '#00f2fe',
                  '&:hover': { backgroundColor: 'rgba(255,255,255,0.9)' }
                }}
              >
                Manage Ingredients
              </Button>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={4}>
          <Card 
            sx={{ 
              height: '100%',
              background: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
              color: 'white',
            }}
          >
            <CardContent sx={{ textAlign: 'center', p: 4 }}>
              <CalendarTodayIcon sx={{ fontSize: 80, mb: 2, opacity: 0.9 }} />
              <Typography variant="h5" gutterBottom fontWeight={700}>
                Meal Planning
              </Typography>
              <Typography variant="body1" sx={{ opacity: 0.9, mb: 3 }}>
                Plan your weekly meals and generate shopping lists automatically (coming soon!)
              </Typography>
              <Button 
                variant="contained"
                disabled
                sx={{ 
                  backgroundColor: 'white',
                  color: '#38f9d7',
                  '&:hover': { backgroundColor: 'rgba(255,255,255,0.9)' }
                }}
              >
                Coming Soon
              </Button>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* Quick Actions */}
      <Paper sx={{ p: 4, mt: 6, background: 'linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%)' }}>
        <Typography variant="h5" gutterBottom fontWeight={700} textAlign="center">
          Quick Actions
        </Typography>
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} justifyContent="center" sx={{ mt: 3 }}>
          <Button 
            variant="contained" 
            size="large"
            component={Link}
            to="/recipes/create"
            startIcon={<AddCircleOutlineIcon />}
            sx={{ 
              background: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
              boxShadow: 3,
            }}
          >
            Add New Recipe
          </Button>
          <Button 
            variant="contained" 
            size="large"
            component={Link}
            to="/ingredients"
            startIcon={<KitchenIcon />}
            sx={{ 
              background: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
              boxShadow: 3,
            }}
          >
            Add Ingredient
          </Button>
        </Stack>
      </Paper>
    </Box>
  );
}

export default Home;