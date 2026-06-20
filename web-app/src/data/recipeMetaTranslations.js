export const CATEGORY_RU = {
  breakfast: 'Завтраки',
  salads: 'Салаты',
  soups: 'Супы',
  main: 'Основные блюда',
  snacks: 'Закуски',
};

export const CATEGORY_TRANSLATIONS = {
  Завтраки: { en: 'Breakfast', kk: 'Таңғы ас' },
  Салаты: { en: 'Salads', kk: 'Салаттар' },
  Супы: { en: 'Soups', kk: 'Сорпалар' },
  'Основные блюда': { en: 'Main dishes', kk: 'Негізгі тағамдар' },
  Закуски: { en: 'Snacks', kk: 'Тағамдар' },
};

export const DIFFICULTY_TRANSLATIONS = {
  Легко: { en: 'Easy', kk: 'Оңай' },
  Средне: { en: 'Medium', kk: 'Орташа' },
  Сложно: { en: 'Hard', kk: 'Қиын' },
};

export const CUISINE_TRANSLATIONS = {
  Русская: { en: 'Russian', kk: 'Орыс' },
  Украинская: { en: 'Ukrainian', kk: 'Украин' },
  Итальянская: { en: 'Italian', kk: 'Итальян' },
  Французская: { en: 'French', kk: 'Француз' },
  Европейская: { en: 'European', kk: 'Еуропалық' },
  Средиземноморская: { en: 'Mediterranean', kk: 'Жерорта теңізі' },
  Американская: { en: 'American', kk: 'Америкалық' },
  Азиатская: { en: 'Asian', kk: 'Азиялық' },
  Греческая: { en: 'Greek', kk: 'Грек' },
  Японская: { en: 'Japanese', kk: 'Жапон' },
  Скандинавская: { en: 'Scandinavian', kk: 'Скандинав' },
};

export function translateMeta(value, lang, map) {
  if (!value || lang === 'ru') return value;
  return map[value]?.[lang] || value;
}

export function categoryRuKey(category) {
  if (!category) return null;
  const entries = Object.entries(CATEGORY_TRANSLATIONS);
  for (const [ru, tr] of entries) {
    if (category === ru || category === tr.en || category === tr.kk) return ru;
  }
  return category;
}
