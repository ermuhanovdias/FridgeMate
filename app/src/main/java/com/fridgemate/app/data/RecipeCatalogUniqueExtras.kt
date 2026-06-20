package com.fridgemate.app.data

/**
 * 136 unique extra recipes (no variant suffixes). Combined with 14 manual recipes in [RecipeCatalogSeed] = 150 unique dishes.
 * Titles are pipe-delimited; category is derived from stable index ranges matching the title list order.
 */
object RecipeCatalogUniqueExtras {

    private const val EXTRA_TITLE_PIPE: String =
        "Борщ|Щи|Уха|Солянка|Рассольник|Харчо|Окрошка|Гороховый суп|Щавелевый суп|Суп-лапша|Куриный суп|Рыбный суп|Томатный крем-суп|Грибной крем-суп|Бульон говяжий|Винегрет|Оливье|Селёдка под шубой|Мимоза|Салат романо с анчоусами|Салат с рукколой, грушей и горгонзолой|Капреза|Нисуаз|Табуле|Коул-слоу|Салат с курицей и ананасом|Салат с тунцом|Салат с крабовыми палочками|Салат с фасолью|Салат с киноа|Салат с авокадо|Салат с грушей и сыром|Салат с печенью|Салат с кальмарами|Сырники|Блины|Оладьи|Омлет|Яичница|Гренки|Каша овсяная|Каша гречневая|Каша рисовая|Мюсли|Йогурт-парфейт|Тост с лососем|Шакшука|Запеканка творожная|Смузи-боул|Бутерброды горячие|Вафли|Круассан с начинкой|Плов|Паста карбонара|Паста болоньезе|Лазанья с шпинатом и рикоттой|Ризотто|Жаркое|Гуляш|Бефстроганов|Котлеты|Тефтели|Мясо по-французски|Стейк|Шашлык|Кебаб|Тушёная капуста с мясом|Голубцы|Долма|Чахохбили|Чанахи|Хинкали|Пельмени|Вареники|Манты|Рыба запечённая|Рыба жареная|Котлеты рыбные|Креветки гриль|Мидии в сливках|Кальмары фаршированные|Утка с яблоками|Кролик тушёный|Индейка запечённая|Буженина|Рулет мясной|Корейка запечённая|Бедро фаршированное|Крылышки BBQ|Наггетсы домашние|Курица карри|Курица с ананасом|Свинина в кисло-сладком|Говядина Веллингтон|Бургер домашний|Тако|Буррито|Кесадилья|Фахитас|Энчиладасы|Брускетта|Хумус|Тартинки|Рулетики из баклажанов|Рыбная икра на тостах|Сырная тарелка|Камамбер запечённый|Чесночные гренки|Креветки в кляре|Чипсы из лаваша|Тарталетки с начинкой|Фаршированные яйца|Роллы домашние|Спринг-роллы|Крокеты|Аранчини|Начос с сыром|Пицца четыре сыра|Пицца с морепродуктами|Пирог с мясом|Хачапури по-аджарски|Чебуреки|Самса|Беляш|Пирожки жареные|Пирожки печёные|Мисо-суп|Том ям|Рамен домашний|Фо бо|Фалафель|Фахита куриная|Кускус с овощами|Табуле с нутом|Удон с овощами|Чили кон карне"

    private val extraTitles: List<String> by lazy {
        val list = EXTRA_TITLE_PIPE.split('|')
        require(list.size == 136) { "Expected 136 titles, got ${list.size}" }
        require(list.distinct().size == 136) { "Titles must be unique" }
        list
    }

    private val soupImages = listOf(
        "https://images.unsplash.com/photo-1547592166-23ac45744acd?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1604329760661-e71dc79f8f61?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1476718406336-bb5a9690ee2a?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1543339308-43e59d2b7d52?w=900&auto=format&fit=crop&q=80"
    )
    private val saladImages = listOf(
        "https://images.unsplash.com/photo-1540189549336-e6e99c3679fe?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1505253716369-af6871da3a88?w=900&auto=format&fit=crop&q=80"
    )
    private val breakfastImages = listOf(
        "https://images.unsplash.com/photo-1525351484163-7529414344d8?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1517673400267-0259e07b9c42?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1528207776546-365bb710ee93?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1533089860892-a7c518f67d38?w=900&auto=format&fit=crop&q=80"
    )
    private val mainImages = listOf(
        "https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1598515214220-8dfa154b0d8a?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1574894709910-9642b163674b?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1473093295043-cbdd832c4ffa?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1467007599081-16389facfcf0?w=900&auto=format&fit=crop&q=80"
    )
    private val snackImages = listOf(
        "https://images.unsplash.com/photo-1541529086526-db283c554868?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1572449043416-55f4685c9fc7?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=900&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?w=900&auto=format&fit=crop&q=80"
    )

    private val cuisinePool = listOf(
        "Русская", "Украинская", "Итальянская", "Французская", "Европейская",
        "Средиземноморская", "Американская", "Азиатская"
    )

    private fun ing(name: String, qty: String) = mapOf("name" to name, "quantity" to qty)
    private fun st(n: Int, desc: String) = mapOf("step" to n, "description" to desc)

    /** Index ranges follow the fixed order in [EXTRA_TITLE_PIPE]. */
    private fun categoryAt(index: Int): String = when (index) {
        in 0..14 -> "Супы"
        in 15..34 -> "Салаты"
        in 35..52 -> "Завтраки"
        in 53..99 -> "Основные блюда"
        else -> "Закуски"
    }

    private fun imageFor(category: String, index: Int): String {
        val list = when (category) {
            "Супы" -> soupImages
            "Салаты" -> saladImages
            "Завтраки" -> breakfastImages
            "Закуски" -> snackImages
            else -> mainImages
        }
        return list[index % list.size]
    }

