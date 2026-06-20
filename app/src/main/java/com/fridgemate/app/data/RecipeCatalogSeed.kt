package com.fridgemate.app.data

/**
 * Built-in recipe catalog for Firestore seeding.
 * Bump [VERSION] after any content change to trigger re-sync on devices.
 * Document IDs are stable so favorites can stay consistent across updates when IDs match.
 */
object RecipeCatalogSeed {

    /** 14 curated + 136 unique extras = 150 unique dishes (no variant clones). */
    const val VERSION: Long = 8L

    /** Default daily pick when Firestore daily doc is missing (first catalog entry). */
    const val DEFAULT_DAILY_RECIPE_ID: String = "recipe_chicken_mushroom_cream"

    val recipes: List<Pair<String, Map<String, Any?>>> =
        allManualRecipes() + RecipeCatalogUniqueExtras.recipes()

    private fun ing(name: String, qty: String) = mapOf("name" to name, "quantity" to qty)
    private fun st(n: Int, desc: String) = mapOf("step" to n, "description" to desc)

    private fun allManualRecipes() = listOf(
        recipeChickenMushroomCream(),
        recipeVegetableSoupPuree(),
        recipeGreekSalad(),
        recipeEggsBacon(),
        recipeBeefRamen(),
        recipeBakedOatmealBanana(),
        recipeChickenPotatoBake(),
        recipeMargheritaPizza(),
        recipeClassicBorsch(),
        recipeThinPancakes(),
        recipeCaesarSaladChicken(),
        recipeLasagnaBolognese(),
        recipeAglioOlioPasta(),
        recipePanSearedSalmonAsparagus()
    )

    private fun recipeChickenMushroomCream() = "recipe_chicken_mushroom_cream" to mapOf(
        "title" to "Курица в сливочно-грибном соусе",
        "description" to "Куриное филе тушится со шампиньонами в сливочном соусе с луком и чесноком. Подходит к рису, пасте или картофельному пюре.",
        "image" to "https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 35,
        "calories" to 420,
        "difficulty" to "Легко",
        "cuisine" to "Русская",
        "category" to "Основные блюда",
        "rating" to 4.8,
        "popular" to true,
        "ingredients" to listOf(
            ing("Куриное филе", "500 г"),
            ing("Шампиньоны", "300 г"),
            ing("Сливки 20–33%", "200 мл"),
            ing("Лук репчатый", "1 шт."),
            ing("Чеснок", "3 зубчика"),
            ing("Растительное масло", "2 ст. л."),
            ing("Соль и чёрный перец", "по вкусу"),
            ing("Свежая зелень", "по желанию")
        ),
        "steps" to listOf(
            st(1, "Филе нарежьте ломтиками или кубиком 3–4 см. Обсушите бумажным полотенцем."),
            st(2, "Разогрейте масло на сковороде на среднем огне. Обжарьте курицу до лёгкой корочки, 5–6 минут."),
            st(3, "Добавьте мелко нарезанный лук и чеснок, жарьте 2–3 минуты до прозрачности лука."),
            st(4, "Положите нарезанные грибы, готовьте 5–6 минут, пока не испарится лишняя жидкость."),
            st(5, "Влейте сливки, посолите и поперчите. Тушите на слабом огне 10–12 минут до загустения соуса."),
            st(6, "Попробуйте на соль, при необходимости досолите. Подавайте горячим.")
        )
    )

