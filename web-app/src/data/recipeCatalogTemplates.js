function ing(name, qty) {
  return { name, quantity: qty };
}

function st(n, desc) {
  return { step: n, description: desc };
}

const INGREDIENTS = {
  Супы: {
    en: [
      ing('Water or broth', '1.5–2 L'),
      ing('Vegetables per recipe', 'to taste'),
      ing('Salt and pepper', 'to taste'),
      ing('Vegetable oil', '1–2 tbsp'),
      ing('Fresh herbs for serving', 'optional'),
      ing('Sour cream', 'optional'),
    ],
    kk: [
      ing('Су немесе сорпа', '1,5–2 л'),
      ing('Рецепт бойынша көкөністер', 'дәміне қарай'),
      ing('Тұз және бұрыш', 'дәміне қарай'),
      ing('Өсімдік майы', '1–2 ас қ.'),
      ing('Бұрыштауға жаңа көкөністер', 'қалауыңызша'),
      ing('Қаймақ', 'қалауыңызша'),
    ],
  },
  Салаты: {
    en: [
      ing('Main vegetables/ingredients', 'per recipe'),
      ing('Olive oil', '2–3 tbsp'),
      ing('Lemon juice', 'to taste'),
      ing('Salt and pepper', 'to taste'),
      ing('Fresh herbs', '1 bunch'),
    ],
    kk: [
      ing('Негізгі көкөністер/ингредиенттер', 'рецепт бойынша'),
      ing('Зәйтүн майы', '2–3 ас қ.'),
      ing('Лимон шырыны', 'дәміне қарай'),
      ing('Тұз және бұрыш', 'дәміне қарай'),
      ing('Жаңа көкөністер', '1 байлам'),
    ],
  },
  Завтраки: {
    en: [
      ing('Eggs', '2–3 pcs'),
      ing('Milk', '100–200 ml'),
      ing('Flour or oats', 'per recipe'),
      ing('Sugar / honey', 'to taste'),
      ing('Butter', '1–2 tbsp'),
      ing('Salt', 'a pinch'),
    ],
    kk: [
      ing('Жұмыртқа', '2–3 дана'),
      ing('Сүт', '100–200 мл'),
      ing('Ұн немесе жарма', 'рецепт бойынша'),
      ing('Қант / бал', 'дәміне қарай'),
      ing('Сары май', '1–2 ас қ.'),
      ing('Тұз', 'шымшым'),
    ],
  },
  Закуски: {
    en: [
      ing('Main ingredient', 'per recipe'),
      ing('Bread or flatbread', 'as needed'),
      ing('Cheese / sauce', 'to taste'),
      ing('Garlic and herbs', 'to taste'),
      ing('Olive oil', '1–2 tbsp'),
    ],
    kk: [
      ing('Негізгі өнім', 'рецепт бойынша'),
      ing('Нан немесе лаваш', 'қажетіне қарай'),
      ing('Ірімшік / соус', 'дәміне қарай'),
      ing('Сарымсақ және көкөністер', 'дәміне қарай'),
      ing('Зәйтүн майы', '1–2 ас қ.'),
    ],
  },
  'Основные блюда': {
    en: (title) => [
      ing(`Ingredients for «${title}»`, 'per recipe'),
      ing('Main protein', '400–600 g'),
      ing('Onion', '1 pc'),
      ing('Garlic', '2–3 cloves'),
      ing('Side vegetables', 'seasonal'),
      ing('Cooking oil', '2 tbsp'),
      ing('Salt, pepper, spices', 'to taste'),
      ing('Fresh herbs', 'optional'),
    ],
    kk: (title) => [
      ing(`«${title}» үшін ингредиенттер`, 'рецепт бойынша'),
      ing('Негізгі ақуыз', '400–600 г'),
      ing('Пияз', '1 дана'),
      ing('Сарымсақ', '2–3 тіс'),
      ing('Гарнир көкөністері', 'маусымдық'),
      ing('Қуыру майы', '2 ас қ.'),
      ing('Тұз, бұрыш, дәмдеуіштер', 'дәміне қарай'),
      ing('Жаңа көкөністер', 'қалауыңызша'),
    ],
  },
};

