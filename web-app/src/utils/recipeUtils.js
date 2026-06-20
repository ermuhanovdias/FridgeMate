export function recipeEmoji(category = '') {
  const c = category.toLowerCase();
  if (c.includes('завтрак') || c.includes('breakfast') || c.includes('таңғы')) return '🍳';
  if (c.includes('суп') || c.includes('soup') || c.includes('сорпа')) return '🍲';
  if (c.includes('салат') || c.includes('salad')) return '🥗';
  if (c.includes('закуск') || c.includes('snack')) return '🥐';
  if (c.includes('десерт') || c.includes('dessert')) return '🍰';
  if (c.includes('паста') || c.includes('pasta') || c.includes('итал')) return '🍝';
  return '🍽️';
}

export function recipeGradient(category = '') {
  const c = category.toLowerCase();
  if (c.includes('завтрак') || c.includes('breakfast') || c.includes('таңғы')) {
    return 'linear-gradient(135deg, #FFF3E0, #FFE0B2)';
  }
  if (c.includes('суп') || c.includes('soup') || c.includes('сорпа')) {
    return 'linear-gradient(135deg, #E3F2FD, #BBDEFB)';
  }
  if (c.includes('салат') || c.includes('salad')) {
    return 'linear-gradient(135deg, #E8F5E9, #C8E6C9)';
  }
  if (c.includes('закуск') || c.includes('snack')) {
    return 'linear-gradient(135deg, #FCE4EC, #F8BBD9)';
  }
  if (c.includes('десерт') || c.includes('dessert')) {
    return 'linear-gradient(135deg, #F3E5F5, #E1BEE7)';
  }
  return 'linear-gradient(135deg, #FFF8E1, #FFECB3)';
}

export { CATEGORY_RU as CATEGORY_KEYS } from '../data/recipeMetaTranslations';
