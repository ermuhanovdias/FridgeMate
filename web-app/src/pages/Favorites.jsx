import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Heart } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLocale } from '../context/LocaleContext';
import { subscribeFavorites } from '../services/favoriteService';
import { getRecipeById } from '../services/recipeService';
import RecipeCard from '../components/RecipeCard';

export default function Favorites() {
  const navigate = useNavigate();
  const { userId } = useAuth();
  const { strings: s, languageCode } = useLocale();
  const [recipes, setRecipes] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!userId) return;
    return subscribeFavorites(userId, async (favorites) => {
      setLoading(true);
      const loaded = await Promise.all(
        favorites.map(async (fav) => getRecipeById(fav.recipeId))
      );
      setRecipes(loaded.filter(Boolean));
      setLoading(false);
    });
  }, [userId]);

  // Re-render cards when language changes (RecipeCard localizes internally)
  void languageCode;

  return (
    <div className="page-content">
      <div className="site-container">
        <div className="page-header-block">
          <h1 className="page-title">{s.favoritesTitle}</h1>
          <p className="page-subtitle">{s.favoritesEmptyHint}</p>
        </div>

        {loading ? (
          <div className="page-loading"><div className="spinner" /></div>
        ) : recipes.length === 0 ? (
          <div className="empty-state">
            <Heart size={56} strokeWidth={1.5} />
            <h2>{s.favoritesEmptyTitle}</h2>
            <p>{s.favoritesEmptyHint}</p>
          </div>
        ) : (
          <div className="recipe-grid">
            {recipes.map((r) => (
              <RecipeCard
                key={`${r.id}-${languageCode}`}
                recipe={r}
                onClick={(id) => navigate(`/app/recipe/${id}`)}
              />
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
