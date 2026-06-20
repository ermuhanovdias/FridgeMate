# -*- coding: utf-8 -*-
"""Generate FridgeMate defense Word documents (user + admin)."""

from pathlib import Path

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.shared import Pt, Cm
from docx.oxml.ns import qn

OUT_DIR = Path(__file__).resolve().parent.parent / "docs"


def style_doc(doc: Document) -> None:
    section = doc.sections[0]
    section.top_margin = Cm(2)
    section.bottom_margin = Cm(2)
    section.left_margin = Cm(2.5)
    section.right_margin = Cm(1.5)
    normal = doc.styles["Normal"]
    normal.font.name = "Times New Roman"
    normal.font.size = Pt(12)
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")


def add_title(doc: Document, text: str, subtitle: str = "") -> None:
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run(text)
    r.bold = True
    r.font.size = Pt(16)
    r.font.name = "Times New Roman"
    if subtitle:
        p2 = doc.add_paragraph()
        p2.alignment = WD_ALIGN_PARAGRAPH.CENTER
        r2 = p2.add_run(subtitle)
        r2.font.size = Pt(12)
        r2.italic = True


def h1(doc: Document, text: str) -> None:
    doc.add_heading(text, level=1)


def h2(doc: Document, text: str) -> None:
    doc.add_heading(text, level=2)


def h3(doc: Document, text: str) -> None:
    doc.add_heading(text, level=3)


def para(doc: Document, text: str) -> None:
    doc.add_paragraph(text)


def bullet(doc: Document, items: list[str]) -> None:
    for item in items:
        doc.add_paragraph(item, style="List Bullet")


def code(doc: Document, text: str) -> None:
    p = doc.add_paragraph()
    r = p.add_run(text)
    r.font.name = "Consolas"
    r.font.size = Pt(9)


def table(doc: Document, headers: list[str], rows: list[list[str]]) -> None:
    t = doc.add_table(rows=1 + len(rows), cols=len(headers))
    t.style = "Table Grid"
    for i, h in enumerate(headers):
        t.rows[0].cells[i].text = h
    for ri, row in enumerate(rows):
        for ci, val in enumerate(row):
            t.rows[ri + 1].cells[ci].text = val