    private fun recipeVegetableSoupPuree() = "recipe_vegetable_soup_puree" to mapOf(
        "title" to "Овощной суп-пюре",
        "description" to "Нежный крем-суп из картофеля, моркови и лука на овощном бульоне со сливками — без жарки, с насыщенным вкусом.",
        "image" to "https://images.unsplash.com/photo-1547592166-23ac45744acd?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 45,
        "calories" to 190,
        "difficulty" to "Легко",
        "cuisine" to "Европейская",
        "category" to "Супы",
        "rating" to 4.6,
        "popular" to true,
        "ingredients" to listOf(
            ing("Картофель", "400 г"),
            ing("Морковь", "150 г"),
            ing("Лук репчатый", "1 шт."),
            ing("Овощной бульон", "1 л"),
            ing("Сливки 10–20%", "100 мл"),
            ing("Растительное масло", "1 ст. л."),
            ing("Соль и перец", "по вкусу")
        ),
        "steps" to listOf(
            st(1, "Овощи очистите и нарежьте кубиком одинакового размера."),
            st(2, "В кастрюле разогрейте масло, слегка прогрейте лук и морковь 3–4 минуты без зажаривания."),
            st(3, "Добавьте картофель и бульон. Доведите до кипения, убавьте огонь и варите 20–25 минут до мягкости."),
            st(4, "Снимите с огня, измельчите блендером до однородности."),
            st(5, "Влейте сливки, прогрейте 2–3 минуты, не кипятите сильно. Посолите и поперчите.")
        )
    )

    private fun recipeGreekSalad() = "recipe_greek_salad" to mapOf(
        "title" to "Греческий салат",
        "description" to "Свежие овощи, маслины, красный лук и сыр фета с оливковым маслом и орегано — классический вкус без заправки из магазина.",
        "image" to "https://images.unsplash.com/photo-1540189549336-e6e99c3679fe?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 20,
        "calories" to 240,
        "difficulty" to "Легко",
        "cuisine" to "Греческая",
        "category" to "Салаты",
        "rating" to 4.7,
        "popular" to true,
        "ingredients" to listOf(
            ing("Огурцы", "2 шт."),
            ing("Помидоры", "3 шт."),
            ing("Перец болгарский", "1 шт."),
            ing("Красный лук", "½ шт."),
            ing("Маслины без косточек", "80 г"),
            ing("Сыр фета", "150 г"),
            ing("Оливковое масло", "4 ст. л."),
            ing("Сушёное орегано", "1 ч. л."),
            ing("Соль и перец", "по вкусу")
        ),
        "steps" to listOf(
            st(1, "Овощи вымойте и обсушите. Нарежьте крупными кубиками, лук — тонкими полукольцами."),
            st(2, "Смешайте огурцы, помидоры, перец и лук в салатнике."),
            st(3, "Добавьте маслины, орегано, масло, соль и перец. Аккуратно перемешайте."),
            st(4, "Сверху поломайте или нарежьте кубиком фету и сразу подавайте.")
        )
    )

    private fun recipeEggsBacon() = "recipe_eggs_bacon" to mapOf(
        "title" to "Яичница с беконом",
        "description" to "Хрустящий бекон и яйца на сливочном масле на одной сковороде — завтрак за 10 минут.",
        "image" to "https://images.unsplash.com/photo-1525351484163-7529414344d8?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 12,
        "calories" to 380,
        "difficulty" to "Легко",
        "cuisine" to "Американская",
        "category" to "Завтраки",
        "rating" to 4.5,
        "popular" to false,
        "ingredients" to listOf(
            ing("Яйца куриные", "3 шт."),
            ing("Бекон слайсами", "100 г"),
            ing("Сливочное масло", "1 ст. л."),
            ing("Соль и перец", "по вкусу")
        ),
        "steps" to listOf(
            st(1, "Разогрейте сухую сковороду, выложите бекон, жарьте на среднем огне до хруста, переворачивая."),
            st(2, "Бекон переложите на бумагу, лишний жир сковороды слейте, оставьте тонкий слой."),
            st(3, "Добавьте масло, разбейте яйца, жарьте 2–3 минуты до нужной степени желтка."),
            st(4, "Посолите, поперчите, подавайте с беконом рядом.")
        )
    )

