import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { Search as SearchIcon, Plus, X } from 'lucide-react';
import { useLocale } from '../context/LocaleContext';
import { useRecipes } from '../context/RecipesContext';
import {
  searchRecipes,
  searchByIngredients,
  recordSearchResultClick,
} from '../services/recipeService';
import { normalize, suggestTitles, suggestIngredients } from '../data/recipeSearch';
import RecipeCard from '../components/RecipeCard';
import './Search.css';

const DISPLAY_LIMIT = 25;
const MIN_NAME_QUERY_LENGTH = 2;
const SUGGESTION_LIMIT = 8;
const SEARCH_DEBOUNCE_MS = 300;

function shuffleArray(items) {
  const arr = [...items];
  for (let i = arr.length - 1; i > 0; i -= 1) {
    const j = Math.floor(Math.random() * (i + 1));
    [arr[i], arr[j]] = [arr[j], arr[i]];
  }
  return arr;
}

function pickDefaultRecipes(pool, limit = DISPLAY_LIMIT) {
  return shuffleArray(pool).slice(0, limit);
}

export default function Search() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { strings: s, languageCode } = useLocale();
  const { allRecipes } = useRecipes();

  const [mode, setMode] = useState('name');
  const [query, setQuery] = useState(searchParams.get('q') || '');
  const [ingredientInput, setIngredientInput] = useState('');
  const [ingredients, setIngredients] = useState([]);
  const [defaultRecipes, setDefaultRecipes] = useState([]);
  const [searchResults, setSearchResults] = useState([]);
  const [showNameSuggestions, setShowNameSuggestions] = useState(false);
  const [showIngredientSuggestions, setShowIngredientSuggestions] = useState(false);

  const trimmedQuery = query.trim();
  const hasNameSearch = mode === 'name' && trimmedQuery.length >= MIN_NAME_QUERY_LENGTH;
  const hasIngredientSearch = mode === 'ingredients' && ingredients.length > 0;
  const isActiveSearch = hasNameSearch || hasIngredientSearch;

  const nameSuggestions = useMemo(
    () => suggestTitles(allRecipes, query, SUGGESTION_LIMIT, languageCode),
    [allRecipes, query, languageCode]
  );

  const ingredientSuggestions = useMemo(
    () => suggestIngredients(allRecipes, ingredientInput, SUGGESTION_LIMIT, languageCode)
      .filter((name) => !ingredients.some((item) => normalize(item) === normalize(name))),
    [allRecipes, ingredientInput, ingredients, languageCode]
  );

  const displayRecipes = isActiveSearch ? searchResults : defaultRecipes;

  useEffect(() => {
    if (allRecipes.length === 0) return;
    setDefaultRecipes(pickDefaultRecipes(allRecipes));
  }, [allRecipes, mode]);

  useEffect(() => {
    const q = searchParams.get('q');
    if (q) {
      setMode('name');
      setQuery(q);
    }
  }, [searchParams]);

  useEffect(() => {
    if (mode !== 'name' || allRecipes.length === 0) return;

    if (trimmedQuery.length < MIN_NAME_QUERY_LENGTH) {
      setSearchResults([]);
      return undefined;
    }

    const timer = setTimeout(() => {
      setSearchResults(searchRecipes(allRecipes, trimmedQuery, languageCode));
    }, SEARCH_DEBOUNCE_MS);

    return () => clearTimeout(timer);
  }, [mode, trimmedQuery, allRecipes, languageCode]);

  useEffect(() => {
    if (mode !== 'ingredients' || allRecipes.length === 0) return;

    if (ingredients.length === 0) {
      setSearchResults([]);
      return undefined;
    }

    const timer = setTimeout(() => {
      setSearchResults(searchByIngredients(allRecipes, ingredients, languageCode));
    }, SEARCH_DEBOUNCE_MS);

    return () => clearTimeout(timer);
  }, [mode, ingredients, allRecipes, languageCode]);

  function switchMode(nextMode) {
    setMode(nextMode);
    setSearchResults([]);
    if (nextMode === 'name') {
      setIngredientInput('');
      setIngredients([]);
    } else {
      setQuery('');
    }
  }

  function addIngredient(value = ingredientInput) {
    const trimmed = value.trim();
    if (!trimmed) return;
    if (!ingredients.some((item) => normalize(item) === normalize(trimmed))) {
      setIngredients((prev) => [...prev, trimmed]);
    }
    setIngredientInput('');
    setShowIngredientSuggestions(false);
  }

  function removeIngredient(ing) {
    setIngredients((prev) => prev.filter((item) => item !== ing));
  }

  function selectNameSuggestion(title) {
    setQuery(title);
    setShowNameSuggestions(false);
    if (allRecipes.length > 0) {
      setSearchResults(searchRecipes(allRecipes, title, languageCode));
    }
  }

  async function handleRecipeClick(id) {
    if (isActiveSearch) {
      const recipe = displayRecipes.find((r) => r.id === id);
      if (recipe) await recordSearchResultClick(recipe);
    }
    navigate(`/app/recipe/${id}`);
  }

  return (
    <div className="search-page">
      <div className="site-container">
        <div className="page-header-block">
          <h1 className="page-title">{s.searchTitle}</h1>
          <p className="page-subtitle">{s.homeSearchHint}</p>
        </div>

        <div className="search-card">
          <div className="search-mode">
            <button
              className={`chip${mode === 'name' ? ' chip--active' : ''}`}
              onClick={() => switchMode('name')}
            >
              {s.searchByName}
            </button>
            <button
              className={`chip${mode === 'ingredients' ? ' chip--active' : ''}`}
              onClick={() => switchMode('ingredients')}
            >
              {s.searchByIngredients}
            </button>
          </div>

          {mode === 'name' ? (
            <div className="search-field">
              <div className="search-input-wrap">
                <SearchIcon size={20} />
                <input
                  type="text"
                  placeholder={s.searchPlaceholder}
                  value={query}
                  onChange={(e) => {
                    setQuery(e.target.value);
                    setShowNameSuggestions(true);
                  }}
                  onFocus={() => setShowNameSuggestions(true)}
                  onBlur={() => setTimeout(() => setShowNameSuggestions(false), 150)}
                  onKeyDown={(e) => e.key === 'Enter' && setShowNameSuggestions(false)}
                />
                {query && (
                  <button
                    type="button"
                    className="search-input-clear"
                    onClick={() => setQuery('')}
                    aria-label={s.clearSearch}
                  >
                    <X size={18} />
                  </button>
                )}
              </div>
              {showNameSuggestions && nameSuggestions.length > 0 && query.trim() && (
                <div className="suggestions-panel" role="listbox">
                  {nameSuggestions.map((title, index) => (
                    <div key={title}>
                      {index > 0 && <div className="suggestions-panel__divider" />}
                      <button
                        type="button"
                        className="suggestions-panel__item"
                        onMouseDown={(e) => e.preventDefault()}
                        onClick={() => selectNameSuggestion(title)}
                      >
                        <SearchIcon size={18} />
                        <span>{title}</span>
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          ) : (
            <div className="search-ingredients">
              <div className="search-field">
                <div className="search-input-wrap">
                  <input
                    type="text"
                    placeholder={s.addProduct}
                    value={ingredientInput}
                    onChange={(e) => {
                      setIngredientInput(e.target.value);
                      setShowIngredientSuggestions(true);
                    }}
                    onFocus={() => setShowIngredientSuggestions(true)}
                    onBlur={() => setTimeout(() => setShowIngredientSuggestions(false), 150)}
                    onKeyDown={(e) => e.key === 'Enter' && addIngredient()}
                  />
                  <button type="button" className="btn btn--primary btn--icon" onClick={() => addIngredient()}>
                    <Plus size={18} />
                  </button>
                </div>
                {showIngredientSuggestions && ingredientSuggestions.length > 0 && ingredientInput.trim() && (
                  <div className="suggestions-panel" role="listbox">
                    {ingredientSuggestions.map((name, index) => (
                      <div key={name}>
                        {index > 0 && <div className="suggestions-panel__divider" />}
                        <button
                          type="button"
                          className="suggestions-panel__item"
                          onMouseDown={(e) => e.preventDefault()}
                          onClick={() => addIngredient(name)}
                        >
                          <SearchIcon size={18} />
                          <span>{name}</span>
                        </button>
                      </div>
                    ))}
                  </div>
                )}
              </div>
              <div className="ingredient-tags">
                {ingredients.map((ing) => (
                  <span key={ing} className="ingredient-tag">
                    {ing}
                    <button type="button" onClick={() => removeIngredient(ing)}><X size={14} /></button>
                  </span>
                ))}
              </div>
            </div>
          )}
        </div>

        <section className="search-results">
          <p className="search-results__count">
            {isActiveSearch ? s.found : s.allRecipes}:{' '}
            <strong>{displayRecipes.length}</strong> {s.recipesCount}
          </p>
          {displayRecipes.length === 0 ? (
            <p className="empty-hint">
              {isActiveSearch ? s.recipesNotFound : s.loadingRecipes}
            </p>
          ) : (
            <div className="recipe-grid">
              {displayRecipes.map((r) => (
                <RecipeCard key={`${r.id}-${languageCode}`} recipe={r} onClick={handleRecipeClick} />
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
