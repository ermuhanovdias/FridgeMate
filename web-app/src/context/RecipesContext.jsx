import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import {
  getDailyRecipe,
  getPopularHomeRecipes,
  subscribeRecipes,
} from '../services/recipeService';

const RecipesContext = createContext(null);

export function RecipesProvider({ children }) {
  const [allRecipes, setAllRecipes] = useState([]);
  const [popularRecipes, setPopularRecipes] = useState([]);
  const [dailyRecipe, setDailyRecipe] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadPopular = useCallback(async (recipes) => {
    if (!recipes.length) {
      setPopularRecipes([]);
      return;
    }
    const popular = await getPopularHomeRecipes(recipes);
    setPopularRecipes(popular);
  }, []);

  useEffect(() => {
    const unsubAll = subscribeRecipes((recipes) => {
      setAllRecipes(recipes);
      setLoading(false);
      loadPopular(recipes);
    });
    getDailyRecipe().then(setDailyRecipe);
    return unsubAll;
  }, [loadPopular]);

  const value = useMemo(
    () => ({
      allRecipes,
      popularRecipes,
      dailyRecipe,
      loading,
      refreshDaily: () => getDailyRecipe().then(setDailyRecipe),
      refreshPopular: () => loadPopular(allRecipes),
    }),
    [allRecipes, popularRecipes, dailyRecipe, loading, loadPopular]
  );

  return <RecipesContext.Provider value={value}>{children}</RecipesContext.Provider>;
}

export function useRecipes() {
  const ctx = useContext(RecipesContext);
  if (!ctx) throw new Error('useRecipes must be used within RecipesProvider');
  return ctx;
}
