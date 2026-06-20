import { getDailyRecipe, getRandomRecipe } from './recipeService';
import { recipeForLanguage } from '../data/recipeLocale';
import {
  DAILY_WINDOW,
  RANDOM_WINDOW,
  showRecipeNotification,
} from './notificationService';
import {
  clearSchedule,
  getPlan,
  getSentDay,
  setPlan,
  setSentDay,
} from './notificationPrefs';

const CHECK_INTERVAL_MS = 60_000;

let checkTimer = null;
let schedulerConfig = null;

function dateKeyForOffset(dayOffset = 0) {
  const d = new Date();
  d.setDate(d.getDate() + dayOffset);
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

function calendarForDayOffset(dayOffset, { hour, minute = 0 }) {
  const d = new Date();
  d.setDate(d.getDate() + dayOffset);
  d.setHours(hour, minute, 0, 0);
  return d.getTime();
}

function dayOffsetForWindow(window) {
  const now = Date.now();
  const windowEnd = calendarForDayOffset(0, window.end);
  return now >= windowEnd ? 1 : 0;
}

function randomFireAt(window, dayOffset) {
  const now = Date.now();
  const windowStart = calendarForDayOffset(dayOffset, window.start);
  const windowEnd = calendarForDayOffset(dayOffset, window.end);

  if (dayOffset === 0 && now >= windowEnd) {
    return randomFireAt(window, 1);
  }

  const randomStart = dayOffset === 0 && now > windowStart ? now : windowStart;
  const remaining = Math.max(1, windowEnd - randomStart);
  return randomStart + Math.floor(Math.random() * remaining);
}

function ensurePlan(type, window) {
  const dayOffset = dayOffsetForWindow(window);
  const dayKey = dateKeyForOffset(dayOffset);
  const existing = getPlan(type);

  if (existing?.dayKey === dayKey && existing.fireAt > Date.now()) {
    return existing;
  }

  const fireAt = randomFireAt(window, dayOffset);
  setPlan(type, dayKey, fireAt);
  return { dayKey, fireAt };
}

function planTomorrow(type, window) {
  const dayKey = dateKeyForOffset(1);
  const fireAt = randomFireAt(window, 1);
  setPlan(type, dayKey, fireAt);
}

async function maybeSendDaily() {
  const plan = ensurePlan('daily', DAILY_WINDOW);
  if (Date.now() < plan.fireAt) return;
  if (getSentDay('daily') === plan.dayKey) return;

  const { strings, languageCode } = schedulerConfig;
  const recipe = await getDailyRecipe();
  if (!recipe) return;

  const localized = recipeForLanguage(recipe, languageCode);
  const title = strings.notifyDailyRecipeTitle;
  const recipeTitle = localized.title || strings.notifyRecipeFallback;
  const body = strings.notifyDailyRecipeBody.replace('{title}', recipeTitle);

  showRecipeNotification({
    title,
    body,
    recipeId: localized.id,
  });

  setSentDay('daily', plan.dayKey);
  planTomorrow('daily', DAILY_WINDOW);
}

async function maybeSendRandom() {
  const plan = ensurePlan('random', RANDOM_WINDOW);
  if (Date.now() < plan.fireAt) return;
  if (getSentDay('random') === plan.dayKey) return;

  const { strings, languageCode } = schedulerConfig;
  const recipe = await getRandomRecipe();
  if (!recipe) return;

  const localized = recipeForLanguage(recipe, languageCode);
  const title = localized.title || strings.notifyRecipeFallback;
  const body = localized.description || strings.notifyRandomRecipeFallback;

  showRecipeNotification({
    title,
    body,
    recipeId: localized.id,
  });

  setSentDay('random', plan.dayKey);
  planTomorrow('random', RANDOM_WINDOW);
}

async function runChecks() {
  if (!schedulerConfig) return;
  try {
    await maybeSendDaily();
    await maybeSendRandom();
  } catch {
    // Ignore transient network errors; retry on next tick.
  }
}

export function startNotificationScheduler(config) {
  schedulerConfig = config;
  stopNotificationScheduler();
  ensurePlan('daily', DAILY_WINDOW);
  ensurePlan('random', RANDOM_WINDOW);
  runChecks();
  checkTimer = window.setInterval(runChecks, CHECK_INTERVAL_MS);
}

export function stopNotificationScheduler() {
  if (checkTimer) {
    window.clearInterval(checkTimer);
    checkTimer = null;
  }
  schedulerConfig = null;
}

export function resetNotificationSchedule() {
  stopNotificationScheduler();
  clearSchedule();
}