def build_user_doc() -> Document:
    doc = Document()
    style_doc(doc)
    add_title(
        doc,
        "FridgeMate — объяснительная записка",
        "Часть 1. Пользовательская часть (Android-приложение)",
    )
    doc.add_paragraph()

    h1(doc, "1. Назначение проекта")
    para(
        doc,
        "FridgeMate — информационная система для управления продуктами в холодильнике, "
        "поиска рецептов и ведения списка покупок. Пользовательская часть — Android-мобильное "
        "приложение для конечного пользователя. Администратор управляет каталогом рецептов "
        "через отдельную веб-панель. Обе части используют единую облачную базу данных Firebase Firestore.",
    )

    h1(doc, "2. Функции мобильного приложения")
    table(
        doc,
        ["Функция", "Действие пользователя", "Назначение"],
        [
            ["Авторизация", "Регистрация и вход по email/паролю", "Привязка личных данных к аккаунту"],
            ["Каталог рецептов", "Просмотр ~150 рецептов, категории, рецепт дня", "Быстрый выбор блюда"],
            ["Поиск", "По названию и по ингредиентам", "Найти рецепт из имеющихся продуктов"],
            ["Таңдаулылар", "Сохранение понравившихся рецептов", "Быстрый доступ позже"],
            ["Список покупок", "Добавление ингредиентов из рецепта или вручную", "Планирование покупок"],
            ["Продукты", "Учёт продуктов и срока годности", "Контроль холодильника"],
            ["Профиль", "Имя, язык (kk/ru/en), выход", "Персонализация"],
            ["Случайный рецепт", "Получение случайного блюда", "Помощь при выборе меню"],
        ],
    )

    h1(doc, "3. Технологический стек")
    bullet(
        doc,
        [
            "Kotlin — основной язык Android-приложения.",
            "Jetpack Compose — декларативный UI (экраны без XML).",
            "Navigation Compose — навигация между экранами.",
            "MVVM + Repository — архитектурный паттерн.",
            "Firebase Firestore — NoSQL база данных в облаке.",
            "Firebase Authentication — регистрация и вход.",
            "Firebase Storage — хранение изображений рецептов (URL в Firestore).",
            "Coil — загрузка изображений в интерфейсе.",
            "Gradle — система сборки проекта.",
        ],
    )
    para(doc, "Точка входа: MainActivity.kt — запуск темы, локализации и FridgeMateNavGraph.")

    h1(doc, "4. Архитектура MVVM")
    h2(doc, "4.1. Три слоя")
    bullet(
        doc,
        [
            "View (UI) — Compose-экраны: HomeScreen, SearchScreen, RecipeDetailScreen и др.",
            "ViewModel — бизнес-логика: RecipeViewModel, AuthViewModel, FavoriteViewModel, ShoppingViewModel, ProfileViewModel.",
            "Repository — доступ к Firebase: FirebaseRecipeRepository, FirebaseFavoriteRepository и др.",
        ],
    )
    h2(doc, "4.2. Поток данных")
    para(doc, "Экран → ViewModel → Repository → Firestore → Repository → ViewModel → Экран")
    para(
        doc,
        "UI не обращается к Firebase напрямую — это упрощает тестирование и сопровождение кода.",
    )

    h1(doc, "5. Структура исходного кода")
    code(
        doc,
        "app/src/main/java/com/fridgemate/app/\n"
        "├── data/           — модели (Recipe, Product) и Repository\n"
        "├── ui/screens/     — экраны Compose\n"
        "├── ui/viewmodel/   — ViewModel\n"
        "├── ui/navigation/  — NavGraph, BottomNavBar\n"
        "├── i18n/           — AppStrings, локализация\n"
        "├── MainActivity.kt\n"
        "└── FridgeMateApp.kt",
    )

    h1(doc, "6. Навигация и экраны")
    h2(doc, "6.1. Внешняя навигация (NavGraph.kt)")
    bullet(
        doc,
        [
            "splash — проверка авторизации;",
            "login / register — вход и регистрация;",
            "main — основное приложение с нижним меню;",
            "recipe_detail/{recipeId} — карточка рецепта;",
            "random — случайный рецепт.",
        ],
    )
    h2(doc, "6.2. Нижнее меню (5 вкладок)")
    bullet(
        doc,
        [
            "Home — главная, рецепт дня, популярные рецепты;",
            "Search — поиск по названию и ингредиентам;",
            "Favorites (Таңдаулылар) — сохранённые рецепты;",
            "Shopping — список покупок;",
            "Profile — профиль, смена языка, выход.",
        ],
    )
    h2(doc, "6.3. Дополнительные экраны")
    bullet(
        doc,
        [
            "SplashScreen, LoginScreen, RegisterScreen;",
            "RecipesScreen, RecipeDetailScreen, RandomRecipeScreen;",
            "AddProductScreen, ProductDetailScreen, NotificationsScreen.",
        ],
    )

    h1(doc, "7. Ключевые модули и фрагменты кода")
    h2(doc, "7.1. Модель рецепта — Recipe.kt")
    code(
        doc,
        'data class Recipe(\n'
        '    val id: String = "",\n'
        '    val title: String = "",\n'
        "    val description: String = \"\",\n"
        "    val image: String = \"\",\n"
        "    val cookTime: Int = 0,\n"
        "    val ingredients: List<Ingredient> = emptyList(),\n"
        "    val steps: List<RecipeStep> = emptyList(),\n"
        "    val titleEn: String = \"\", val titleKk: String = \"\",\n"
        "    // ... локализованные поля category, cuisine, ingredients, steps\n"
        ")",
    )

    h2(doc, "7.2. Локализация — RecipeLocale.kt")
    code(
        doc,
        'fun Recipe.forLanguage(languageCode: String): Recipe = when (...) {\n'
        '    "kk" -> copy(title = titleKk.ifBlank { title }, ...)\n'
        '    "en" -> copy(title = titleEn.ifBlank { title }, ...)\n'
        "    else -> this\n"
        "}",
    )
    para(doc, "UI-строки хранятся в AppStrings.kt (kk, ru, en). Смена языка в профиле вызывает recreate().")

    h2(doc, "7.3. Репозиторий рецептов — FirebaseRecipeRepository.kt")
    bullet(
        doc,
        [
            "getRecipes() — Flow + addSnapshotListener, обновление в реальном времени;",
            "getDailyRecipe() — чтение daily_recipe/today;",
            "recordSearchResultClick() — increment clickCount в recipe_search_metrics;",
            "syncRecipeCatalog() — загрузка ~150 рецептов из RecipeCatalogSeed при обновлении версии.",
        ],
    )

    h2(doc, "7.4. Поиск — RecipeSearch.kt")
    para(
        doc,
        "Локальный поиск без отдельного сервера: normalize(), токены, titleScore(), "
        "filterByName(), filterByIngredients() с учётом forLanguage().",
    )

    h2(doc, "7.5. Избранное — FirebaseFavoriteRepository.kt")
    para(doc, "Чтение: favorites where userId == текущий пользователь. Запись: add / delete.")

    h2(doc, "7.6. Список покупок — FirebaseShoppingListRepository.kt")
    para(
        doc,
        "Поля: ingredient, quantity, checked, groupId, recipeTitle. "
        "groupId группирует ингредиенты одного рецепта.",
    )

    h2(doc, "7.7. Продукты — FirebaseProductRepository.kt")
    para(doc, "Коллекция products: name, quantity, unit, expirationDate. getExpiringProducts() для уведомлений.")

    h2(doc, "7.8. Авторизация — AuthViewModel.kt")
    para(doc, "signIn(), register(), signOut() через FirebaseAuthRepository. userId используется во всех личных коллекциях.")

    h1(doc, "8. База данных со стороны пользователя")
    h2(doc, "8.1. Чтение (READ)")
    table(
        doc,
        ["Коллекция", "Доступ", "Назначение"],
        [
            ["recipes", "Все авторизованные", "Каталог, детали, поиск"],
            ["daily_recipe", "Все", "Рецепт дня"],
            ["favorites", "Только свои (userId)", "Избранное"],
            ["shopping_list", "Только свои", "Список покупок"],
            ["products", "Только свои", "Продукты в холодильнике"],
            ["users", "Свой профиль", "Имя, язык, настройки"],
        ],
    )

    h2(doc, "8.2. Запись (WRITE)")
    table(
        doc,
        ["Коллекция", "Операции", "Пример"],
        [
            ["favorites", "add / delete", "Добавил рецепт в избранное"],
            ["shopping_list", "add / update / delete", "Отметил «куплено»"],
            ["products", "add / update / delete", "Добавил продукт с датой"],
            ["users", "update", "Сменил languageCode"],
            ["recipe_search_metrics", "increment clickCount", "Открыл рецепт из поиска"],
            ["recipes", "только seed", "syncRecipeCatalog() при новой версии"],
        ],
    )

    h2(doc, "8.3. Важные принципы")
    bullet(
        doc,
        [
            "Пользователь НЕ редактирует каталог recipes в UI — только читает.",
            "Личные данные изолированы по userId (Firestore Security Rules).",
            "Realtime: SnapshotListener обновляет UI без ручного обновления.",
            "При изменении рецепта админом мобильное приложение получает обновление автоматически.",
        ],
    )

    h1(doc, "9. Сценарий: открытие рецепта из поиска")
    bullet(
        doc,
        [
            "Пользователь вводит запрос в SearchScreen.",
            "RecipeViewModel вызывает RecipeSearch.filterByName().",
            "Нажатие на рецепт → RecipeDetailScreen.",
            "recordSearchResultClick() увеличивает clickCount в recipe_search_metrics.",
            "Администратор видит статистику в Search Rankings админ-панели.",
        ],
    )

    h1(doc, "10. Каталог рецептов (seed)")
    para(
        doc,
        "RecipeCatalogSeed.kt и RecipeCatalogUniqueExtras.kt содержат ~150 рецептов. "
        "syncRecipeCatalog() сравнивает RecipeCatalogSeed.VERSION с app_config/recipes.catalogVersion. "
        "При обновлении версии старые документы удаляются batch-операциями и записываются новые со стабильными ID.",
    )

    h1(doc, "11. Ответы на типичные вопросы комиссии")
    bullet(
        doc,
        [
            "Почему Firebase? — Не нужен свой backend; realtime; быстрый MVP.",
            "Почему MVVM? — Стандарт Android; разделение UI и данных.",
            "Как многоязычность? — AppStrings + поля titleKk/titleEn в Firestore.",
            "Безопасность? — Firebase Auth + Security Rules по userId.",
        ],
    )

    h1(doc, "12. Файлы для демонстрации кода")
    table(
        doc,
        ["Вопрос", "Файл"],
        [
            ["Навигация", "ui/navigation/NavGraph.kt"],
            ["Модель рецепта", "data/Recipe.kt"],
            ["Работа с рецептами", "data/FirebaseRecipeRepository.kt"],
            ["Поиск", "data/RecipeSearch.kt"],
            ["Локализация", "data/RecipeLocale.kt, i18n/AppStrings.kt"],
            ["Вход", "ui/viewmodel/AuthViewModel.kt"],
            ["Избранное", "data/FirebaseFavoriteRepository.kt"],
            ["Список покупок", "data/FirebaseShoppingListRepository.kt"],
            ["Продукты", "data/FirebaseProductRepository.kt"],
            ["Seed каталога", "data/RecipeCatalogSeed.kt"],
        ],
    )

    h1(doc, "13. Сценарий демонстрации на защите (пользовательская часть)")
    bullet(
        doc,
        [
            "Запуск приложения → Splash → Login (или автовход).",
            "Главная: рецепт дня, популярные рецепты.",
            "Поиск: ввести «борщ» или ингредиент → открыть рецепт.",
            "Добавить в избранное (♡) → вкладка Favorites.",
            "Добавить ингредиенты в список покупок → вкладка Shopping.",
            "Профиль: сменить язык на қазақша → проверить UI.",
            "Случайный рецепт (Random).",
        ],
    )

    para(doc, "")
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("— Конец части 1 —")
    r.italic = True
    return doc