    private fun recipeBeefRamen() = "recipe_beef_ramen" to mapOf(
        "title" to "Рамен с говяжьим фаршем",
        "description" to "Домашний вариант: насыщенный бульон с соевым соусом, чесноком и имбирём, лапша и мягкое яйцо.",
        "image" to "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 40,
        "calories" to 580,
        "difficulty" to "Средне",
        "cuisine" to "Японская",
        "category" to "Супы",
        "rating" to 4.8,
        "popular" to true,
        "ingredients" to listOf(
            ing("Говяжий фарш", "350 г"),
            ing("Сухая лапша рамен или яичная лапша", "200 г"),
            ing("Говяжий бульон", "1,2 л"),
            ing("Соевый соус", "3 ст. л."),
            ing("Чеснок", "3 зубчика"),
            ing("Свежий имбирь", "1 ст. л. тёртого"),
            ing("Яйца", "2 шт."),
            ing("Зелёный лук", "2 ст. л. нарезки")
        ),
        "steps" to listOf(
            st(1, "Отдельно отварите яйца 6–7 минут для мягкого желтка, охладите в воде и разрежьте пополам."),
            st(2, "Фарш обжарьте с чесноком и имбирём 5 минут, разбивая комочки."),
            st(3, "Влейте бульон и соевый соус, доведите до кипения и томите на слабом огне 10 минут."),
            st(4, "Лапшу отварите по инструкции на упаковке, откиньте на дуршлаг."),
            st(5, "В миску выложите лапшу, залейте бульоном с фаршем, добавьте яйцо и зелёный лук.")
        )
    )

    private fun recipeBakedOatmealBanana() = "recipe_baked_oatmeal_banana" to mapOf(
        "title" to "Запечённая овсянка с бананом",
        "description" to "Запеканка из овсяных хлопьев с бананом, молоком и мёдом — порционно, можно приготовить с вечера.",
        "image" to "https://images.unsplash.com/photo-1517673400267-0259e07b9c42?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 35,
        "calories" to 310,
        "difficulty" to "Легко",
        "cuisine" to "Американская",
        "category" to "Завтраки",
        "rating" to 4.4,
        "popular" to false,
        "ingredients" to listOf(
            ing("Овсяные хлопья", "200 г"),
            ing("Молоко", "350 мл"),
            ing("Спелые бананы", "2 шт."),
            ing("Яйца", "2 шт."),
            ing("Мёд", "2 ст. л."),
            ing("Корица молотая", "1 ч. л."),
            ing("Соль", "щепотка")
        ),
        "steps" to listOf(
            st(1, "Разомните один банан вилкой, второй нарежьте кружками для верха."),
            st(2, "Смешайте хлопья, молоко, яйца, мёд, корицу, соль и пюре банана."),
            st(3, "Выложите в смазанную маслом форму, сверху — кружки банана."),
            st(4, "Запекайте при 180 °C 25–30 минут до золотистой корочки. Остудите 5 минут и нарежьте.")
        )
    )

    private fun recipeChickenPotatoBake() = "recipe_chicken_potato_bake" to mapOf(
        "title" to "Запеканка с курицей и картофелем",
        "description" to "Слои картофеля, лука и курицы под сметаной и сыром — сытное блюдо на ужин, минимум активного времени у плиты.",
        "image" to "https://images.unsplash.com/photo-1598515214220-8dfa154b0d8a?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 85,
        "calories" to 480,
        "difficulty" to "Средне",
        "cuisine" to "Русская",
        "category" to "Основные блюда",
        "rating" to 4.6,
        "popular" to true,
        "ingredients" to listOf(
            ing("Куриные бёдра без кости", "600 г"),
            ing("Картофель", "600 г"),
            ing("Лук репчатый", "2 шт."),
            ing("Сметана 20%", "200 г"),
            ing("Твёрдый сыр", "120 г"),
            ing("Соль, перец, паприка", "по вкусу"),
            ing("Растительное масло", "1 ст. л.")
        ),
        "steps" to listOf(
            st(1, "Курицу нарежьте крупными кусками, картофель и лук — тонкими кольцами или полукольцами."),
            st(2, "Форму смажьте маслом. Выложите слои: картофель, соль и перец, лук, курица, паприка — повторите."),
            st(3, "Сверху распределите сметану и натёртый сыр."),
            st(4, "Накройте фольгой, запекайте при 180 °C 50 минут, затем без фольги ещё 15–20 минут до румяной корочки.")
        )
    )

