import { Star, Clock, Flame } from 'lucide-react';
import { useLocale } from '../context/LocaleContext';
import { recipeEmoji, recipeGradient } from '../utils/recipeUtils';
import './RecipeCard.css';

export default function RecipeCard({ recipe, onClick, compact = false }) {
  const { strings: s, localizeRecipe } = useLocale();
  const localized = localizeRecipe(recipe);

  if (!localized) return null;

  const gradient = recipeGradient(localized.category);
  const emoji = recipeEmoji(localized.category);

  return (
    <article
      className={`recipe-card${compact ? ' recipe-card--compact' : ''}`}
      onClick={() => onClick?.(localized.id)}
      role="button"
      tabIndex={0}
      onKeyDown={(e) => e.key === 'Enter' && onClick?.(localized.id)}
    >
      <div className="recipe-card__image" style={{ background: gradient }}>
        {localized.image ? (
          <img src={localized.image} alt={localized.title} loading="lazy" />
        ) : (
          <span className="recipe-card__emoji">{emoji}</span>
        )}
      </div>
      <div className="recipe-card__body">
        <h3 className="recipe-card__title">{localized.title}</h3>
        {!compact && (
          <p className="recipe-card__desc">{localized.description}</p>
        )}
        <div className="recipe-card__meta">
          <span><Star size={14} /> {localized.rating?.toFixed(1) ?? '—'}</span>
          <span><Clock size={14} /> {localized.cookTime} {s.minLabel}</span>
          <span><Flame size={14} /> {localized.calories} {s.kcalLabel}</span>
        </div>
      </div>
    </article>
  );
}