const STEPS = {
  Супы: {
    en: (title) => [
      st(1, `Prepare ingredients for «${title}»: chop vegetables, prepare broth or water.`),
      st(2, 'Bring liquid to a boil, skim foam. Add firm vegetables and cook until tender.'),
      st(3, 'Add remaining ingredients, adjust salt and broth richness.'),
      st(4, 'Simmer on low or medium heat without overcooking delicate components.'),
      st(5, 'Let the soup rest 5–10 minutes under a lid and serve hot.'),
    ],
    kk: (title) => [
      st(1, `«${title}» үшін өнімдерді дайындаңыз: көкөністерді тураңыз, сорпа немесе суды дайындаңыз.`),
      st(2, 'Сұйықтықты қайнатыңыз, көбікті алыңыз. Қатты көкөністерді салып, жұмсақ болғанша пісіріңіз.'),
      st(3, 'Қалған ингредиенттерді енгізіп, тұз бен сорпа байлығын тексеріңіз.'),
      st(4, 'Аз отта немесе орташа отта нәзік компоненттерді асырып пісірмей дайындаңыз.'),
      st(5, 'Сорпаны 5–10 минут қақпақпен тұрып, ыстық ұсыныңыз.'),
    ],
  },
  Салаты: {
    en: (title) => [
      st(1, `Wash, dry and cut vegetables and protein for «${title}».`),
      st(2, 'Combine the salad base, season with salt and pepper if needed.'),
      st(3, 'Make dressing: oil, lemon juice or yogurt — to your taste.'),
      st(4, 'Toss with dressing and serve immediately or chill.'),
    ],
    kk: (title) => [
      st(1, `«${title}» үшін көкөністер мен ақуызды жуып, кепіртіп, тураңыз.`),
      st(2, 'Салат негізін араластырып, қажет болса тұздап, бұрыштаңыз.'),
      st(3, 'Соус дайындаңыз: май, лимон шырыны немесе йогурт — дәміңізге қарай.'),
      st(4, 'Соуспен араластырып, бірден немесе салқындатып ұсыныңыз.'),
    ],
  },
  Завтраки: {
    en: (title) => [
      st(1, `Gather ingredients for «${title}», preheat pan or baking dish.`),
      st(2, 'Combine wet and dry components until smooth where needed.'),
      st(3, 'Cook on medium heat or bake until golden.'),
      st(4, 'Check doneness, season if needed and serve warm.'),
    ],
    kk: (title) => [
      st(1, `«${title}» үшін ингредиенттерді жинап, табаны немесе форманы алдын ала қыздырыңыз.`),
      st(2, 'Қажет жерде сұйық және құрғақ компоненттерді біркелкі етіп араластырыңыз.'),
      st(3, 'Орташа отта немесе пеште алтын түске дейін пісіріңіз.'),
      st(4, 'Дайындығын тексеріп, қажет болса тұздап, ыстық ұсыныңыз.'),
    ],
  },
  Закуски: {
    en: (title) => [
      st(1, `Prepare ingredients for «${title}»: chop, preheat oven or pan.`),
      st(2, 'Assemble the snack in layers or fill the base as directed.'),
      st(3, 'Heat until desired texture (crisp, melted cheese, etc.).'),
      st(4, 'Serve immediately while appetizing.'),
    ],
    kk: (title) => [
      st(1, `«${title}» үшін өнімдерді дайындаңыз: тураңыз, пешті немесе табаны қыздырыңыз.`),
      st(2, 'Тағамды қабаттап немесе негізін толтырып жинаңыз.'),
      st(3, 'Қажетті текстураға дейін (қытырлақ, еріген ірімшік және т.б.) қыздырыңыз.'),
      st(4, 'Ыстық ыстығында, тәбетті көрінісінде ұсыныңыз.'),
    ],
  },
  'Основные блюда': {
    en: (title) => [
      st(1, `Prepare ingredients for «${title}»: cut protein and vegetables, heat oil.`),
      st(2, 'Sear or bake main components to desired doneness.'),
      st(3, 'Add sauces or spices, reduce heat and finish cooking.'),
      st(4, 'Taste for salt and balance, add acidity or herbs if needed.'),
      st(5, 'Rest 2–3 minutes and serve with a side.'),
    ],
    kk: (title) => [
      st(1, `«${title}» үшін өнімдерді дайындаңыз: ақуыз бен көкөністерді тураңыз, майды қыздырыңыз.`),
      st(2, 'Негізгі компоненттерді қажетті дайындыққа дейін қуырыңыз немесе пеште пісіріңіз.'),
      st(3, 'Соус немесе дәмдеуіштерді қосып, отты азайтып, пісіруді аяқтаңыз.'),
      st(4, 'Тұз бен дәм балансын тексеріп, қажет болса қышқылдық немесе көкөніс қосыңыз.'),
      st(5, '2–3 минут тұрып, гарнирмен ұсыныңыз.'),
    ],
  },
};

const DESCRIPTION = {
  en: (title) =>
    `«${title}» is a standalone dish in the FridgeMate catalog: use fresh ingredients; time and calories are approximate.`,
  kk: (title) =>
    `«${title}» — FridgeMate каталогындағы жеке тағам: жаңа ингредиенттерді қолданыңыз; уақыт пен калория шамамен.`,
};

export function isCatalogExtra(recipe) {
  if (!recipe) return false;
  if (recipe.id?.startsWith('recipe_uni_')) return true;
  return (recipe.description || '').includes('FridgeMate');
}

export function translateCatalogExtra(recipe, lang, localizedTitle) {
  const category = recipe.category;
  const title = localizedTitle || recipe.title;
  const ingTpl = INGREDIENTS[category];
  const stepTpl = STEPS[category];

  let ingredients = recipe.ingredients;
  if (ingTpl) {
    ingredients = typeof ingTpl[lang] === 'function' ? ingTpl[lang](title) : ingTpl[lang];
  }

  let steps = recipe.steps;
  if (stepTpl?.[lang]) {
    steps = stepTpl[lang](title);
  }

  return {
    description: DESCRIPTION[lang](title),
    ingredients,
    steps,
  };
}
