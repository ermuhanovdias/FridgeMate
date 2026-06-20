import { recipeForLanguage } from './recipeLocale';

export function normalize(text) {
  return text
    .toLowerCase()
    .trim()
    .replace(/[^\p{L}\p{N}\s]/gu, ' ')
    .replace(/\s+/g, ' ');
}

function queryTokens(query) {
  return normalize(query).split(' ').filter(Boolean);
}

export function matchesName(recipe, query) {
  const normalizedQuery = normalize(query);
  if (!normalizedQuery) return false;

  const haystack = normalize(
    [recipe.title, recipe.description, recipe.category, recipe.cuisine].join(' ')
  );
  const tokens = queryTokens(query);
  if (tokens.length === 0) {
    return normalizedQuery.length >= 2 && haystack.includes(normalizedQuery);
  }
  return tokens.every((t) => haystack.includes(t));
}

export function titleScore(recipe, query) {
  const normalizedQuery = normalize(query);
  if (!normalizedQuery) return 0;
  const title = normalize(recipe.title);
  let score = 0;
  if (title === normalizedQuery) score += 100;
  if (title.startsWith(normalizedQuery)) score += 50;
  if (title.includes(normalizedQuery)) score += 25;
  queryTokens(query).forEach((token) => {
    if (title.includes(token)) score += 10;
  });
  return score;
}

export function filterByName(recipes, query, languageCode = 'ru') {
  const trimmed = query.trim();
  if (!trimmed) return [];
  return recipes
    .map((raw) => ({ raw, localized: recipeForLanguage(raw, languageCode) }))
    .filter(({ localized }) => matchesName(localized, trimmed))
    .sort((a, b) => titleScore(b.localized, trimmed) - titleScore(a.localized, trimmed))
    .map(({ raw }) => raw);
}

export function ingredientMatches(ingredientName, query) {
  const name = normalize(ingredientName);
  const q = normalize(query);
  if (!q) return false;
  if (name.includes(q)) return true;
  return name.split(' ').some((word) => word && (word.startsWith(q) || q.startsWith(word)));
}

function countMatchingIngredients(recipe, terms) {
  return terms.filter((term) =>
    recipe.ingredients.some((ing) => ingredientMatches(ing.name, term))
  ).length;
}

export function filterByIngredients(recipes, ingredientQueries, languageCode = 'ru') {
  const terms = ingredientQueries.map(normalize).filter(Boolean);
  if (terms.length === 0) return [];
  return recipes
    .map((raw) => ({ raw, localized: recipeForLanguage(raw, languageCode) }))
    .filter(({ localized }) =>
      terms.every((term) =>
        localized.ingredients.some((ing) => ingredientMatches(ing.name, term))
      )
    )
    .sort(
      (a, b) => countMatchingIngredients(b.localized, terms) - countMatchingIngredients(a.localized, terms)
    )
    .map(({ raw }) => raw);
}

export function suggestTitles(recipes, query, limit = 8, languageCode = 'ru') {
  const q = normalize(query);
  if (q.length < 1) return [];
  return recipes
    .map((raw) => recipeForLanguage(raw, languageCode))
    .map((r) => r.title)
    .filter((v, i, a) => a.indexOf(v) === i)
    .filter((t) => normalize(t).includes(q))
    .sort((a, b) => {
      const ia = normalize(a).indexOf(q);
      const ib = normalize(b).indexOf(q);
      const ai = ia < 0 ? Number.MAX_SAFE_INTEGER : ia;
      const bi = ib < 0 ? Number.MAX_SAFE_INTEGER : ib;
      if (ai !== bi) return ai - bi;
      return a.length - b.length;
    })
    .slice(0, limit);
}

export function suggestIngredients(recipes, query, limit = 8, languageCode = 'ru') {
  const q = normalize(query);
  if (q.length < 1) return [];
  return recipes
    .flatMap((raw) => recipeForLanguage(raw, languageCode).ingredients.map((i) => i.name))
    .filter((v, i, a) => a.indexOf(v) === i)
    .filter((name) => ingredientMatches(name, q))
    .sort((a, b) => normalize(a).length - normalize(b).length)
    .slice(0, limit);
}