def build_admin_doc() -> Document:
    doc = Document()
    style_doc(doc)
    add_title(
        doc,
        "FridgeMate — объяснительная записка",
        "Часть 2. Админ-панель и работа с базой данных",
    )
    doc.add_paragraph()

    h1(doc, "1. Назначение админ-панели")
    para(
        doc,
        "Веб-интерфейс для администратора контента. Позволяет управлять общим каталогом рецептов, "
        "просматривать статистику пользователей и популярность рецептов в поиске. "
        "Мобильное приложение не содержит административных функций — роли разделены.",
    )

    h1(doc, "2. Технологический стек админ-панели")
    bullet(
        doc,
        [
            "React — UI-компоненты.",
            "Vite — сборка и dev-сервер.",
            "React Router — маршрутизация страниц.",
            "Firebase Web SDK — getFirestore, getDocs, setDoc, addDoc, deleteDoc, writeBatch.",
            "Lucide React — иконки.",
            "PreferencesContext — язык и тема админки (localStorage).",
        ],
    )
    para(doc, "Конфигурация: admin-panel/src/config/firebase.js — projectId: fridgemate-e5953, экспорт db.")

    h1(doc, "3. Структура проекта админ-панели")
    code(
        doc,
        "admin-panel/src/\n"
        "├── App.jsx              — маршруты\n"
        "├── config/firebase.js   — подключение Firestore\n"
        "├── components/Layout.jsx — боковое меню\n"
        "├── context/PreferencesContext.jsx\n"
        "├── pages/\n"
        "│   ├── Dashboard.jsx\n"
        "│   ├── Recipes.jsx\n"
        "│   ├── RecipeEditor.jsx\n"
        "│   ├── SearchRankings.jsx\n"
        "│   └── Settings.jsx\n"
        "└── i18n/translations.js",
    )

    h1(doc, "4. Маршруты (App.jsx)")
    table(
        doc,
        ["URL", "Компонент", "Функция"],
        [
            ["/", "Dashboard", "Сводная статистика"],
            ["/recipes", "Recipes", "Список рецептов, удаление"],
            ["/recipes/new", "RecipeEditor", "Создание рецепта"],
            ["/recipes/edit/:id", "RecipeEditor", "Редактирование"],
            ["/search-ranks", "SearchRankings", "Рейтинг по кликам"],
            ["/settings", "Settings", "Пользователи, сброс метрик"],
        ],
    )

    h1(doc, "5. Страницы и логика работы")
    h2(doc, "5.1. Dashboard.jsx")
    para(doc, "Читает из Firestore (только READ, без записи):")
    bullet(
        doc,
        [
            "recipes → количество рецептов;",
            "users → количество пользователей, рост за 30 дней;",
            "recipe_search_metrics → топ рецепт по clickCount.",
        ],
    )
    code(
        doc,
        "const recipesSnapshot = await getDocs(collection(db, 'recipes'));\n"
        "const metricsSnapshot = await getDocs(collection(db, 'recipe_search_metrics'));\n"
        "const usersSnapshot = await getDocs(collection(db, 'users'));",
    )

    h2(doc, "5.2. Recipes.jsx")
    bullet(
        doc,
        [
            "getDocs(collection(db, 'recipes')) — загрузка каталога;",
            "Локальный фильтр по searchTerm;",
            "deleteDoc(doc(db, 'recipes', id)) — удаление рецепта.",
        ],
    )
    para(doc, "После удаления рецепт исчезает и в Android-приложении (realtime listener).")

    h2(doc, "5.3. RecipeEditor.jsx")
    para(doc, "Полный CRUD для рецептов:")
    bullet(
        doc,
        [
            "Создание: addDoc(collection(db, 'recipes'), recipe);",
            "Редактирование: setDoc(doc(db, 'recipes', id), recipe);",
            "Поля: title, description, image, cookTime, calories, category, cuisine, difficulty, "
            "rating, popular, ingredients[], steps[].",
        ],
    )
    code(
        doc,
        "if (isEditing) {\n"
        "  await setDoc(doc(db, 'recipes', id), recipe);\n"
        "} else {\n"
        "  await addDoc(collection(db, 'recipes'), recipe);\n"
        "}\n"
        "navigate('/recipes');",
    )

    h2(doc, "5.4. SearchRankings.jsx")
    para(
        doc,
        "Читает recipe_search_metrics, сортирует по clickCount. "
        "Данные пишет мобильное приложение (recordSearchResultClick). Админ только анализирует.",
    )

    h2(doc, "5.5. Settings.jsx")
    bullet(
        doc,
        [
            "Читает users — таблица зарегистрированных пользователей;",
            "Считает документы в recipes, users, recipe_search_metrics;",
            "Сброс метрик — batch delete в recipe_search_metrics;",
            "Язык/тема админки — localStorage, не Firestore.",
        ],
    )

    h1(doc, "6. База данных со стороны администратора")
    table(
        doc,
        ["Коллекция", "READ", "WRITE", "Комментарий"],
        [
            ["recipes", "Да", "CRUD", "Основная работа админа"],
            ["recipe_search_metrics", "Да", "Сброс", "Аналитика от пользователей"],
            ["users", "Да", "Нет", "Просмотр списка"],
            ["favorites", "Нет", "Нет", "Личные данные"],
            ["shopping_list", "Нет", "Нет", "Личные данные"],
            ["products", "Нет", "Нет", "Личные данные"],
            ["daily_recipe", "Косвенно", "Через seed app", "Рецепт дня"],
            ["app_config", "Косвенно", "Через seed app", "Версия каталога"],
        ],
    )
    para(
        doc,
        "Главный принцип: администратор управляет общим контентом (recipes) и аналитикой, "
        "но не имеет доступа к личным спискам пользователей в типичной конфигурации Security Rules.",
    )

    h1(doc, "7. Связь админ-панели и мобильного приложения")
    bullet(
        doc,
        [
            "Админ создаёт/редактирует рецепт → документ в recipes → пользователь видит в приложении.",
            "Пользователь открывает рецепт из поиска → clickCount++ → админ видит в Search Rankings.",
            "Админ удаляет рецепт → исчезает из каталога у всех пользователей.",
            "Пользователь регистрируется → документ в users → админ видит в Dashboard/Settings.",
        ],
    )

    h1(doc, "8. Общая схема коллекций Firestore")
    table(
        doc,
        ["Коллекция", "Тип", "Кто пишет", "Кто читает"],
        [
            ["recipes", "Общий каталог", "Админ (+ seed из app)", "Все пользователи"],
            ["users", "Профили", "Пользователь (свой)", "Пользователь + админ"],
            ["favorites", "Избранное", "Пользователь", "Только владелец"],
            ["shopping_list", "Покупки", "Пользователь", "Только владелец"],
            ["products", "Продукты", "Пользователь", "Только владелец"],
            ["recipe_search_metrics", "Аналитика", "Пользователь (increment)", "Админ"],
            ["daily_recipe", "Рецепт дня", "Seed из app", "Все"],
            ["app_config", "Метаданные", "Seed из app", "App"],
        ],
    )

    h1(doc, "9. Безопасность")
    para(
        doc,
        "Firestore Security Rules ограничивают доступ: пользователь читает/пишет только документы "
        "со своим userId в favorites, shopping_list, products. Рецепты — чтение для авторизованных, "
        "запись — для администратора. Firebase Authentication обеспечивает идентификацию userId.",
    )

    h1(doc, "10. Запуск админ-панели")
    bullet(
        doc,
        [
            "cd admin-panel",
            "npm install",
            "npm run dev — локальный сервер (обычно http://localhost:5173)",
            "npm run build — сборка для production в папку dist/",
        ],
    )

    h1(doc, "11. Ответы на типичные вопросы комиссии")
    bullet(
        doc,
        [
            "Зачем отдельная админка? — Безопасность, удобные формы на большом экране.",
            "Почему React, а не Android? — Таблицы и CRUD-формы проще в вебе; одна БД Firebase.",
            "Как админ видит популярность? — clickCount из мобильного поиска.",
            "Нужен ли свой сервер? — Нет, только Firebase и статический хостинг для dist/.",
        ],
    )

    h1(doc, "12. Файлы для демонстрации кода")
    table(
        doc,
        ["Назначение", "Файл"],
        [
            ["Маршруты", "admin-panel/src/App.jsx"],
            ["Firebase", "admin-panel/src/config/firebase.js"],
            ["Оболочка", "admin-panel/src/components/Layout.jsx"],
            ["Статистика", "admin-panel/src/pages/Dashboard.jsx"],
            ["Список рецептов", "admin-panel/src/pages/Recipes.jsx"],
            ["Редактор", "admin-panel/src/pages/RecipeEditor.jsx"],
            ["Рейтинг поиска", "admin-panel/src/pages/SearchRankings.jsx"],
            ["Настройки", "admin-panel/src/pages/Settings.jsx"],
            ["Переводы UI", "admin-panel/src/i18n/translations.js"],
        ],
    )

    h1(doc, "13. Сценарий демонстрации на защите (админ-панель)")
    bullet(
        doc,
        [
            "Открыть Dashboard — показать число рецептов и пользователей.",
            "Recipes — найти рецепт, открыть редактирование.",
            "Изменить название/описание → Сохранить → проверить в мобильном приложении.",
            "Search Rankings — показать топ после клика пользователя в поиске.",
            "Settings — список users, счётчики коллекций.",
            "Опционально: создать новый рецепт через /recipes/new.",
        ],
    )

    h1(doc, "14. Экономический контекст (кратко)")
    para(
        doc,
        "Стартовый капитал проекта: 200 000 ₸ (2 человека × 20 000 ₸/мес × 5 мес). "
        "Расходы: Play (12 500), домен, маркетинг, инструменты, резерв. "
        "Окупаемость 200 000 ₸: 8–9 мес. (консервативно), 5–6 мес. (средний сценарий). "
        "Firebase Spark снижает затраты на серверную инфраструктуру.",
    )

    para(doc, "")
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("— Конец части 2 —")
    r.italic = True
    return doc


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    user_path = OUT_DIR / "FridgeMate_Chast1_Polzovatel.docx"
    admin_path = OUT_DIR / "FridgeMate_Chast2_Admin.docx"
    build_user_doc().save(user_path)
    build_admin_doc().save(admin_path)
    print(f"Created: {user_path}")
    print(f"Created: {admin_path}")


if __name__ == "__main__":
    main()
