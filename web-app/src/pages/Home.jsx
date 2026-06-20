import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Search, Dices, Star, Clock, Flame, ArrowRight, RefreshCw } from 'lucide-react';
import { useLocale } from '../context/LocaleContext';
import { useRecipes } from '../context/RecipesContext';
import RecipeCard from '../components/RecipeCard';
import { CATEGORY_RU } from '../data/recipeMetaTranslations';
import { recipeEmoji, recipeGradient } from '../utils/recipeUtils';
import './Home.css';

const DISPLAY_ALL_LIMIT = 20;

function shuffleArray(items) {
  const arr = [...items];
  for (let i = arr.length - 1; i > 0; i -= 1) {
    const j = Math.floor(Math.random() * (i + 1));
    [arr[i], arr[j]] = [arr[j], arr[i]];
  }
  return arr;
}

function pickDisplayRecipes(pool, limit = DISPLAY_ALL_LIMIT) {
  return shuffleArray(pool).slice(0, limit);
}

export default function Home() {
  const navigate = useNavigate();
  const { strings: s, localizeRecipe } = useLocale();
  const { popularRecipes, dailyRecipe, allRecipes, loading } = useRecipes();
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [displayAllRecipes, setDisplayAllRecipes] = useState([]);

  const localizedDaily = localizeRecipe(dailyRecipe);

  const categories = [
    { label: s.homeCatBreakfast, value: CATEGORY_RU.breakfast },
    { label: s.homeCatSalads, value: CATEGORY_RU.salads },
    { label: s.homeCatSoups, value: CATEGORY_RU.soups },
    { label: s.homeCatMain, value: CATEGORY_RU.main },
    { label: s.homeCatSnacks, value: CATEGORY_RU.snacks },
  ];

  const filteredPopular = selectedCategory
    ? popularRecipes.filter((r) => r.category === selectedCategory)
    : popularRecipes;

  const recipePool = selectedCategory
    ? allRecipes.filter((r) => r.category === selectedCategory)
    : allRecipes;

  useEffect(() => {
    setDisplayAllRecipes(pickDisplayRecipes(recipePool));
  }, [allRecipes, selectedCategory]);

  function refreshDisplayAll() {
    setDisplayAllRecipes(pickDisplayRecipes(recipePool));
  }

  function handleSearch(e) {
    e.preventDefault();
    navigate(`/app/search?q=${encodeURIComponent(searchQuery.trim())}`);
  }

  return (
    <div className="home-page">
      <section className="hero">
        <div className="site-container hero__inner">
          <div className="hero__content">
            <h1 className="hero__title">{s.tagline}</h1>
            <p className="hero__subtitle">{s.homeSubtitle}</p>

            <form className="hero__search" onSubmit={handleSearch}>
              <Search size={22} />
              <input
                type="text"
                placeholder={s.homeSearchHint}
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
              />
              <button type="submit" className="btn btn--primary">
                {s.findRecipes}
              </button>
            </form>

            <div className="hero__actions">
              <button className="btn btn--outline btn--lg" onClick={() => navigate('/app/random')}>
                <Dices size={20} />
                {s.randomRecipeBtn}
              </button>
            </div>
          </div>

          {localizedDaily && (
            <div
              className="hero__featured"
              onClick={() => navigate(`/app/recipe/${localizedDaily.id}`)}
              role="button"
              tabIndex={0}
              onKeyDown={(e) => e.key === 'Enter' && navigate(`/app/recipe/${localizedDaily.id}`)}
            >
              <div className="hero__featured-badge">{s.recipeOfDay}</div>
              <div
                className="hero__featured-image"
                style={{ background: recipeGradient(localizedDaily.category) }}
              >
                {localizedDaily.image ? (
                  <img src={localizedDaily.image} alt={localizedDaily.title} loading="lazy" />
                ) : (
                  <span>{recipeEmoji(localizedDaily.category)}</span>
                )}
              </div>
              <div className="hero__featured-body">
                <h3>{localizedDaily.title}</h3>
                <p>{localizedDaily.description}</p>
                <div className="hero__featured-meta">
                  <span><Star size={16} /> {localizedDaily.rating?.toFixed(1)}</span>
                  <span><Clock size={16} /> {localizedDaily.cookTime} {s.minLabel}</span>
                  <span><Flame size={16} /> {localizedDaily.calories} {s.kcalLabel}</span>
                </div>
                <span className="hero__featured-link">
                  {s.cookThis} <ArrowRight size={18} />
                </span>
              </div>
            </div>
          )}
        </div>
      </section>

      <div className="site-container home-body">
        {loading && !localizedDaily && (
          <div className="page-loading"><div className="spinner" /></div>
        )}

        <section className="home-section">
          <div className="category-chips">
            <button
              className={`chip${!selectedCategory ? ' chip--active' : ''}`}
              onClick={() => setSelectedCategory(null)}
            >
              {s.allRecipes}
            </button>
            {categories.map((cat) => (
              <button
                key={cat.value}
                className={`chip${selectedCategory === cat.value ? ' chip--active' : ''}`}
                onClick={() => setSelectedCategory(cat.value)}
              >
                {cat.label}
              </button>
            ))}
          </div>
        </section>

        <section className="home-section">
          <h2 className="section-title">{s.popularRecipesTitle}</h2>
          {filteredPopular.length === 0 ? (
            <p className="empty-hint">{s.noPopularInCategory}</p>
          ) : (
            <div className="recipe-scroll" role="list">
              {filteredPopular.map((r) => (
                <RecipeCard
                  key={r.id}
                  recipe={r}
                  compact
                  onClick={(id) => navigate(`/app/recipe/${id}`)}
                />
              ))}
            </div>
          )}
        </section>

        <section className="home-section home-section--last">
          <div className="section-header">
            <h2 className="section-title">{s.allRecipes}</h2>
            <button
              type="button"
              className="section-refresh-btn"
              onClick={refreshDisplayAll}
              aria-label={s.refreshRecipes}
              title={s.refreshRecipes}
            >
              <RefreshCw size={20} />
            </button>
          </div>
          <div className="recipe-grid">
            {displayAllRecipes.map((r) => (
              <RecipeCard
                key={r.id}
                recipe={r}
                onClick={(id) => navigate(`/app/recipe/${id}`)}
              />
            ))}
          </div>
        </section>
      </div>
    </div>
  );
}
