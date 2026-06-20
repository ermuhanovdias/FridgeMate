import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Dices } from 'lucide-react';
import { useLocale } from '../context/LocaleContext';
import { getRandomRecipe } from '../services/recipeService';
import RecipeCard from '../components/RecipeCard';
import './RandomRecipe.css';

export default function RandomRecipe() {
  const navigate = useNavigate();
  const { strings: s, localizeRecipe, languageCode } = useLocale();
  const [recipe, setRecipe] = useState(null);
  const [loading, setLoading] = useState(true);

  async function loadRandom() {
    setLoading(true);
    const r = await getRandomRecipe();
    setRecipe(r);
    setLoading(false);
  }

  useEffect(() => {
    loadRandom();
  }, []);

  const localized = localizeRecipe(recipe);

  return (
    <div className="page-content random-page">
      <div className="site-container">
        <div className="random-header">
          <div className="page-header-block">
            <h1 className="page-title">{s.randomTitle}</h1>
            <p className="page-subtitle">{s.pickedForYou}</p>
          </div>
          <button className="btn btn--outline btn--lg" onClick={loadRandom}>
            <Dices size={20} />
            {s.randomRecipeBtn}
          </button>
        </div>

        <div className="random-content">
          {loading ? (
            <div className="page-loading">
              <div className="spinner" />
              <p>{s.findingRecipe}</p>
            </div>
          ) : localized ? (
            <div className="random-result">
              <RecipeCard
                key={`${localized.id}-${languageCode}`}
                recipe={recipe}
                onClick={(id) => navigate(`/app/recipe/${id}`)}
              />
              <button
                className="btn btn--primary btn--lg"
                onClick={() => navigate(`/app/recipe/${localized.id}`)}
              >
                {s.cookThis}
              </button>
            </div>
          ) : (
            <p className="empty-hint">{s.recipesNotFound}</p>
          )}
        </div>
      </div>
    </div>
  );
}