    private fun recipeMargheritaPizza() = "recipe_margherita_pizza" to mapOf(
        "title" to "Пицца Маргарита",
        "description" to "Тонкое тесто, томатный соус, моцарелла и свежий базилик после выпечки — классика Неаполя в домашней версии.",
        "image" to "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 50,
        "calories" to 520,
        "difficulty" to "Средне",
        "cuisine" to "Итальянская",
        "category" to "Основные блюда",
        "rating" to 4.9,
        "popular" to true,
        "ingredients" to listOf(
            ing("Тесто для пиццы (готовое или своё)", "280 г"),
            ing("Томатный соус пассата", "120 г"),
            ing("Моцарелла", "180 г"),
            ing("Оливковое масло", "2 ст. л."),
            ing("Свежий базилик", "несколько листьев"),
            ing("Соль", "щепотка")
        ),
        "steps" to listOf(
            st(1, "Разогрейте духовку максимально (230–250 °C), противень прогрейте, если позволяет тесто."),
            st(2, "Раскатайте тесто тонко, переложите на пергамент или противень."),
            st(3, "Смажьте соусом, посолите слегка, выложите кусочки моцареллы, сбрызните маслом."),
            st(4, "Выпекайте 10–14 минут до пузырьков и румяных краёв."),
            st(5, "Сразу выложите базилик и подавайте.")
        )
    )

    private fun recipeClassicBorsch() = "recipe_classic_borsch" to mapOf(
        "title" to "Борщ классический",
        "description" to "Наваристый суп со свёклой, капустой и говядиной на наваристом бульоне с кислинкой томата — без уксуса в базовом варианте.",
        "image" to "https://images.unsplash.com/photo-1604329760661-e71dc79f8f61?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 120,
        "calories" to 320,
        "difficulty" to "Средне",
        "cuisine" to "Украинская",
        "category" to "Супы",
        "rating" to 4.9,
        "popular" to true,
        "ingredients" to listOf(
            ing("Говядина на бульон", "400 г"),
            ing("Вода", "2 л"),
            ing("Свёкла", "1 шт."),
            ing("Капуста белокочанная", "200 г"),
            ing("Картофель", "3 шт."),
            ing("Морковь", "1 шт."),
            ing("Лук репчатый", "1 шт."),
            ing("Томатная паста", "2 ст. л."),
            ing("Растительное масло", "3 ст. л."),
            ing("Чеснок", "2 зубчика"),
            ing("Соль и перец", "по вкусу"),
            ing("Сметана для подачи", "по желанию")
        ),
        "steps" to listOf(
            st(1, "Мясо залейте холодной водой, доведите до кипения, снимите пену, варите на слабом огне 60–70 минут."),
            st(2, "Достаньте мясо, нарежьте кубиком. В бульон положите нарезанный картофель, варите 15 минут."),
            st(3, "Отдельно на сковороде обжарьте лук и морковь, добавьте тёртую свёклу и томатную пасту, тушите 8–10 минут."),
            st(4, "Введите зажарку в суп, добавьте нашинкованную капусту, варите 10 минут."),
            st(5, "Верните мясо, добавьте чеснок, посолите, проварите 5 минут. Подавайте со сметаной.")
        )
    )

