function ing(name, qty) {
  return { name, quantity: qty };
}

function st(n, desc) {
  return { step: n, description: desc };
}

// Full EN/KK content for curated manual seed recipes (by Firestore document id)
const MANUAL = {
  recipe_chicken_mushroom_cream: {
    en: {
      title: 'Chicken in creamy mushroom sauce',
      description: 'Chicken breast simmered with mushrooms in a creamy sauce with onion and garlic. Pairs well with rice, pasta, or mashed potatoes.',
      ingredients: [
        ing('Chicken breast', '500 g'),
        ing('Mushrooms', '300 g'),
        ing('Cream 20–33%', '200 ml'),
        ing('Onion', '1 pc'),
        ing('Garlic', '3 cloves'),
        ing('Vegetable oil', '2 tbsp'),
        ing('Salt and black pepper', 'to taste'),
        ing('Fresh herbs', 'optional'),
      ],
      steps: [
        st(1, 'Cut the breast into slices or 3–4 cm cubes. Pat dry with paper towels.'),
        st(2, 'Heat oil in a pan over medium heat. Sear chicken until lightly browned, 5–6 minutes.'),
        st(3, 'Add finely chopped onion and garlic, cook 2–3 minutes until onion is translucent.'),
        st(4, 'Add sliced mushrooms and cook 5–6 minutes until excess liquid evaporates.'),
        st(5, 'Pour in cream, season with salt and pepper. Simmer on low 10–12 minutes until sauce thickens.'),
        st(6, 'Taste for salt, adjust if needed. Serve hot.'),
      ],
    },
    kk: {
      title: 'Құйрық гриб соусындағы тауық',
      description: 'Тауық филесі пияз бен сарымсақпен грибтердің сүтті соусында пісіріледі. Күріш, паста немесе пюреге жарасады.',
      ingredients: [
        ing('Тауық филесі', '500 г'),
        ing('Шампиньон', '300 г'),
        ing('Қаймақ 20–33%', '200 мл'),
        ing('Пияз', '1 дана'),
        ing('Сарымсақ', '3 тіс'),
        ing('Өсімдік майы', '2 ас қ.'),
        ing('Тұз және қара бұрыш', 'дәміне қарай'),
        ing('Жаңа көкөністер', 'қалауыңызша'),
      ],
      steps: [
        st(1, 'Филені тілімдерге немесе 3–4 см текшелерге тураңыз. Қағаз сүлгімен кепіртіңіз.'),
        st(2, 'Табада орташа отта майды қыздырыңыз. Тауықты 5–6 минут жеңіл қызарғанша қуырыңыз.'),
        st(3, 'Ұсақ туралған пияз бен сарымсақты қосып, пияз мөлдір болғанша 2–3 минут қуырыңыз.'),
        st(4, 'Туралған грибтерді салып, артық сұйықтық буланғанша 5–6 минут пісіріңіз.'),
        st(5, 'Қаймақты құйып, тұздап, бұрыштаңыз. Аз отта 10–12 минут соус қоюланып, қыздырыңыз.'),
        st(6, 'Тұзды тексеріп, қажет болса түздеңіз. Ыстық ұсыныңыз.'),
      ],
    },
  },
  recipe_greek_salad: {
    en: {
      description: 'Fresh vegetables, olives, red onion and feta with olive oil and oregano — classic taste without store-bought dressing.',
      ingredients: [
        ing('Cucumbers', '2 pcs'),
        ing('Tomatoes', '3 pcs'),
        ing('Bell pepper', '1 pc'),
        ing('Red onion', '½ pc'),
        ing('Pitted olives', '80 g'),
        ing('Feta cheese', '150 g'),
        ing('Olive oil', '4 tbsp'),
        ing('Dried oregano', '1 tsp'),
        ing('Salt and pepper', 'to taste'),
      ],
      steps: [
        st(1, 'Wash and dry vegetables. Cut into large cubes, slice onion into thin half-rings.'),
        st(2, 'Mix cucumbers, tomatoes, pepper and onion in a bowl.'),
        st(3, 'Add olives, oregano, oil, salt and pepper. Toss gently.'),
        st(4, 'Top with crumbled or cubed feta and serve immediately.'),
      ],
    },
    kk: {
      description: 'Жаңа көкөністер, зәйтүн, қызыл пияз және фета зәйтүн майы мен ореганомен — дүкендегісіз классикалық дәм.',
    },
  },
  recipe_classic_borsch: {
    en: {
      description: 'Hearty soup with beetroot, cabbage and beef in a rich broth with tomato tang — no vinegar in the base version.',
    },
    kk: {
      description: 'Қызылша, қырыққабат және сиыр етімен бай сорпа — негізгі нұсқада сірке жоқ.',
    },
  },
};

export function getManualTranslation(recipeId, lang) {
  if (!recipeId || lang === 'ru') return null;
  const entry = MANUAL[recipeId];
  if (!entry) return null;
  return entry[lang] || null;
}
