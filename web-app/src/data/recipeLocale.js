import {
  CATEGORY_TRANSLATIONS,
  CUISINE_TRANSLATIONS,
  DIFFICULTY_TRANSLATIONS,
  translateMeta,
} from './recipeMetaTranslations';
import { isCatalogExtra, translateCatalogExtra } from './recipeCatalogTemplates';
import { translateTitle } from './recipeTitleMap';
import { getManualTranslation } from './manualRecipeI18n';
import { translateText } from './phraseTranslator';

function normalizeLanguage(code) {
  const lower = (code || 'ru').toLowerCase();
  if (lower === 'kk' || lower === 'kz') return 'kk';
  if (lower === 'en') return 'en';
  return 'ru';
}

function pickFirestoreFields(recipe, lang) {
  if (lang === 'en') {
    return {
      title: recipe.titleEn || '',
      description: recipe.descriptionEn || '',
      category: recipe.categoryEn || '',
      cuisine: recipe.cuisineEn || '',
      difficulty: recipe.difficultyEn || '',
      ingredients: recipe.ingredientsEn?.length ? recipe.ingredientsEn : null,
      steps: recipe.stepsEn?.length ? recipe.stepsEn : null,
    };
  }
  if (lang === 'kk') {
    return {
      title: recipe.titleKk || '',
      description: recipe.descriptionKk || '',
      category: recipe.categoryKk || '',
      cuisine: recipe.cuisineKk || '',
      difficulty: recipe.difficultyKk || '',
      ingredients: recipe.ingredientsKk?.length ? recipe.ingredientsKk : null,
      steps: recipe.stepsKk?.length ? recipe.stepsKk : null,
    };
  }
  return null;
}

function translateListItems(items, lang, field) {
  if (!items?.length) return items;
  return items.map((item) => ({
    ...item,
    [field]: translateText(item[field], lang),
  }));
}

export function recipeForLanguage(recipe, languageCode) {
  if (!recipe) return recipe;
  const lang = normalizeLanguage(languageCode);
  if (lang === 'ru') return recipe;

  const firestore = pickFirestoreFields(recipe, lang);
  const manual = getManualTranslation(recipe.id, lang);

  let title = firestore?.title || manual?.title || translateTitle(recipe.title, lang);
  let description = firestore?.description || manual?.description || translateText(recipe.description, lang);
  let category = firestore?.category || translateMeta(recipe.category, lang, CATEGORY_TRANSLATIONS);
  let cuisine = firestore?.cuisine || translateMeta(recipe.cuisine, lang, CUISINE_TRANSLATIONS);
  let difficulty = firestore?.difficulty || translateMeta(recipe.difficulty, lang, DIFFICULTY_TRANSLATIONS);

  let ingredients = firestore?.ingredients || manual?.ingredients;
  let steps = firestore?.steps || manual?.steps;

  if (isCatalogExtra(recipe)) {
    const catalog = translateCatalogExtra(recipe, lang, title);
    description = catalog.description;
    ingredients = catalog.ingredients;
    steps = catalog.steps;
  } else {
    if (!ingredients) {
      ingredients = translateListItems(recipe.ingredients, lang, 'name').map((ing) => ({
        ...ing,
        quantity: translateText(ing.quantity, lang),
      }));
    }
    if (!steps) {
      steps = translateListItems(recipe.steps, lang, 'description');
    }
  }

  return {
    ...recipe,
    title,
    description,
    category,
    cuisine,
    difficulty,
    ingredients: ingredients || recipe.ingredients,
    steps: steps || recipe.steps,
  };
}

export function recipesForLanguage(recipes, languageCode) {
  return recipes.map((r) => recipeForLanguage(r, languageCode));
}