    private fun recipeThinPancakes() = "recipe_thin_pancakes" to mapOf(
        "title" to "Тонкие блинчики на молоке",
        "description" to "Эластичные блины на молоке и яйцах с небольшим количеством сахара — для начинки или со сметаной.",
        "image" to "https://images.unsplash.com/photo-1528207776546-365bb710ee93?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 35,
        "calories" to 280,
        "difficulty" to "Легко",
        "cuisine" to "Русская",
        "category" to "Завтраки",
        "rating" to 4.7,
        "popular" to true,
        "ingredients" to listOf(
            ing("Молоко", "500 мл"),
            ing("Яйца", "2 шт."),
            ing("Пшеничная мука", "200 г"),
            ing("Сахар", "2 ст. л."),
            ing("Соль", "½ ч. л."),
            ing("Растительное масло", "2 ст. л. + для смазывания сковороды")
        ),
        "steps" to listOf(
            st(1, "Взбейте яйца с сахаром и солью, влейте половину молока и муку порциями, размешайте без комков."),
            st(2, "Долейте остальное молоко и масло, оставьте тесто на 15–20 минут при комнатной температуре."),
            st(3, "Разогрейте сковороду, смажьте маслом тонким слоем, вылейте половник теста, распределите по дну."),
            st(4, "Жарьте по 30–40 секунд с каждой стороны до золотистого цвета, складывайте стопкой.")
        )
    )

    private fun recipeCaesarSaladChicken() = "recipe_caesar_salad_chicken" to mapOf(
        "title" to "Салат Цезарь с курицей",
        "description" to "Романо или айсберг, обжаренное куриное филе, пармезан и сухарики с домашней йогуртовой заправкой вместо сырых яиц.",
        "image" to "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 30,
        "calories" to 420,
        "difficulty" to "Легко",
        "cuisine" to "Американская",
        "category" to "Салаты",
        "rating" to 4.6,
        "popular" to true,
        "ingredients" to listOf(
            ing("Куриное филе", "300 г"),
            ing("Салат романо или айсберг", "1 кочан"),
            ing("Пармезан", "40 г"),
            ing("Белый хлеб для сухариков", "2 ломтика"),
            ing("Натуральный йогурт", "3 ст. л."),
            ing("Горчица зернистая", "1 ч. л."),
            ing("Чеснок", "1 зубчик"),
            ing("Лимонный сок", "1 ст. л."),
            ing("Оливковое масло", "3 ст. л."),
            ing("Соль и перец", "по вкусу")
        ),
        "steps" to listOf(
            st(1, "Филе посолите, поперчите, обжарьте на масле до готовности, остудите и нарежьте полосками."),
            st(2, "Хлеб нарежьте кубиком, подсушите на сухой сковороде или в духовке до хруста."),
            st(3, "Заправка: смешайте йогурт, горчицу, тёртый чеснок, лимонный сок, 2 ст. л. масла."),
            st(4, "Листья нарежьте, смешайте с частью заправки, добавьте курицу, сухарики, пармезан и оставшуюся заправку.")
        )
    )

    private fun recipeLasagnaBolognese() = "recipe_lasagna_bolognese" to mapOf(
        "title" to "Лазанья болоньезе",
        "description" to "Слои листов лазаньи с мясным соусом из говяжьего фарша, томатами и соусом бешамель, запечённые до золотистой корочки.",
        "image" to "https://images.unsplash.com/photo-1574894709910-9642b163674b?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 90,
        "calories" to 560,
        "difficulty" to "Средне",
        "cuisine" to "Итальянская",
        "category" to "Основные блюда",
        "rating" to 4.8,
        "popular" to true,
        "ingredients" to listOf(
            ing("Сухие листы лазаньи", "9 шт."),
            ing("Смесь говяжьего и свиного фарша", "500 г"),
            ing("Томатная пассата", "400 г"),
            ing("Лук", "1 шт."),
            ing("Чеснок", "2 зубчика"),
            ing("Молоко", "500 мл"),
            ing("Сливочное масло", "40 г"),
            ing("Пшеничная мука", "40 г"),
            ing("Твёрдый сыр", "100 г"),
            ing("Оливковое масло", "2 ст. л."),
            ing("Соль, перец, сушёный базилик", "по вкусу")
        ),
        "steps" to listOf(
            st(1, "Мясной соус: обжарьте фарш с луком и чесноком, добавьте пассату, базилик, тушите 25–30 минут до густоты."),
            st(2, "Бешамель: растопите масло, добавьте муку, прогрейте 1 минуту, влейте молоко взбивая венчиком, доведите до загустения, посолите."),
            st(3, "Форма: слой болоньез, листы лазаньи, болоньез, бешамель — повторите 2–3 раза, завершите соусами и сыром."),
            st(4, "Запекайте под фольгой при 180 °C 35 минут, затем без фольги 10–15 минут до корочки. Остудите 10 минут перед нарезкой.")
        )
    )

