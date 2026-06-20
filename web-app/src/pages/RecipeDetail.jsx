import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
  ArrowLeft, Heart, ShoppingCart, Star, Clock, Flame,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useLocale } from '../context/LocaleContext';
import { useRecipes } from '../context/RecipesContext';
import { getRecipeById } from '../services/recipeService';
import {
  isFavorite,
  addFavorite,
  removeFavorite,
  getFavoriteId,
} from '../services/favoriteService';
import { addIngredients } from '../services/shoppingService';
import RecipeCard from '../components/RecipeCard';
import { getSimilarRecipes } from '../utils/similarRecipes';
import { recipeEmoji, recipeGradient } from '../utils/recipeUtils';
import './RecipeDetail.css';

export default function RecipeDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { userId } = useAuth();
  const { strings: s, localizeRecipe } = useLocale();
  const { allRecipes } = useRecipes();
  const [recipe, setRecipe] = useState(null);
  const [favorite, setFavorite] = useState(false);
  const [favoriteId, setFavoriteId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [toast, setToast] = useState('');

  useEffect(() => {
    setLoading(true);
    getRecipeById(id).then((r) => {
      setRecipe(r);
      setLoading(false);
    });
  }, [id]);

  useEffect(() => {
    if (!userId || !id) return;
    isFavorite(userId, id).then(setFavorite);
    getFavoriteId(userId, id).then(setFavoriteId);
  }, [userId, id]);

  const localized = localizeRecipe(recipe);

  const similarRecipes = useMemo(
    () => (recipe ? getSimilarRecipes(recipe, allRecipes) : []),
    [recipe, allRecipes]
  );

  async function toggleFavorite() {
    if (!userId) return;
    if (favorite && favoriteId) {
      await removeFavorite(favoriteId);
      setFavorite(false);
      setFavoriteId(null);
    } else {
      const fid = await addFavorite(userId, id);
      setFavorite(true);
      setFavoriteId(fid);
    }
  }

  async function addToShopping() {
    if (!userId || !localized) return;
    await addIngredients(userId, localized.title, localized.ingredients);
    setToast(s.ingredientsAdded);
    setTimeout(() => setToast(''), 3000);
  }

  if (loading) {
    return <div className="page-loading"><div className="spinner" /></div>;
  }

  if (!localized) {
    return (
      <div className="site-container recipe-detail">
        <button className="recipe-detail__back" onClick={() => navigate(-1)}>
          <ArrowLeft size={20} /> {s.back}
        </button>
        <p className="empty-hint">{s.recipesNotFound}</p>
      </div>
    );
  }

  const gradient = recipeGradient(localized.category);
  const emoji = recipeEmoji(localized.category);

  return (
    <div className="recipe-detail">
      <div className="site-container">
        <button className="recipe-detail__back" onClick={() => navigate(-1)}>
          <ArrowLeft size={20} /> {s.back}
        </button>

        <div className="recipe-detail__layout">
          <div className="recipe-detail__media">
            <div className="recipe-detail__hero" style={{ background: gradient }}>
              {localized.image ? (
                <img src={localized.image} alt={localized.title} />
              ) : (
                <span className="recipe-detail__emoji">{emoji}</span>
              )}
            </div>
          </div>

          <div className="recipe-detail__main">
            <div className="recipe-detail__header">
              <h1>{localized.title}</h1>
              <div className="recipe-detail__actions">
                {userId && (
                  <>
                    <button
                      className={`recipe-detail__fav${favorite ? ' recipe-detail__fav--active' : ''}`}
                      onClick={toggleFavorite}
                      title={s.favoritesTitle}
                    >
                      <Heart size={22} fill={favorite ? 'currentColor' : 'none'} />
                    </button>
                    <button className="btn btn--primary" onClick={addToShopping}>
                      <ShoppingCart size={18} />
                      {s.addToShoppingList}
                    </button>
                  </>
                )}
              </div>
            </div>

            <p className="recipe-detail__desc">{localized.description}</p>

            <div className="recipe-detail__stats">
              <div className="recipe-detail__stat">
                <Star size={20} />
                <div>
                  <strong>{localized.rating?.toFixed(1)}</strong>
                  <span>{s.ratingLabel}</span>
                </div>
              </div>
              <div className="recipe-detail__stat">
                <Clock size={20} />
                <div>
                  <strong>{localized.cookTime}</strong>
                  <span>{s.minLabel}</span>
                </div>
              </div>
              <div className="recipe-detail__stat">
                <Flame size={20} />
                <div>
                  <strong>{localized.calories}</strong>
                  <span>{s.kcalLabel}</span>
                </div>
              </div>
            </div>

            <div className="recipe-detail__tags">
              <span>{localized.category}</span>
              <span>{localized.cuisine}</span>
              <span>{localized.difficulty}</span>
            </div>

            <section className="recipe-detail__section">
              <h2>{s.ingredientsSection}</h2>
              <ul className="ingredients-list">
                {localized.ingredients.map((ing, i) => (
                  <li key={i}>
                    <span>{ing.name}</span>
                    <span>{ing.quantity}</span>
                  </li>
                ))}
              </ul>
            </section>

            <section className="recipe-detail__section">
              <h2>{s.cookingStepsSection}</h2>
              <ol className="steps-list">
                {localized.steps.map((step, i) => (
                  <li key={i}>
                    <div className="step-number">{step.step || i + 1}</div>
                    <p>{step.description}</p>
                  </li>
                ))}
              </ol>
            </section>
          </div>
        </div>

        {similarRecipes.length > 0 && (
          <section className="recipe-detail__similar">
            <h2>{s.similarRecipesTitle}</h2>
            <div className="recipe-detail__similar-scroll">
              {similarRecipes.map((r) => (
                <RecipeCard
                  key={r.id}
                  recipe={r}
                  compact
                  onClick={(recipeId) => navigate(`/app/recipe/${recipeId}`)}
                />
              ))}
            </div>
          </section>
        )}
      </div>

      {toast && <div className="toast">{toast}</div>}
    </div>
  );
}
