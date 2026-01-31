import React from 'react';
import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import { ThemeProvider } from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';
import { AppBar, Toolbar, Typography, Button, Container, Box } from '@mui/material';
import RestaurantIcon from '@mui/icons-material/Restaurant';
import theme from './theme';

import Home from './pages/Home';
import Recipes from './pages/Recipes';
import Ingredients from './pages/Ingredients';
import RecipeDetail from './pages/RecipeDetails';
import CreateRecipe from './pages/CreateRecipe';

function App() {
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <Router>
        <Box sx={{ minHeight: '100vh', backgroundColor: 'background.default' }}>
          {/* Beautiful Navbar */}
          <AppBar 
            position="sticky" 
            elevation={2}
            sx={{ 
              background: 'linear-gradient(135deg, #FF6B6B 0%, #FF8E8E 100%)',
              backdropFilter: 'blur(10px)',
            }}
          >
            <Toolbar sx={{ py: 1 }}>
              <RestaurantIcon sx={{ mr: 2, fontSize: 32 }} />
              <Typography 
                variant="h5" 
                component={Link} 
                to="/" 
                sx={{ 
                  flexGrow: 1, 
                  fontWeight: 700,
                  textDecoration: 'none',
                  color: 'inherit',
                  letterSpacing: 1,
                }}
              >
                RecipeHub
              </Typography>
              <Button 
                color="inherit" 
                component={Link} 
                to="/"
                sx={{ mx: 1, '&:hover': { backgroundColor: 'rgba(255,255,255,0.1)' } }}
              >
                Home
              </Button>
              <Button 
                color="inherit" 
                component={Link} 
                to="/recipes"
                sx={{ mx: 1, '&:hover': { backgroundColor: 'rgba(255,255,255,0.1)' } }}
              >
                Recipes
              </Button>
              <Button 
                color="inherit" 
                component={Link} 
                to="/ingredients"
                sx={{ mx: 1, '&:hover': { backgroundColor: 'rgba(255,255,255,0.1)' } }}
              >
                Ingredients
              </Button>
              <Button 
                variant="contained"
                component={Link} 
                to="/recipes/create"
                sx={{ 
                  ml: 2,
                  backgroundColor: 'white',
                  color: 'primary.main',
                  '&:hover': { 
                    backgroundColor: 'rgba(255,255,255,0.9)',
                  }
                }}
              >
                + Create Recipe
              </Button>
            </Toolbar>
          </AppBar>

          {/* Main Content */}
          <Container maxWidth="lg" sx={{ mt: 4, mb: 8 }}>
            <Routes>
              <Route path="/" element={<Home />} />
              <Route path="/recipes" element={<Recipes />} />
              <Route path="/recipes/:id" element={<RecipeDetail />} />
              <Route path="/recipes/create" element={<CreateRecipe />} />
              <Route path="/ingredients" element={<Ingredients />} />
            </Routes>
          </Container>

          {/* Footer */}
          <Box 
            component="footer" 
            sx={{ 
              py: 3, 
              px: 2, 
              mt: 'auto',
              backgroundColor: '#2C3E50',
              color: 'white',
              textAlign: 'center',
            }}
          >
            <Typography variant="body2">
              RecipeHub © 2025 - Your Culinary Companion
            </Typography>
          </Box>
        </Box>
      </Router>
    </ThemeProvider>
  );
}

export default App;