    private fun recipeAglioOlioPasta() = "recipe_aglio_olio_pasta" to mapOf(
        "title" to "Паста с чесноком и оливковым маслом (аглио э олио)",
        "description" to "Спагетти в ароматном масле с чесноком и острым перцем — быстрое итальянское блюдо без сливок.",
        "image" to "https://images.unsplash.com/photo-1473093295043-cbdd832c4ffa?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 20,
        "calories" to 420,
        "difficulty" to "Легко",
        "cuisine" to "Итальянская",
        "category" to "Основные блюда",
        "rating" to 4.5,
        "popular" to false,
        "ingredients" to listOf(
            ing("Спагетти", "320 г"),
            ing("Оливковое масло extra virgin", "80 мл"),
            ing("Чеснок", "6 зубчиков"),
            ing("Сушёный острый перец чили", "щепотка"),
            ing("Соль для воды и вкуса", "по вкусу"),
            ing("Петрушка", "пучок")
        ),
        "steps" to listOf(
            st(1, "Отварите пасту в подсоленной воде до состояния аль денте, оставьте ½ стакана воды от пасты."),
            st(2, "Чеснок нарежьте ломтиками, разогрейте масло на сковороде на среднем огне, слегка зарумяньте чеснок."),
            st(3, "Добавьте чили, выложите откинутую пасту, влейте немного воды от пасты, перемешайте 1 минуту."),
            st(4, "Снимите с огня, посолите, добавьте рубленую петрушку и сразу подавайте.")
        )
    )

    private fun recipePanSearedSalmonAsparagus() = "recipe_pan_salmon_asparagus" to mapOf(
        "title" to "Лосось со спаржей на сковороде",
        "description" to "Филе лосося с хрустящей корочкой и нежной серединой, спаржа с лимоном — лёгкий ужин за 25 минут.",
        "image" to "https://images.unsplash.com/photo-1467007599081-16389facfcf0?w=900&auto=format&fit=crop&q=80",
        "cookTime" to 25,
        "calories" to 440,
        "difficulty" to "Легко",
        "cuisine" to "Скандинавская",
        "category" to "Основные блюда",
        "rating" to 4.7,
        "popular" to true,
        "ingredients" to listOf(
            ing("Филе лосося без кожи или с кожей", "500 г"),
            ing("Спаржа", "300 г"),
            ing("Оливковое масло", "3 ст. л."),
            ing("Лимон", "½ шт."),
            ing("Чеснок", "2 зубчика"),
            ing("Соль и перец", "по вкусу"),
            ing("Сливочное масло", "1 ст. л.")
        ),
        "steps" to listOf(
            st(1, "Лосось разрежьте на порции, обсушите, посолите и поперчите за 10 минут до готовки."),
            st(2, "На среднем огне разогрейте масло, выложите лосось кожей вниз (если есть), жарьте 4 минуты до корочки."),
            st(3, "Переверните, добавьте сливочное масло и чеснок, полейте рыбу 3–4 минуты до нужной степени прожарки."),
            st(4, "Спаржу обжарьте на другой сковороде или рядом 5–6 минут с солью и соком лимона."),
            st(5, "Подавайте лосось со спаржей и долькой лимона.")
        )
    )
}
