// Phrase-level fallback when Firestore has no *En/*Kk fields
const PHRASES_EN = [
  ['по желанию', 'optional'],
  ['по вкусу', 'to taste'],
  ['Куриное филе', 'Chicken breast'],
  ['Шампиньоны', 'Mushrooms'],
  ['Сливки 20–33%', 'Cream 20–33%'],
  ['Сливки 10–20%', 'Cream 10–20%'],
  ['Лук репчатый', 'Onion'],
  ['Чеснок', 'Garlic'],
  ['Растительное масло', 'Vegetable oil'],
  ['Соль и чёрный перец', 'Salt and black pepper'],
  ['Соль и перец', 'Salt and pepper'],
  ['Свежая зелень', 'Fresh herbs'],
  ['Картофель', 'Potatoes'],
  ['Морковь', 'Carrot'],
  ['Овощной бульон', 'Vegetable broth'],
  ['Огурцы', 'Cucumbers'],
  ['Помидоры', 'Tomatoes'],
  ['Оливковое масло', 'Olive oil'],
  ['Яйца', 'Eggs'],
  ['Молоко', 'Milk'],
  ['Сливочное масло', 'Butter'],
  ['Сметана', 'Sour cream'],
  ['нарежьте', 'cut'],
  ['Обжарьте', 'Sear'],
  ['Подавайте', 'Serve'],
  ['тушите', 'simmer'],
  ['Разогрейте', 'Heat'],
  ['посолите', 'season with salt'],
  ['поперчите', 'pepper'],
  ['отдельное блюдо каталога FridgeMate', 'a standalone dish in the FridgeMate catalog'],
  ['ориентируйтесь на свежие ингредиенты', 'use fresh ingredients'],
  ['время и калории приблизительные', 'time and calories are approximate'],
];

const PHRASES_KK = [
  ['по желанию', 'қалауыңызша'],
  ['по вкусу', 'дәміне қарай'],
  ['Куриное филе', 'Тауық филесі'],
  ['Шампиньоны', 'Шампиньон'],
  ['Лук репчатый', 'Пияз'],
  ['Чеснок', 'Сарымсақ'],
  ['Растительное масло', 'Өсімдік майы'],
  ['Соль и перец', 'Тұз және бұрыш'],
  ['Картофель', 'Картоп'],
  ['Морковь', 'Сәбіз'],
  ['Яйца', 'Жұмыртқа'],
  ['Молоко', 'Сүт'],
  ['Сливочное масло', 'Сары май'],
  ['нарежьте', 'таңыз'],
  ['Обжарьте', 'Қуырыңыз'],
  ['Подавайте', 'Ұсыныңыз'],
  ['тушите', 'қайнатыңыз'],
  ['Разогрейте', 'Қыздырыңыз'],
  ['отдельное блюдо каталога FridgeMate', 'FridgeMate каталогындағы жеке тағам'],
  ['ориентируйтесь на свежие ингредиенты', 'жаңа ингредиенттерді қолданыңыз'],
  ['время и калории приблизительные', 'уақыт пен калория шамамен'],
];

export function translateText(text, lang) {
  if (!text || lang === 'ru') return text;
  const phrases = lang === 'en' ? PHRASES_EN : PHRASES_KK;
  let result = text;
  const sorted = [...phrases].sort((a, b) => b[0].length - a[0].length);
  for (const [ru, tr] of sorted) {
    result = result.split(ru).join(tr);
  }
  return result;
}
