import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { LocaleProvider } from './context/LocaleContext';
import { RecipesProvider } from './context/RecipesContext';
import ProtectedRoute from './components/ProtectedRoute';
import AppLayout from './components/AppLayout';
import Splash from './pages/Splash';
import Login from './pages/Login';
import Register from './pages/Register';
import Home from './pages/Home';
import Search from './pages/Search';
import Favorites from './pages/Favorites';
import Shopping from './pages/Shopping';
import Profile from './pages/Profile';
import RecipeDetail from './pages/RecipeDetail';
import RandomRecipe from './pages/RandomRecipe';

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <LocaleProvider>
          <Routes>
            <Route path="/" element={<Splash />} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route
              path="/app"
              element={
                <ProtectedRoute>
                  <RecipesProvider>
                    <AppLayout />
                  </RecipesProvider>
                </ProtectedRoute>
              }
            >
              <Route index element={<Home />} />
              <Route path="search" element={<Search />} />
              <Route path="favorites" element={<Favorites />} />
              <Route path="shopping" element={<Shopping />} />
              <Route path="profile" element={<Profile />} />
              <Route path="random" element={<RandomRecipe />} />
              <Route path="recipe/:id" element={<RecipeDetail />} />
            </Route>
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </LocaleProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}