    private fun ingredientsFor(category: String, title: String): List<Map<String, String>> = when (category) {
        "Супы" -> listOf(
            ing("Вода или бульон", "1,5–2 л"),
            ing("Овощи по рецепту", "по вкусу"),
            ing("Соль и перец", "по вкусу"),
            ing("Растительное масло", "1–2 ст. л."),
            ing("Зелень для подачи", "по желанию"),
            ing("Сметана", "по желанию")
        )
        "Салаты" -> listOf(
            ing("Основные овощи/ингредиенты", "по рецепту"),
            ing("Оливковое масло", "2–3 ст. л."),
            ing("Лимонный сок", "по вкусу"),
            ing("Соль и перец", "по вкусу"),
            ing("Зелень", "пучок")
        )
        "Завтраки" -> listOf(
            ing("Яйца", "2–3 шт."),
            ing("Молоко", "100–200 мл"),
            ing("Мука или хлопья", "по рецепту"),
            ing("Сахар / мёд", "по вкусу"),
            ing("Сливочное масло", "1–2 ст. л."),
            ing("Соль", "щепотка")
        )
        "Закуски" -> listOf(
            ing("Основной продукт", "по рецепту"),
            ing("Хлеб или лаваш", "по необходимости"),
            ing("Сыр / соус", "по вкусу"),
            ing("Чеснок и зелень", "по вкусу"),
            ing("Оливковое масло", "1–2 ст. л.")
        )
        else -> listOf(
            ing("Состав для «$title»", "по рецепту"),
            ing("Основной белок", "400–600 г"),
            ing("Лук репчатый", "1 шт."),
            ing("Чеснок", "2–3 зубчика"),
            ing("Овощи гарнир", "по сезону"),
            ing("Масло для жарки", "2 ст. л."),
            ing("Соль, перец, специи", "по вкусу"),
            ing("Зелень", "по желанию")
        )
    }

    private fun stepsFor(category: String, title: String): List<Map<String, Any?>> = when (category) {
        "Супы" -> listOf(
            st(1, "Подготовьте продукты для «$title»: нарежьте овощи, подготовьте бульон или воду."),
            st(2, "Доведите жидкость до кипения, снимайте пену. Добавьте твёрдые овощи и варите до мягкости."),
            st(3, "Введите оставшиеся ингредиенты, проверьте соль и насыщенность бульона."),
            st(4, "Доведите до готовности на слабом или среднем огне, не переваривайте нежные компоненты."),
            st(5, "Дайте супу настояться 5–10 минут под крышкой и подавайте горячим.")
        )
        "Салаты" -> listOf(
            st(1, "Овощи и белок для «$title» вымойте, обсушите и нарежьте в нужной форме."),
            st(2, "Смешайте основу салата, при необходимости слегка посолите и поперчите."),
            st(3, "Приготовьте заправку: масло, сок лимона или йогурт — по вашему вкусу."),
            st(4, "Соедините заправку с салатом, перемешайте и подавайте сразу или охладите.")
        )
        "Завтраки" -> listOf(
            st(1, "Соберите ингредиенты для «$title», разогрейте сковороду или форму."),
            st(2, "Соедините жидкие и сухие компоненты до однородности там, где это нужно."),
            st(3, "Готовьте на среднем огне или в духовке, следя за золотистой корочкой."),
            st(4, "Проверьте готовность, при необходимости досолите и подавайте тёплым.")
        )
        "Закуски" -> listOf(
            st(1, "Подготовьте продукты для «$title»: нарежьте, разогрейте духовку или сковороду."),
            st(2, "Соберите закуску слоями или начините основу по рецепту."),
            st(3, "Доведите до нужной температуры и текстуры (хруст, расплавление сыра и т. д.)."),
            st(4, "Подавайте сразу, пока закуска выглядит аппетитно.")
        )
        else -> listOf(
            st(1, "Подготовьте продукты для «$title»: нарежьте белок и овощи, разогрейте масло."),
            st(2, "Обжарьте или запеките основные компоненты до нужной степени прожарки."),
            st(3, "Добавьте соусы или специи, убавьте огонь и доведите до готовности."),
            st(4, "Проверьте соль и баланс вкуса, при необходимости добавьте кислинку или травы."),
            st(5, "Дайте блюду отдохнуть 2–3 минуты и подавайте с гарниром.")
        )
    }

    fun recipes(): List<Pair<String, Map<String, Any?>>> {
        return extraTitles.mapIndexed { index, title ->
            val id = "recipe_uni_" + (index + 14).toString().padStart(3, '0')
            val category = categoryAt(index)
            val cookTime = 12 + (index * 7) % 95
            val calories = 140 + (index * 19) % 520
            val rating = (4.1 + (index % 9) * 0.09).coerceAtMost(5.0)
            val popular = index % 5 == 0
            val difficulty = if (cookTime > 55) "Средне" else "Легко"
            val cuisine = cuisinePool[index % cuisinePool.size]
            val description =
                "«$title» — отдельное блюдо каталога FridgeMate: ориентируйтесь на свежие ингредиенты; время и калории приблизительные."
            id to mapOf(
                "title" to title,
                "description" to description,
                "image" to imageFor(category, index),
                "cookTime" to cookTime,
                "calories" to calories,
                "difficulty" to difficulty,
                "cuisine" to cuisine,
                "category" to category,
                "rating" to rating,
                "popular" to popular,
                "ingredients" to ingredientsFor(category, title),
                "steps" to stepsFor(category, title)
            )
        }
    }
}
