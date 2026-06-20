import {
  collection,
  doc,
  getDoc,
  getDocs,
  increment,
  onSnapshot,
  query,
  setDoc,
  where,
} from 'firebase/firestore';
import { db } from '../config/firebase';
import { filterByIngredients, filterByName } from '../data/recipeSearch';

const recipesCol = collection(db, 'recipes');
const dailyCol = collection(db, 'daily_recipe');
const metricsCol = collection(db, 'recipe_search_metrics');
const appConfigCol = collection(db, 'app_config');

export const POPULAR_HOME_LIMIT = 10;
const POPULAR_PERIOD_DAYS = 5;
const MS_PER_DAY = 86400000;

function mapRecipe(docSnap) {
  return { id: docSnap.id, ...docSnap.data() };
}

export function subscribeRecipes(callback) {
  return onSnapshot(
    recipesCol,
    (snap) => callback(snap.docs.map(mapRecipe)),
    () => callback([])
  );
}

export function subscribePopularRecipes(callback) {
  const q = query(recipesCol, where('popular', '==', true));
  return onSnapshot(
    q,
    (snap) => callback(snap.docs.map(mapRecipe)),
    () => callback([])
  );
}

function currentPopularPeriodKey() {
  const dayIndex = Math.floor(Date.now() / MS_PER_DAY);
  return String(Math.floor(dayIndex / POPULAR_PERIOD_DAYS));
}

function mapIdsToRecipes(ids, allRecipes) {
  return ids
    .map((id) => allRecipes.find((r) => r.id === id))
    .filter(Boolean)
    .slice(0, POPULAR_HOME_LIMIT);
}

async function fetchRankedRecipeIds(limit) {
  const metricsSnap = await getDocs(metricsCol);
  const ranked = [];
  metricsSnap.forEach((d) => {
    const count = Number(d.data().clickCount) || 0;
    if (count > 0) ranked.push({ id: d.id, count });
  });
  ranked.sort((a, b) => b.count - a.count);
  return ranked.map((r) => r.id).slice(0, limit);
}

function fillPopularIds(ids, allRecipes, limit) {
  const result = [...ids];
  const used = new Set(result);

  const popularFallback = allRecipes
    .filter((r) => r.popular && !used.has(r.id))
    .map((r) => r.id);
  for (const id of popularFallback) {
    if (result.length >= limit) break;
    result.push(id);
    used.add(id);
  }

  const rest = allRecipes.filter((r) => !used.has(r.id));
  while (result.length < limit && rest.length > 0) {
    const idx = Math.floor(Math.random() * rest.length);
    result.push(rest.splice(idx, 1)[0].id);
  }

  return result.slice(0, limit);
}

/**
 * Top recipes by search clickCount. Cached in app_config/popular_home for 5 days.
 */
export async function getPopularHomeRecipes(allRecipes) {
  if (!allRecipes.length) return [];

  const periodKey = currentPopularPeriodKey();
  const configRef = doc(appConfigCol, 'popular_home');

  try {
    const snap = await getDoc(configRef);
    const data = snap.data();

    if (
      data?.periodKey === periodKey &&
      Array.isArray(data?.recipeIds) &&
      data.recipeIds.length > 0
    ) {
      const cached = mapIdsToRecipes(data.recipeIds, allRecipes);
      if (cached.length > 0) return cached;
    }

    let ids = await fetchRankedRecipeIds(POPULAR_HOME_LIMIT);
    ids = fillPopularIds(ids, allRecipes, POPULAR_HOME_LIMIT);

    await setDoc(
      configRef,
      {
        periodKey,
        recipeIds: ids,
        updatedAt: Date.now(),
      },
      { merge: true }
    );

    return mapIdsToRecipes(ids, allRecipes);
  } catch {
    const fallback = allRecipes.filter((r) => r.popular);
    return (fallback.length ? fallback : allRecipes)
      .slice(0, POPULAR_HOME_LIMIT);
  }
}

export async function getRecipeById(id) {
  const snap = await getDoc(doc(db, 'recipes', id));
  if (!snap.exists()) return null;
  return mapRecipe(snap);
}

export async function getAllRecipes() {
  const snap = await getDocs(recipesCol);
  return snap.docs.map(mapRecipe);
}

export function searchRecipes(allRecipes, queryText, languageCode) {
  return filterByName(allRecipes, queryText, languageCode);
}

export function searchByIngredients(allRecipes, ingredients, languageCode) {
  return filterByIngredients(allRecipes, ingredients, languageCode);
}

export async function recordSearchResultClick(recipe) {
  if (!recipe?.id) return;
  try {
    await setDoc(
      doc(metricsCol, recipe.id),
      { clickCount: increment(1), title: recipe.title },
      { merge: true }
    );
  } catch {
    // best-effort analytics
  }
}

export async function getRandomRecipe() {
  const all = await getAllRecipes();
  if (all.length === 0) return null;
  return all[Math.floor(Math.random() * all.length)];
}

function todayDateKey() {
  return new Date().toISOString().slice(0, 10);
}

function pickRecipeForDate(all, dateKey) {
  let seed = 0;
  for (let i = 0; i < dateKey.length; i++) seed = (seed * 31 + dateKey.charCodeAt(i)) | 0;
  const idx = Math.abs(seed) % all.length;
  return all[idx];
}

export async function getDailyRecipe() {
  const todayKey = todayDateKey();
  const dailyRef = doc(dailyCol, 'today');

  try {
    const dailySnap = await getDoc(dailyRef);
    const storedDate = dailySnap.data()?.date;
    const storedId = dailySnap.data()?.recipeId;

    if (storedDate === todayKey && storedId) {
      const recipe = await getRecipeById(storedId);
      if (recipe) return recipe;
    }

    const all = await getAllRecipes();
    if (all.length === 0) return null;

    const picked = pickRecipeForDate(all, todayKey);
    await setDoc(dailyRef, {
      recipeId: picked.id,
      date: todayKey,
      updatedAt: Date.now(),
    });
    return picked;
  } catch {
    return getRandomRecipe();
  }
}
