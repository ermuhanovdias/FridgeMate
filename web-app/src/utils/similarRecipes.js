import { normalize } from '../data/recipeSearch';

export const SIMILAR_RECIPES_LIMIT = 5;

function ingredientSet(recipe) {
  return new Set((recipe.ingredients || []).map((i) => normalize(i.name)));
}

function countSharedIngredients(a, b) {
  const namesA = ingredientSet(a);
  const namesB = ingredientSet(b);
  let shared = 0;

  for (const name of namesA) {
    if (namesB.has(name)) {
      shared += 1;
      continue;
    }
    for (const other of namesB) {
      if (name.includes(other) || other.includes(name)) {
        shared += 1;
        break;
      }
    }
  }

  return shared;
}

function similarityScore(current, candidate) {
  let score = 0;

  if (current.category && current.category === candidate.category) score += 10;
  if (current.cuisine && current.cuisine === candidate.cuisine) score += 5;
  score += countSharedIngredients(current, candidate) * 2;

  return score;
}

export function getSimilarRecipes(current, allRecipes, limit = SIMILAR_RECIPES_LIMIT) {
  if (!current || !allRecipes.length) return [];

  return allRecipes
    .filter((r) => r.id !== current.id)
    .map((r) => ({ recipe: r, score: similarityScore(current, r) }))
    .sort((a, b) => {
      if (b.score !== a.score) return b.score - a.score;
      return (b.recipe.rating || 0) - (a.recipe.rating || 0);
    })
    .slice(0, limit)
    .map(({ recipe }) => recipe);
}
