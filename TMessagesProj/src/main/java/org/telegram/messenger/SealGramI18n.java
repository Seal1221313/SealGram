/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.telegram.messenger;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Localized strings for SealGram-specific screens and helper dialogs.
 * Index order: English, Russian, Ukrainian, Kazakh.
 */
public final class SealGramI18n {
    private static final Map<String, String[]> STRINGS = new HashMap<>();

    static {
        add("HubVersionPrefix", "Version ", "Версия ", "Версія ", "Нұсқа ");
        add("HubHeaderCategories", "Categories", "Разделы", "Категорії", "Бөлімдер");
        add("HubGeneral", "General", "Общие", "Загальні", "Жалпы");
        add("HubAppearance", "Appearance", "Внешний вид", "Вигляд", "Көрініс");
        add("HubChats", "Chats", "Чаты", "Чати", "Чаттар");
        add("HubVoiceToText", "Voice to text", "Голос в текст", "Голос у текст", "Дауысты мәтінге айналдыру");
        add("HubAutoReply", "Auto-reply", "Автоответчик", "Автовідповідач", "Автоматты жауап");
        add("GhostDelay", "Delayed sending", "Отложенная отправка", "Відкладене надсилання", "Кешіктіріп жіберу");
        add("GhostDelayDesc", "In ghost mode, messages are scheduled about 12 seconds ahead, so you can leave before they are delivered. They sit in the scheduled list until sent.", "В режиме призрака сообщения планируются примерно на 12 секунд вперёд, чтобы ты успел выйти до доставки. До отправки они лежат в списке запланированных.", "У режимі привида повідомлення плануються приблизно на 12 секунд уперед, щоб ти встиг вийти до доставки. До надсилання вони лежать у списку запланованих.", "Елес режимінде хабарламалар шамамен 12 секундқа жоспарланады, жеткізілгенге дейін шығып үлгересіз. Жіберілгенше олар жоспарланғандар тізімінде тұрады.");
        add("StyleTitle", "Fonts and themes", "Шрифт и темы", "Шрифт і теми", "Қаріп және тақырыптар");
        add("FontHeader", "Font", "Шрифт", "Шрифт", "Қаріп");
        add("FontUse", "Custom font", "Свой шрифт", "Власний шрифт", "Өз қарпім");
        add("FontUseDesc", "Applies your font file to the whole app after a restart.", "Применяет твой файл шрифта ко всему приложению после перезапуска.", "Застосовує твій файл шрифту до всього застосунку після перезапуску.", "Қаріп файлыңызды қайта іске қосқаннан кейін бүкіл қолданбаға қолданады.");
        add("FontPick", "Choose font file (.ttf / .otf)", "Выбрать файл шрифта (.ttf / .otf)", "Обрати файл шрифту (.ttf / .otf)", "Қаріп файлын таңдау (.ttf / .otf)");
        add("FontReset", "Reset font", "Сбросить шрифт", "Скинути шрифт", "Қарпті қалпына келтіру");
        add("FontApplied", "Saved. Restart the app to apply the font.", "Сохранено. Перезапусти приложение, чтобы применить шрифт.", "Збережено. Перезапусти застосунок, щоб застосувати шрифт.", "Сақталды. Қарыпті қолдану үшін қолданбаны қайта іске қосыңыз.");
        add("FontInvalid", "Could not read this font file.", "Не удалось прочитать этот файл шрифта.", "Не вдалося прочитати цей файл шрифту.", "Бұл қаріп файлын оқу мүмкін болмады.");
        add("ThemeHeader", "Create your own theme", "Создай свою тему", "Створи свою тему", "Өз тақырыбыңызды жасаңыз");
        add("ThemeAccent", "Accent color", "Акцентный цвет", "Акцентний колір", "Акцент түсі");
        add("ThemeBackground", "Background color", "Цвет фона", "Колір фону", "Фон түсі");
        add("ThemeBubble", "Outgoing bubble color", "Цвет исходящих сообщений", "Колір вихідних повідомлень", "Шығыс хабарлама түсі");
        add("ThemeApply", "Create and apply theme", "Создать и применить тему", "Створити та застосувати тему", "Тақырыпты жасап қолдану");
        add("ThemeApplied", "Theme applied", "Тема применена", "Тему застосовано", "Тақырып қолданылды");
        add("ThemeFailed", "Could not create the theme", "Не удалось создать тему", "Не вдалося створити тему", "Тақырыпты жасау мүмкін болмады");
        add("ThemeHex", "Color as #RRGGBB", "Цвет в формате #RRGGBB", "Колір у форматі #RRGGBB", "Түс #RRGGBB пішімінде");
        add("ThemeInvalidColor", "Invalid color", "Неверный цвет", "Невірний колір", "Қате түс");
        add("ThemeNote", "Pick three colors and tap Create. The theme is saved with your other themes in Telegram’s theme list.", "Выбери три цвета и нажми «Создать». Тема сохранится среди других тем в списке тем.", "Обери три кольори й натисни «Створити». Тема збережеться серед інших тем у списку тем.", "Үш түсті таңдап, «Жасау» түймесін басыңыз. Тақырып басқа тақырыптармен бірге сақталады.");
        add("HubPerf", "Performance mode", "Режим производительности", "Режим продуктивності", "Өнімділік режимі");
        add("HubPerfDesc", "Turns off heavy animations and effects for a faster, smoother app on weaker devices.", "Отключает тяжёлые анимации и эффекты, чтобы приложение работало быстрее и плавнее на слабых устройствах.", "Вимикає важкі анімації та ефекти, щоб застосунок працював швидше й плавніше на слабких пристроях.", "Әлсіз құрылғыларда қолданба жылдамырақ әрі тегіс жұмыс істеуі үшін ауыр анимациялар мен эффектілерді өшіреді.");
        add("KeepDeleted", "Keep deleted messages", "Сохранять удалённые сообщения", "Зберігати видалені повідомлення", "Жойылған хабарларды сақтау");
        add("KeepDeletedDesc", "When someone deletes a message for everyone, it stays on this device with a 🗑 mark, together with its real photo, video or file. Self-destructing media and secret chats are never kept. Stored only locally.", "Когда кто-то удаляет сообщение у всех, оно остаётся на этом устройстве с отметкой 🗑 вместе с настоящим фото, видео или файлом. Самоуничтожающиеся медиа и секретные чаты не сохраняются. Хранится только локально.", "Коли хтось видаляє повідомлення в усіх, воно лишається на цьому пристрої з позначкою 🗑 разом із справжнім фото, відео чи файлом. Медіа, що самознищуються, і секретні чати не зберігаються. Зберігається лише локально.", "Біреу хабарламаны бәріне жойғанда, ол нақты фотосы, бейнесі немесе файлымен бірге осы құрылғыда 🗑 белгісімен қалады. Өздігінен жойылатын медиа және құпия чаттар сақталмайды. Тек жергілікті сақталады.");
        add("KeepMediaDesc", "Copy the genuine photo, video frame and document bytes before Telegram wipes them. Only files already cached on this device can be saved; the archive is capped at 512 MB and the oldest media is removed first.", "Копировать настоящие байты фото, кадр видео и документов до того, как Telegram их удалит. Сохраняются только уже загруженные на устройство файлы; архив ограничен 512 МБ, самые старые медиа удаляются первыми.", "Копіювати справжні байти фото, кадр відео й документів до того, як Telegram їх видалить. Зберігаються лише вже завантажені на пристрій файли; архів обмежений 512 МБ, найстаріші медіа видаляються першими.", "Telegram жоймас бұрын нақты фото, бейне кадры және құжат байттарын көшіреді. Тек осы құрылғыда жүктелген файлдар сақталады; мұрағат 512 МБ-пен шектеледі, ең ескі медиа бірінші жойылады.");
        add("KeepMediaCount", "%1$d media files", "%1$d медиафайлов", "%1$d медіафайлів", "%1$d медиафайл");
        add("KeepDatabase", "Local database", "Локальная база", "Локальна база", "Жергілікті дерекқор");
        add("KeepMedia", "Photos, videos and files", "Фото, видео и файлы", "Фото, відео та файли", "Фото, бейне және файлдар");
        add("KeepOpenMedia", "Tap to open", "Нажми, чтобы открыть", "Торкнись, щоб відкрити", "Ашу үшін түртіңіз");
        add("KeepNoViewer", "No app on this device can open this file.", "На этом устройстве нет приложения для этого файла.", "На цьому пристрої немає застосунку для цього файлу.", "Бұл құрылғыда бұл файлды ашатын қолданба жоқ.");
        add("DeletedTitle", "Deleted messages", "Удалённые сообщения", "Видалені повідомлення", "Жойылған хабарлар");
        add("KeepWhat", "What to keep", "Что сохранять", "Що зберігати", "Нені сақтау");
        add("KeepText", "Text", "Текст", "Текст", "Мәтін");
        add("KeepPhotos", "Photos", "Фото", "Фото", "Фотолар");
        add("KeepVoice", "Voice messages", "Голосовые", "Голосові", "Дауыстық хабарлар");
        add("KeepStorage", "Storage", "Хранение", "Зберігання", "Сақтау");
        add("KeepDays", "Keep for", "Хранить", "Зберігати", "Сақтау мерзімі");
        add("KeepDaysN", "%1$d d", "%1$d дн.", "%1$d дн.", "%1$d күн");
        add("KeepClear", "Delete all saved now", "Удалить все сохранённые сейчас", "Видалити всі збережені зараз", "Барлық сақталғанды қазір жою");
        add("KeepClearConfirm", "Delete all saved deleted messages from this device?", "Удалить все сохранённые удалённые сообщения с этого устройства?", "Видалити всі збережені видалені повідомлення з цього пристрою?", "Осы құрылғыдан сақталған барлық жойылған хабарларды жою керек пе?");
        add("KeepBgHeader", "Background", "Фон", "Фон", "Фон");
        add("KeepBg", "Run in background", "Работать в фоне", "Працювати у фоні", "Фонда жұмыс істеу");
        add("KeepBgDesc", "Keeps a small service running so deletions are saved even when the app is closed. This is Telegram’s Keep-Alive service and shows a notification. Turn it off to save battery. On Xiaomi/Redmi also allow autostart and remove battery limits.", "Держит маленькую службу, чтобы удалённые сообщения сохранялись и при закрытом приложении. Это служба Keep-Alive Telegram, она показывает уведомление. Выключи, чтобы экономить батарею. На Xiaomi/Redmi ещё разреши автозапуск и сними ограничения батареи.", "Тримає невелику службу, щоб видалені повідомлення зберігалися й при закритому застосунку. Це служба Keep-Alive Telegram, вона показує сповіщення. Вимкни, щоб економити батарею. На Xiaomi/Redmi ще дозволь автозапуск і зніми обмеження батареї.", "Қолданба жабық болғанда да жойылған хабарлар сақталуы үшін шағын қызметті жұмыс істетеді. Бұл Telegram-ның Keep-Alive қызметі, хабарландыру көрсетеді. Батареяны үнемдеу үшін өшіріңіз. Xiaomi/Redmi-де автоқосылуға рұқсат беріп, батарея шектеулерін алыңыз.");
        add("KeepLook", "Appearance", "Оформление", "Оформлення", "Көрініс");
        add("KeepTrash", "Trash icon", "Значок корзины", "Значок кошика", "Себет белгішесі");
        add("KeepTrashDesc", "Shows a trash icon next to the time of saved deleted messages.", "Показывает значок корзины рядом со временем у сохранённых удалённых сообщений.", "Показує значок кошика поруч із часом у збережених видалених повідомленнях.", "Сақталған жойылған хабарлардың уақытының жанында себет белгішесін көрсетеді.");
        add("KeepTrashColor", "Trash icon color", "Цвет корзины", "Колір кошика", "Себет түсі");
        add("KeepMsgColor", "Deleted message text color", "Цвет текста удалённых сообщений", "Колір тексту видалених повідомлень", "Жойылған хабар мәтінінің түсі");
        add("KeepColorDefault", "Default", "По умолчанию", "За замовчуванням", "Әдепкі");
        add("KeepAutostart", "Autostart", "Автозапуск", "Автозапуск", "Автоқосылу");
        add("KeepAutostartDesc", "Only if you turn it on: after the phone restarts or SealGram updates, the background service starts by itself and restarts if the system stops it, so deletions are saved even if you never open the app. It only keeps the connection to Telegram for this feature, uses some battery and shows a permanent notification. Nothing is sent anywhere else. Turn it off to stop it completely.", "Только если ты включишь: после перезагрузки телефона или обновления SealGram фоновая служба запускается сама и перезапускается, если система её остановит, поэтому удалённые сохраняются, даже если ты не открываешь приложение. Она лишь держит соединение с Telegram для этой функции, немного расходует батарею и показывает постоянное уведомление. Ничего никуда больше не отправляется. Выключи, чтобы остановить полностью.", "Лише якщо ти ввімкнеш: після перезавантаження телефона чи оновлення SealGram фонова служба запускається сама й перезапускається, якщо система її зупинить, тому видалені зберігаються, навіть якщо ти не відкриваєш застосунок. Вона лише тримає з’єднання з Telegram для цієї функції, трохи витрачає батарею й показує постійне сповіщення. Нічого більше нікуди не надсилається. Вимкни, щоб зупинити повністю.", "Тек сіз қоссаңыз: телефон қайта қосылғаннан немесе SealGram жаңартылғаннан кейін фондық қызмет өзі іске қосылады және жүйе тоқтатса, қайта қосылады, сондықтан қолданбаны ашпасаңыз да жойылғандар сақталады. Ол осы функция үшін Telegram-мен байланысты ғана ұстап тұрады, батареяны аздап жұмсайды және тұрақты хабарландыру көрсетеді. Басқа ешқайда ештеңе жіберілмейді. Толық тоқтату үшін өшіріңіз.");
        add("KeepNotifTitle", "SealGram is running in the background", "SealGram работает в фоне", "SealGram працює у фоні", "SealGram фонда жұмыс істеп тұр");
        add("KeepNotifText", "Saving deleted messages. Turn it off in the mod settings.", "Сохраняет удалённые сообщения. Выключается в настройках мода.", "Зберігає видалені повідомлення. Вимикається в налаштуваннях мода.", "Жойылған хабарларды сақтайды. Мод баптауларында өшіріледі.");
        add("KeepMore", "More", "Ещё", "Ще", "Тағы");
        add("EditHistory", "Edit history", "История изменений", "Історія змін", "Өзгерту тарихы");
        add("EditHistoryDesc", "Keeps earlier versions of messages that others edit (up to 10 per message, for the same number of days as saved deleted messages). Open a message’s menu to see them. Stored only on this device; off by default.", "Сохраняет прежние версии сообщений, которые другие редактируют (до 10 на сообщение, на тот же срок, что и удалённые). Смотри в меню сообщения. Хранится только на этом устройстве; по умолчанию выключено.", "Зберігає попередні версії повідомлень, які редагують інші (до 10 на повідомлення, на той самий термін, що й видалені). Дивись у меню повідомлення. Зберігається лише на цьому пристрої; за замовчуванням вимкнено.", "Басқалар өңдеген хабарлардың алдыңғы нұсқаларын сақтайды (хабарға 10-ға дейін, жойылғандармен бірдей мерзімге). Хабар мәзірінен қараңыз. Тек осы құрылғыда сақталады; әдепкіде өшірулі.");
        add("HubLazyArchive", "Load archive only when opened", "Грузить архив только при открытии", "Вантажити архів лише при відкритті", "Мұрағатты тек ашқанда жүктеу");
        add("HubLazyArchiveDesc", "Skips fetching archived chats from the server at startup, so Telegram starts faster. They load when you open the archive.", "Не загружает архивные чаты с сервера при запуске, чтобы Telegram стартовал быстрее. Они подгрузятся, когда откроешь архив.", "Не завантажує архівні чати із сервера під час запуску, щоб Telegram стартував швидше. Вони підвантажаться, коли відкриєш архів.", "Іске қосылғанда мұрағатталған чаттарды серверден жүктемейді, сондықтан Telegram тезірек іске қосылады. Мұрағатты ашқанда жүктеледі.");
        add("GhostDelayWait", "Send delay", "Задержка отправки", "Затримка надсилання", "Жіберу кідірісі");
        add("SecN", "%1$d s", "%1$d с", "%1$d с", "%1$d с");
        add("LogTitle", "Deleted and edited", "Удалённые и изменённые", "Видалені та змінені", "Жойылған және өзгертілген");
        add("LogDeleted", "Deleted messages", "Удалённые сообщения", "Видалені повідомлення", "Жойылған хабарлар");
        add("LogEdited", "Edited messages", "Изменённые сообщения", "Змінені повідомлення", "Өзгертілген хабарлар");
        add("LogEmpty", "Nothing saved yet. Turn the options on in “Keep deleted messages”.", "Пока ничего не сохранено. Включи опции в «Сохранять удалённые сообщения».", "Поки нічого не збережено. Увімкни опції в «Зберігати видалені повідомлення».", "Әзірге ештеңе сақталмаған. «Жойылған хабарларды сақтау» ішінде опцияларды қосыңыз.");
        add("LogClearEdits", "Clear edit history", "Очистить историю изменений", "Очистити історію змін", "Өзгерту тарихын тазалау");
        add("KeepOpenChat", "Open chat", "Открыть чат", "Відкрити чат", "Чатты ашу");
        add("VoiceInRound", "In round videos", "В кружках", "У кружечках", "Дөңгелек бейнелерде");
        add("VoiceInRoundDesc", "Change your voice when recording round videos.", "Менять голос при записи кружков.", "Змінювати голос під час запису кружечків.", "Дөңгелек бейне жазғанда дауысты өзгерту.");
        add("HubHideStories", "Hide stories bar", "Скрыть панель историй", "Сховати панель історій", "Тарихтар жолағын жасыру");
        add("HubHideStoriesDesc", "Removes the stories row above the chat list.", "Убирает ряд историй над списком чатов.", "Прибирає ряд історій над списком чатів.", "Чаттар тізімінің үстіндегі тарихтар қатарын жояды.");
        add("HubHidePremium", "Hide Premium promos", "Скрыть рекламу Premium", "Сховати рекламу Premium", "Premium жарнамасын жасыру");
        add("HubHidePremiumDesc", "Hides Premium upsell prompts and badges in the interface.", "Скрывает предложения Premium в интерфейсе.", "Ховає пропозиції Premium в інтерфейсі.", "Интерфейстегі Premium ұсыныстарын жасырады.");
        add("HubConfirmCall", "Confirm before calling", "Подтверждать звонок", "Підтверджувати дзвінок", "Қоңырау алдында растау");
        add("HubConfirmCallDesc", "Ask before starting an audio or video call.", "Спрашивать перед началом аудио- или видеозвонка.", "Питати перед початком аудіо- чи відеодзвінка.", "Аудио немесе бейне қоңырау алдында сұрау.");
        add("CallConfirmTitle", "Start call?", "Начать звонок?", "Почати дзвінок?", "Қоңырау шалу керек пе?");
        add("CallConfirmText", "Do you really want to call?", "Точно позвонить?", "Точно зателефонувати?", "Шынымен қоңырау шалу керек пе?");
        add("CallConfirmYes", "Call", "Позвонить", "Зателефонувати", "Қоңырау шалу");
        add("VoiceTitle", "Voice changer", "Изменение голоса", "Зміна голосу", "Дауысты өзгерту");
        add("VoiceOff", "Off", "Выключено", "Вимкнено", "Өшірулі");
        add("VoiceDeep", "Deep voice", "Низкий голос", "Низький голос", "Жуан дауыс");
        add("VoiceHigh", "High voice", "Высокий голос", "Високий голос", "Жіңішке дауыс");
        add("VoiceChipmunk", "Chipmunk", "Бурундук", "Бурундук", "Тиін");
        add("VoiceMonster", "Monster", "Монстр", "Монстр", "Құбыжық");
        add("VoiceRobot", "Robot", "Робот", "Робот", "Робот");
        add("VoiceAlien", "Alien", "Пришелец", "Прибулець", "Келімсек");
        add("VoiceInCalls", "In calls", "В звонках", "У дзвінках", "Қоңырауларда");
        add("VoiceInCallsDesc", "Change your voice during calls.", "Менять голос во время звонков.", "Змінювати голос під час дзвінків.", "Қоңырау кезінде дауысты өзгерту.");
        add("VoiceInMessages", "In voice messages", "В голосовых", "У голосових", "Дауыстық хабарларда");
        add("VoiceInMessagesDesc", "Change your voice when recording voice messages.", "Менять голос при записи голосовых.", "Змінювати голос під час запису голосових.", "Дауыстық хабар жазғанда дауысты өзгерту.");
        add("VoiceNote", "Works only on your outgoing voice. Pitch shifting is simple and may sound slightly synthetic.", "Работает только на твоём исходящем голосе. Сдвиг тона простой, звук может быть слегка синтетическим.", "Працює лише на твоєму вихідному голосі. Зсув тону простий, звук може бути трохи синтетичним.", "Тек шығыс дауысыңызға әсер етеді.");
        add("HubGhostPrivacy", "Ghost and privacy", "Призрак и приватность", "Привид і приватність", "Көрінбейтін режим және құпиялылық");
        add("HubOther", "Other", "Другое", "Інше", "Басқа");
        add("HubChatTranslation", "Chat translation", "Перевод чатов", "Переклад чатів", "Чаттарды аудару");
        add("HubLinks", "Links", "Ссылки", "Посилання", "Сілтемелер");
        add("HubChannel", "Channel", "Канал", "Канал", "Арна");
        add("HubWebsite", "Website", "Сайт", "Вебсайт", "Веб-сайт");
        add("HubTelegramServices", "Telegram services", "Сервисы Telegram", "Сервіси Telegram", "Telegram қызметтері");
        add("HubOpen", "Open", "Открыть", "Відкрити", "Ашу");
        add("TelegramPremium", "Telegram Premium", "Telegram Premium", "Telegram Premium", "Telegram Premium");
        add("TelegramBusiness", "Telegram Business", "Telegram Business", "Telegram Business", "Telegram Business");
        add("HubChangesRestart", "Some changes apply after restarting the chat or app.", "Часть изменений применится после перезапуска чата или приложения.", "Частина змін застосовується після перезапуску чату або застосунку.", "Кейбір өзгерістер чатты немесе қолданбаны қайта іске қосқаннан кейін қолданылады.");
        add("HubBlockAds", "Block ads", "Блокировать рекламу", "Блокувати рекламу", "Жарнаманы бұғаттау");
        add("HubBlockAdsDesc", "Sponsored messages in channels, bots and search", "Спонсируемые сообщения в каналах, ботах и поиске", "Спонсоровані повідомлення в каналах, ботах і пошуку", "Арналардағы, боттардағы және іздеудегі демеушілік хабарламалар");
        add("HubHidePhone", "Hide my number in profile", "Скрывать мой номер в профиле", "Сховати мій номер у профілі", "Профильде нөмірімді жасыру");
        add("HubHidePhoneDesc", "Only on this device", "Только на этом устройстве", "Лише на цьому пристрої", "Тек осы құрылғыда");
        add("HubProfileInfo", "ID, registration date and DC", "ID, дата регистрации и DC", "ID, дата реєстрації та DC", "ID, тіркелген күні және DC");
        add("HubProfileInfoDesc", "Show a line in the user's profile", "Строка в профиле пользователя", "Рядок у профілі користувача", "Пайдаланушы профилінде көрсету");
        add("HubNoRound", "Do not abbreviate numbers", "Не сокращать числа", "Не округлювати числа", "Сандарды қысқартпау");
        add("HubNoRoundDesc", "Show 1,234 instead of 1.2K", "Показывать 1 234 вместо 1,2K", "Показувати 1,234 замість 1.2K", "1,2K орнына 1 234 көрсету");
        add("HubNoUnarchive", "Disable swipe to unarchive", "Отключить свайп для разархивации", "Без свайпу для розархівації", "Архивтен шығару үшін сырғытуды өшіру");
        add("HubNoUnarchiveDesc", "Disable chat swiping in the archive", "Отключить свайп чатов в архиве", "Вимкнути свайп чатів в архіві", "Архивтегі чаттарды сырғытуды өшіру");
        add("HubNoDividers", "Remove separators", "Убрать разделители", "Прибрати роздільники", "Бөлгіштерді алып тастау");
        add("HubNoDividersDesc", "In settings lists and search", "В списках настроек и поиска", "У списках налаштувань і пошуку", "Параметрлер мен іздеу тізімдерінде");
        add("HubHideShare", "Hide the Share button", "Скрыть кнопку «Поделиться»", "Сховати кнопку «Поділитися»", "«Бөлісу» түймесін жасыру");
        add("HubHideShareDesc", "Next to messages in channels", "Рядом с сообщениями в каналах", "Біля повідомлень у каналах", "Арналардағы хабарламалардың жанында");
        add("HubHideKeyboardScroll", "Hide keyboard when scrolling", "Скрывать клавиатуру при прокрутке", "Ховати клавіатуру під час прокручування", "Сырғытқанда пернетақтаны жасыру");
        add("HubNoNextChannel", "Do not switch to the next channel", "Не переходить к следующему каналу", "Не переходити до наступного каналу", "Келесі арнаға өтпеу");
        add("HubNoNextChannelDesc", "Disable channel switching while scrolling", "Отключить переключение при прокрутке", "Вимкнути перехід під час прокручування", "Сырғыту кезінде арна ауысуын өшіру");
        add("HubCommaAfterMention", "Comma after mentions", "Запятая после упоминания", "Кома після згадки", "Еске алудан кейін үтір");
        add("HubCommaAfterMentionDesc", "Use @username, instead of @username", "Использовать @username, вместо @username", "Використовувати @username, замість @username", "@username орнына @username, пішімін қолдану");
        add("HubCircularVideos", "Round video messages", "Видеокружки", "Кругові відео", "Дөңгелек бейнехабарлар");
        add("HubHoldToSave", "Hold to save", "Удерживай, чтобы сохранить", "Утримуй, щоб зберегти", "Сақтау үшін басып тұрыңыз");
        add("HubVoiceToTextNote", "Recognition runs on this device: the voice message is not played or uploaded for transcription. Tap the transcript button beside a voice message to show text in the chat. Internet is needed only for the one-time model download.", "Распознавание выполняется на устройстве: голосовое не воспроизводится и не отправляется на распознавание. Нажми кнопку текста рядом с голосовым, чтобы увидеть текст прямо в чате. Интернет нужен только для однократной загрузки модели.", "Розпізнавання виконується на пристрої: голосове не відтворюється й не надсилається для розпізнавання. Натисни кнопку тексту біля голосового, щоб побачити текст у чаті. Інтернет потрібен лише для одноразового завантаження моделі.", "Тану құрылғыда орындалады: дауыстық хабарлама ойнатылмайды және тану үшін жіберілмейді. Мәтінді чатта көру үшін дауыстық хабарламаның жанындағы мәтін түймесін басыңыз. Интернет модельді бір рет жүктеу үшін ғана қажет.");
        add("HubAutoReplyNote", "Works while SealGram is running and connected. It sends one reply per period of inactivity. Bots, Telegram service chats and deleted accounts are ignored.", "Работает, пока SealGram запущен и подключён к сети. За один период отсутствия отправляется один ответ. Боты, служебные чаты Telegram и удалённые аккаунты игнорируются.", "Працює, поки SealGram запущений і підключений до мережі. За один період неактивності надсилається одна відповідь. Боти, службові чати Telegram і видалені акаунти ігноруються.", "SealGram іске қосылып, желіге қосылғанда жұмыс істейді. Әр әрекетсіздік кезеңінде бір жауап жібереді. Боттар, Telegram қызметтік чаттары және жойылған аккаунттар еленбейді.");
        add("HubOneTapText", "Transcribe with one tap", "Текст одним нажатием", "Текст одним дотиком", "Бір түртумен мәтінге айналдыру");
        add("HubOneTapTextDesc", "The voice-message transcript button shows text directly in chat without playing audio", "Кнопка расшифровки рядом с голосовым сразу покажет текст в чате, не запуская аудио", "Кнопка розпізнавання біля голосового одразу покаже текст у чаті, не запускаючи аудіо", "Дауыстық хабарлама жанындағы мәтін түймесі аудионы ойнатпай-ақ мәтінді чатта көрсетеді");
        add("HubVoiceMenu", "Offline transcription in voice menu", "Офлайн-расшифровка в меню голосовых", "Пункт у меню голосових", "Дауыстық хабарлама мәзіріндегі офлайн тану");
        add("HubVoiceMenuDesc", "Add “Recognize text (offline)” to the message menu; no Premium required", "Добавляет «Распознать текст (офлайн)» в меню сообщения; Premium не требуется", "Додає «Розпізнати текст (офлайн)» до меню повідомлення; Premium не потрібен", "Хабарлама мәзіріне «Мәтінді офлайн тану» пәрменін қосады; Premium қажет емес");
        add("HubRecognitionModel", "Recognition model", "Модель распознавания", "Модель розпізнавання", "Тану моделі");
        add("HubModelLoading", "Downloading model…", "Загружается модель…", "Завантажується модель…", "Модель жүктелуде…");
        add("HubModelReady", "Model “%1$s” is ready. Tap the transcript button beside a voice message; audio will not play.", "Модель «%1$s» готова. Нажми кнопку текста рядом с голосовым — аудио не будет воспроизводиться.", "Модель «%1$s» готова. Натисни кнопку тексту біля голосового — аудіо не відтворюватиметься.", "«%1$s» моделі дайын. Дауыстық хабарлама жанындағы мәтін түймесін басыңыз — аудио ойнатылмайды.");
        add("HubChooseModel", "Choose a language below. The model is downloaded once and then works offline.", "Выбери язык ниже. Модель нужна один раз и далее работает офлайн.", "Обери мову нижче. Модель потрібна лише один раз і далі працює офлайн.", "Төменнен тілді таңдаңыз. Модель бір рет жүктеледі де, кейін офлайн жұмыс істейді.");
        add("HubSelected", "Selected", "Выбрано", "Обрано", "Таңдалған");
        add("HubInstalled", "Installed", "Установлено", "Встановлено", "Орнатылған");
        add("HubModelDownloadFailed", "Model download failed", "Не удалось загрузить модель", "Не вдалося завантажити модель", "Модельді жүктеу сәтсіз аяқталды");
        add("CommonOK", "OK", "ОК", "Гаразд", "Жарайды");
        add("CommonSave", "Save", "Сохранить", "Зберегти", "Сақтау");
        add("CommonCancel", "Cancel", "Отмена", "Скасувати", "Бас тарту");
        add("HubTranslationNote", "Telegram's built-in real-time translation processes new messages in eligible chats. Automatic translation of an entire chat requires Telegram Premium. Individual message translation can be enabled separately.", "Встроенный перевод Telegram автоматически переводит новые сообщения в подходящих чатах. Автоперевод всего чата требует Telegram Premium. Перевод отдельных сообщений можно включить отдельно.", "Вбудований переклад Telegram автоматично перекладає нові повідомлення у відповідних чатах. Автопереклад усього чату потребує Telegram Premium. Переклад окремих повідомлень можна ввімкнути окремо.", "Telegram-ның кіріктірілген аудармасы қолжетімді чаттардағы жаңа хабарламаларды автоматты аударады. Бүкіл чатты автоматты аудару үшін Telegram Premium қажет. Жеке хабарламаларды аударуды бөлек қосуға болады.");
        add("HubRealTimeTranslation", "Real-time chat translation", "Автоперевод чатов в реальном времени", "Автопереклад чатів у реальному часі", "Чаттарды нақты уақытта автоматты аудару");
        add("HubRealTimeTranslationDesc", "Show Telegram's native translation bar in chats where the feature is available", "Показывать штатную панель перевода в чатах, где функция доступна", "Показувати штатну панель перекладу в чатах, де функція доступна", "Функция қолжетімді чаттарда Telegram аударма жолағын көрсету");
        add("HubTranslateIndividual", "Translate individual messages", "Перевод отдельных сообщений", "Переклад окремих повідомлень", "Жеке хабарламаларды аудару");
        add("HubTranslateIndividualDesc", "Enable the translation button in the message menu where Telegram allows it", "Включить перевод в меню сообщения там, где Telegram его разрешает", "Увімкнути переклад у меню повідомлення там, де Telegram це дозволяє", "Telegram рұқсат еткен жерде хабарлама мәзіріндегі аударманы қосу");
        add("HubPremiumRequiredTitle", "Telegram Premium required", "Требуется Telegram Premium", "Потрібен Telegram Premium", "Telegram Premium қажет");
        add("HubPremiumRequiredMessage", "Telegram requires an active Premium subscription for automatic translation of entire chats. Open the official Telegram purchase screen to subscribe.", "Для автоперевода всего чата Telegram требует активную подписку Premium. Открой официальный экран Telegram, чтобы оформить подписку.", "Для автоперекладу всього чату Telegram потребує активну підписку Premium. Відкрий офіційний екран Telegram, щоб оформити підписку.", "Бүкіл чатты автоматты аудару үшін Telegram белсенді Premium жазылымын талап етеді. Жазылым алу үшін Telegram-ның ресми төлем экранын ашыңыз.");
        add("HubMessages", "Messages", "Сообщения", "Повідомлення", "Хабарламалар");
        add("HubPreviewCaption", "This is how the other person will see it", "Так это увидит собеседник", "Так це побачить співрозмовник", "Мұны әңгімелесуші осылай көреді");
        add("HubAutoReplyBubble", "auto-reply", "автоответ", "автовідповідь", "автожауап");
        add("HubChangeText", "Change text", "Изменить текст", "Змінити текст", "Мәтінді өзгерту");
        add("HubWhenReply", "When to reply", "Когда отвечать", "Коли відповідати", "Қашан жауап беру");
        add("HubIfAwayFor", "If I'm away for more than", "Если меня нет больше", "Якщо мене немає понад", "Мен болмаған уақыт");
        add("HubWhoNot", "Who should not receive replies", "Кому не отвечать", "Кому не відповідати", "Кімге жауап бермеу керек");
        add("HubMyContacts", "My contacts", "Моим контактам", "Моїм контактам", "Контактілерім");
        add("HubMyContactsDesc", "Reply only to people who are not in contacts", "Отвечать только незнакомым", "Відповідати лише незнайомим", "Тек контактілерде жоқ адамдарға жауап беру");
        add("HubRemove", "Remove", "Убрать", "Прибрати", "Жою");
        add("HubAddExclusion", "Add exception", "Добавить исключение", "Додати виключення", "Ерекшелік қосу");
        add("HubEditAutoReplyText", "Auto-reply text", "Текст автоответа", "Текст автовідповіді", "Автожауап мәтіні");
        add("HubMinutes", "min", "мин", "хв", "мин");
        add("Delay15Minutes", "15 minutes", "15 минут", "15 хвилин", "15 минут");
        add("Delay30Minutes", "30 minutes", "30 минут", "30 хвилин", "30 минут");
        add("Delay1Hour", "1 hour", "1 час", "1 година", "1 сағат");
        add("Delay3Hours", "3 hours", "3 часа", "3 години", "3 сағат");
        add("Delay6Hours", "6 hours", "6 часов", "6 годин", "6 сағат");
        add("Delay12Hours", "12 hours", "12 часов", "12 годин", "12 сағат");
        add("Delay24Hours", "24 hours", "24 часа", "24 години", "24 сағат");
        add("AutoReplyDefault", "I'm currently unavailable. I'll reply as soon as I can.", "Сейчас меня нет на связи. Отвечу, как смогу.", "Зараз мене немає на зв'язку. Відповім, щойно зможу.", "Қазір байланыста емеспін. Қолым босаған соң жауап беремін.");
        add("UnitMb", "MB", "МБ", "МБ", "МБ");
        add("SttLangUkrainianEasy", "Ukrainian (small)", "Украинский (компактная модель)", "Українська (легка)", "Українша (шағын модель)");
        add("SttLangUkrainianAccurate", "Ukrainian (more accurate)", "Украинский (точнее)", "Українська (точніша)", "Українша (дәлірек)");
        add("SttLangRussian", "Russian", "Русский", "Російська", "Орыс тілі");
        add("SttLangEnglish", "English", "Английский", "Англійська", "Ағылшын тілі");
        add("SttLangPolish", "Polish", "Польский", "Польська", "Поляк тілі");
        add("SttLangGerman", "German", "Немецкий", "Німецька", "Неміс тілі");
        add("SttNoInternet", "No internet connection", "Нет подключения к интернету", "Немає підключення до інтернету", "Интернетке қосылым жоқ");
        add("SttHttpError", "The server returned HTTP %1$d", "Сервер вернул код HTTP %1$d", "Сервер повернув код HTTP %1$d", "Сервер HTTP %1$d кодын қайтарды");
        add("SttWrongRemoteSize", "The downloaded file has an invalid size", "Загруженный файл имеет неправильный размер", "Завантажений файл має неправильний розмір", "Жүктелген файлдың өлшемі дұрыс емес");
        add("SttDownloading", "Downloading: %1$s", "Загрузка: %1$s", "Завантаження: %1$s", "Жүктелуде: %1$s");
        add("SttDownloadInterrupted", "Download was interrupted", "Загрузка прервана", "Завантаження перервано", "Жүктеу үзілді");
        add("SttFileTooSmall", "The downloaded file is too small", "Загруженный файл слишком маленький", "Завантажений файл замалий", "Жүктелген файл тым кішкентай");
        add("SttCheckingArchive", "Checking archive…", "Проверка архива…", "Перевірка архіву…", "Мұрағат тексерілуде…");
        add("SttArchiveMissingModel", "The archive does not contain the model", "В архиве нет модели", "Архів не містить моделі", "Мұрағатта модель жоқ");
        add("SttUnpacking", "Extracting model…", "Распаковка…", "Розпакування…", "Модель шығарылуда…");
        add("SttModelIncomplete", "The model was not fully extracted", "Модель распакована не полностью", "Модель розпакувалась не повністю", "Модель толық шығарылмады");
        add("SttCheckingModel", "Checking model…", "Проверка модели…", "Перевірка моделі…", "Модель тексерілуде…");
        add("SttSaveFailed", "Could not save the model", "Не удалось сохранить модель", "Не вдалося зберегти модель", "Модельді сақтау мүмкін болмады");
        add("SttErrorPrefix", "Error: ", "Ошибка: ", "Помилка: ", "Қате: ");
        add("SttModelInstalled", "Model installed", "Модель установлена", "Модель встановлено", "Модель орнатылды");
        add("SttDialogTitle", "Voice to text", "Голос в текст", "Голос у текст", "Дауысты мәтінге айналдыру");
        add("SttModelNotInstalled", "The “%1$s” model is not installed yet (%2$s MB, one-time download). Open settings?", "Модель «%1$s» ещё не установлена (%2$s МБ, один раз). Открыть настройки?", "Модель «%1$s» ще не встановлена (%2$s МБ, один раз). Відкрити налаштування?", "«%1$s» моделі әлі орнатылмаған (%2$s МБ, бір рет жүктеледі). Параметрлерді ашу керек пе?");
        add("SttOpen", "Open", "Открыть", "Відкрити", "Ашу");
        add("SttNotFoundLocalVoice", "Could not find a local voice-message file. If it is downloaded, try again; otherwise download the audio in the chat.", "Не найден локальный файл голосового. Если он уже загружен, попробуй ещё раз; иначе загрузи аудио в чате.", "Не знайшов локальний файл голосового. Якщо він уже завантажений, спробуй ще раз; інакше завантаж аудіо в чаті.", "Дауыстық хабарламаның жергілікті файлы табылмады. Ол жүктелген болса, қайта көріңіз; әйтпесе чатта аудионы жүктеңіз.");
        add("SttRecognitionBusy", "Recognition is already running", "Распознавание уже выполняется", "Розпізнавання вже виконується", "Тану қазір орындалып жатыр");
        add("SttRecognizing", "Recognizing…", "Распознаю…", "Розпізнаю…", "Танылуда…");
        add("SttModelNotFoundStorage", "The model was not found in SealGram storage", "Модель не найдена в хранилище SealGram", "Модель не знайдена у сховищі SealGram", "Модель SealGram жадында табылмады");
        add("SttRecognitionFailed", "Could not recognize: %1$s", "Не удалось распознать: %1$s", "Не вдалося розпізнати: %1$s", "Тану мүмкін болмады: %1$s");
        add("SttLanguageUndetected", "Could not recognize the language", "Не удалось распознать речь", "Мову не розпізнано", "Сөйлеу тілі анықталмады");
        add("SttRecognizedText", "Recognized text", "Распознанный текст", "Розпізнаний текст", "Танылған мәтін");
        add("SttCopy", "Copy", "Копировать", "Копіювати", "Көшіру");
        add("SttOfflineTitle", "Offline recognition", "Офлайн-распознавание", "Офлайн-розпізнавання", "Офлайн тану");
        add("SttInlineModelNotFound", "Model “%1$s” was not found. Open SealGram → “Voice to text” and tap the language to install it once.", "Модель «%1$s» не найдена. Открой SealGram → «Голос в текст» и нажми на язык, чтобы установить модель.", "Модель «%1$s» не знайдена. Відкрий SealGram → «Голос у текст» і натисни мову, щоб установити її один раз.", "«%1$s» моделі табылмады. SealGram → «Дауысты мәтінге айналдыру» бөлімін ашып, тілді басып, модельді бір рет орнатыңыз.");
        add("SttUnderstand", "Got it", "Понятно", "Зрозуміло", "Түсінікті");
        add("SttAudioNotFound", "No audio file was found in local storage. Download the voice message in chat and tap the button again.", "Аудиофайл не найден в локальном хранилище. Загрузи голосовое в чате и нажми кнопку ещё раз.", "Аудіофайл не знайдено в локальному сховищі. Завантаж голосове в чаті й натисни кнопку ще раз.", "Жергілікті жадтан аудио табылмады. Дауыстық хабарламаны чатта жүктеп, түймені қайта басыңыз.");
        add("SttAnotherModelLoading", "Another model is already downloading", "Уже загружается другая модель", "Вже завантажується інша модель", "Басқа модель жүктеліп жатыр");
        add("SttAudioTrackMissing", "No audio track", "Нет аудиодорожки", "Немає аудіодоріжки", "Аудиожол жоқ");
        add("SttAudioEmpty", "Audio is empty", "Аудио пустое", "Порожнє аудіо", "Аудио бос");

        add("HubDisclaimer", "SealGram is an unofficial client and is not affiliated with Telegram.", "SealGram — неофициальный клиент, не связанный с Telegram.", "SealGram — неофіційний клієнт, не пов'язаний з Telegram.", "SealGram — Telegram-мен байланысы жоқ бейресми клиент.");
        add("PrivacyTitle", "Ghost mode and privacy", "Режим призрака и приватность", "Привид і приватність", "Көрінбейтін режим және құпиялылық");
        add("PrivacyGhostMode", "Ghost mode", "Режим призрака", "Режим привида", "Көрінбейтін режим");
        add("PrivacyGhostModeDesc", "Hide online status, typing and read receipts. Telegram may still reveal some activity.", "Скрывает онлайн, набор текста и прочтение. Telegram всё равно может показывать часть активности.", "Не показує онлайн, друк і прочитання повідомлень. Telegram може частково видавати активність.", "Желіде болуды, теруді және оқылғаны туралы белгіні жасырады. Telegram кейбір белсенділікті бәрібір көрсете алады.");
        add("PrivacyHideOnline", "Hide online status", "Скрыть статус «в сети»", "Приховати онлайн", "Желіде күйін жасыру");
        add("PrivacyHideOnlineDesc", "Do not update the online status.", "Не обновлять статус «в сети».", "Не оновлювати статус «у мережі».", "«Желіде» күйін жаңартпау.");
        add("PrivacyHideTyping", "Hide “typing…” status", "Скрыть статус «печатает…»", "Приховати «друкує…»", "«Теріп жатыр…» күйін жасыру");
        add("PrivacyHideTypingDesc", "Do not send typing status.", "Не отправлять статус набора текста.", "Не надсилати статус набору тексту.", "Теру күйін жібермеу.");
        add("PrivacyHideRead", "Do not mark messages as read", "Не отмечать сообщения прочитанными", "Не позначати повідомлення прочитаними", "Хабарламаларды оқылған деп белгілемеу");
        add("PrivacyHideReadDesc", "Do not send read receipts.", "Не отправлять подтверждения прочтения.", "Не надсилати підтвердження прочитання.", "Оқылғаны туралы растауды жібермеу.");
        add("PrivacyHidePhone", "Hide my number in profile", "Скрыть мой номер в профиле", "Сховати мій номер у профілі", "Профильде нөмірімді жасыру");
        add("PrivacyHidePhoneDesc", "This only affects this device; Telegram privacy settings are unchanged.", "Только на этом устройстве; настройки приватности Telegram не меняются.", "Лише на цьому пристрої; налаштування приватності Telegram не змінюються.", "Тек осы құрылғыда; Telegram құпиялылық параметрлері өзгермейді.");
        add("ObjectRegistration", "Registration: ~%1$s (approximate)", "Регистрация: ~%1$s (примерно)", "Реєстрація: ~%1$s (орієнтовно)", "Тіркелуі: ~%1$s (шамамен)");
        add("ObjectUnknown", "unknown", "неизвестно", "невідомо", "белгісіз");
        add("ObjectIdLine", "ID: %1$d%2$s  ·  %3$s", "ID: %1$d%2$s  ·  %3$s", "ID: %1$d%2$s  ·  %3$s", "ID: %1$d%2$s  ·  %3$s");
        add("ObjectTapToCopy", "tap to copy", "нажми, чтобы скопировать", "торкнись, щоб скопіювати", "көшіру үшін түртіңіз");
        add("ObjectInspectorTitle", "Object information", "Информация об объекте", "Інформація про об'єкт", "Нысан туралы ақпарат");
        add("ObjectCopyJson", "Copy JSON", "Копировать JSON", "Копіювати JSON", "JSON көшіру");
        add("ObjectCopyId", "Copy ID", "Копировать ID", "Копіювати ID", "ID көшіру");
        add("ObjectClose", "Close", "Закрыть", "Закрити", "Жабу");
        add("MessageMediaOther", "Text / other", "Текст / другое", "Текст / інше", "Мәтін / басқа");
        add("MediaRoundVideo", "Round video", "Видеокружок", "Кругове відео", "Дөңгелек бейне");
        add("MediaVoice", "Voice message", "Голосовое", "Голосове", "Дауыстық хабарлама");
        add("MediaLocation", "Location", "Геолокация", "Геолокація", "Орналасу");
        add("MediaContact", "Contact", "Контакт", "Контакт", "Контакт");
        add("MediaPoll", "Poll", "Опрос", "Опитування", "Сауалнама");
        add("MessageMediaDocument", "Document", "Документ", "Документ", "Құжат");
        add("MessageMediaVideo", "Video", "Видео", "Відео", "Бейне");
        add("MessageMediaAudio", "Audio", "Аудио", "Аудіо", "Аудио");
        add("MessageMediaSticker", "Sticker", "Стикер", "Стікер", "Стикер");
        add("MessageMediaPhoto", "Photo", "Фото", "Фото", "Фото");
        add("MessageTechnicalDetails", "Technical details", "Технические данные", "Технічні дані", "Техникалық мәліметтер");
        add("MessageDetailsTitle", "Message details", "Данные сообщения", "Дані повідомлення", "Хабарлама мәліметтері");
        add("MessageDetailsCopy", "Copy details", "Скопировать данные", "Копіювати дані", "Мәліметтерді көшіру");
        add("MessageDetailsCopied", "Technical details copied", "Технические данные скопированы", "Технічні дані скопійовано", "Техникалық мәліметтер көшірілді");
        add("MessageDetailsId", "Message ID: %1$d", "ID сообщения: %1$d", "ID повідомлення: %1$d", "Хабарлама ID: %1$d");
        add("MessageDetailsChatId", "Chat ID: %1$d", "ID чата: %1$d", "ID чату: %1$d", "Чат ID: %1$d");
        add("MessageDetailsDate", "Date: %1$s", "Дата: %1$s", "Дата: %1$s", "Күні: %1$s");
        add("MessageDetailsMedia", "Media: %1$s", "Медиа: %1$s", "Медіа: %1$s", "Медиа: %1$s");
        add("MessageDetailsMime", "MIME: %1$s", "MIME: %1$s", "MIME: %1$s", "MIME: %1$s");
        add("MessageDetailsSize", "Size: %1$d bytes", "Размер: %1$d байт", "Розмір: %1$d байт", "Өлшемі: %1$d байт");
        add("MessageDetailsDimensions", "Dimensions: %1$d × %2$d", "Разрешение: %1$d × %2$d", "Роздільність: %1$d × %2$d", "Ажыратымдылығы: %1$d × %2$d");
        add("MessageDetailsReply", "Reply to message ID: %1$d", "Ответ на сообщение ID: %1$d", "Відповідь на повідомлення ID: %1$d", "Жауап хабарлама ID: %1$d");
        add("MessageDetailsForwarded", "Forwarded: %1$s", "Переслано: %1$s", "Переслано: %1$s", "Жіберілген: %1$s");
        add("MessageDetailsYes", "Yes", "Да", "Так", "Иә");
        add("MessageDetailsNo", "No", "Нет", "Ні", "Жоқ");
        add("ChatJumpToStart", "Go to earliest available message", "К самому раннему доступному сообщению", "До найранішого доступного повідомлення", "Ең ерте қолжетімді хабарламаға өту");
        add("AdminTools", "Admin tools", "Инструменты администратора", "Інструменти адміністратора", "Әкімші құралдары");
        add("AdminToolsTitle", "Chat moderation", "Модерация чата", "Модерація чату", "Чатты басқару");
        add("AdminToolsAdmins", "Administrators", "Администраторы", "Адміністратори", "Әкімшілер");
        add("AdminToolsBlocked", "Blocked / restricted users", "Заблокированные и ограниченные", "Заблоковані та обмежені", "Бұғатталған және шектелген");
        add("AdminToolsMembers", "Members", "Участники", "Учасники", "Қатысушылар");
        add("AdminToolsNoRights", "You don't have the required admin rights.", "Недостаточно прав администратора.", "Недостатньо прав адміністратора.", "Әкімші құқықтары жеткіліксіз.");
        add("HubUpdates", "Updates", "Обновления", "Оновлення", "Жаңартулар");
        add("HubUpdateChannel", "SealGram update channel", "Канал обновлений SealGram", "Канал оновлень SealGram", "SealGram жаңарту арнасы");
        add("HubUpdateChannelDesc", "Release notes and APK downloads are posted in this Telegram channel. Downloads are manual; SealGram does not contact an update server or install APKs automatically.", "Описание изменений и APK публикуются в этом Telegram-канале. Обновление вручную: SealGram не обращается к серверу обновлений и не устанавливает APK автоматически.", "Опис змін і APK публікуються в цьому Telegram-каналі. Оновлення вручну: SealGram не звертається до сервера оновлень і не встановлює APK автоматично.", "Өзгерістер сипаттамасы мен APK осы Telegram арнасында жарияланады. Жаңарту қолмен орындалады: SealGram жаңарту серверіне қосылмайды және APK-ны автоматты түрде орнатпайды.");
        add("AboutHeader", "About SealGram", "О SealGram", "Про SealGram", "SealGram туралы");
        add("AboutSite", "Developer site", "Сайт разработчика", "Сайт розробника", "Әзірлеуші сайты");
        add("AboutChannel", "Official channel", "Официальный канал", "Офіційний канал", "Ресми арна");
        add("AboutForum", "Forum / discussion", "Форум / обсуждение", "Форум / обговорення", "Форум / талқылау");
        add("AboutReserve", "Backup invite link", "Резервная ссылка-приглашение", "Резервне запрошення", "Қосалқы шақыру сілтемесі");
        add("UpdateAvailable", "SealGram %1$s is out", "Вышла SealGram %1$s", "Вийшла SealGram %1$s", "SealGram %1$s шықты");
        add("UpdTitle", "A new update is out", "Вышло обновление", "Вийшло оновлення", "Жаңарту шықты");
        add("UpdStable", "More stable", "Работает стабильнее", "Працює стабільніше", "Тұрақтырақ жұмыс істейді");
        add("UpdNew", "New features", "Новые функции", "Нові функції", "Жаңа мүмкіндіктер");
        add("UpdSafe", "The file is verified, Android asks before installing", "Файл проверяется, перед установкой Android спросит", "Файл перевіряється, перед встановленням Android запитає", "Файл тексеріледі, орнату алдында Android сұрайды");
        add("UpdBtn", "Update", "Обновить", "Оновити", "Жаңарту");
        add("UpdLoading", "Downloading %1$s", "Скачивается %1$s", "Завантаження %1$s", "Жүктелуде %1$s");
        add("UpdAllow", "Allow installing for SealGram and come back: the download will start", "Разрешите установку для SealGram и вернитесь: скачивание начнётся", "Дозвольте встановлення для SealGram і поверніться: завантаження почнеться", "SealGram үшін орнатуға рұқсат беріп, қайта оралыңыз: жүктеу басталады");
        add("SealTheme", "Seal theme", "Тема Seal", "Тема Seal", "Seal тақырыбы");
        add("SealThemeSub", "Frosted glass in mod settings and the side panel", "Матовое стекло в настройках мода и боковой панели", "Матове скло в налаштуваннях мода та боковій панелі", "Мод баптаулары мен бүйір тақтадағы бұлдыр шыны");
        add("UpdSkip", "Don't remind", "Не напоминать", "Не нагадувати", "Еске салмау");
        add("UpdBad", "Could not download or verify the update", "Не удалось скачать или проверить обновление", "Не вдалося завантажити або перевірити оновлення", "Жаңартуды жүктеу немесе тексеру мүмкін болмады");
        add("UpdCheckRow", "Check for updates", "Проверить обновление", "Перевірити оновлення", "Жаңартуды тексеру");
        add("UpdateLater", "Later", "Позже", "Пізніше", "Кейінірек");
        add("UpdateCheckNow", "Tap to check for updates", "Нажмите, чтобы проверить обновления", "Натисніть, щоб перевірити оновлення", "Жаңартуды тексеру үшін басыңыз");
        add("UpdateNone", "You have the latest version (%1$s)", "У вас последняя версия (%1$s)", "У вас остання версія (%1$s)", "Соңғы нұсқа орнатылған (%1$s)");
        add("UpdateFail", "Update check failed: %1$s", "Не удалось проверить обновления: %1$s", "Не вдалося перевірити оновлення: %1$s", "Жаңартуды тексеру мүмкін болмады: %1$s");
        add("UpdateOpenPost", "Download", "Скачать", "Завантажити", "Жүктеу");
        add("InterfaceHeader", "Interface", "Интерфейс", "Інтерфейс", "Интерфейс");
        add("HapticsTitle", "Haptic feedback", "Виброотклик", "Вібрація на дотик", "Діріл кері байланысы");
        add("HapticsDesc", "Vibrate on taps and actions in the app", "Вибрация при действиях в приложении", "Відгук при діях у застосунку", "Қолданбадағы әрекеттерде дірілдеу");
        add("CameraTileTitle", "Camera in media picker", "Камера в выборе медиа", "Камера у виборі медіа", "Медиа таңдауда камера");
        add("CameraTileDesc", "Show the live camera tile first in the gallery", "Показывать плитку камеры первой в галерее", "Показувати плитку камери першою в галереї", "Галереяда камера плиткасын бірінші көрсету");
        add("SecondsTimeTitle", "Seconds in time", "Секунды во времени", "Секунди в часі", "Уақытта секундтар");
        add("SecondsTimeDesc", "Show message time down to the second", "Показывать время сообщений с точностью до секунд", "Показувати час повідомлень з точністю до секунд", "Хабарлар уақытын секундқа дейін көрсету");
        add("StoriesTitle", "Stories", "Истории", "Сторіз", "Хикаялар");
        add("StoriesDesc", "Show the stories strip above the chat list (takes effect next time you open the chat list)", "Показывать ленту историй над списком чатов (применится при следующем открытии списка чатов)", "Показувати стрічку сторіз над списком чатів (застосується наступного разу, коли відкриєш список чатів)", "Чаттар тізімінің үстінде хикаялар жолағын көрсету (чаттар тізімін келесі ашқанда қолданылады)");
        add("GroupOnlineTitle", "Online status in groups", "Статус онлайн в группах", "Статус онлайн у групах", "Топтарда онлайн мәртебесі");
        add("GroupOnlineDesc", "Show each member's online/offline status in the member list instead of their joined date", "Показывать статус онлайн/офлайн каждого участника в списке вместо даты вступления", "Показувати статус онлайн/офлайн кожного учасника в списку замість дати вступу", "Мүшелер тізімінде қосылған күнінің орнына әрбір мүшенің онлайн/офлайн мәртебесін көрсету");
        add("FaceMaskRound", "Face mask in round videos", "Маска лица в кружках", "Маска обличчя в кружечках", "Дөңгелек бейнелердегі бет маскасы");
        add("FaceMaskRoundDesc", "Pixelate the face while recording round videos", "Пикселизация лица при записи кружков", "Пікселізація обличчя під час запису кружечків", "Дөңгелек бейне жазғанда бетті пиксельдеу");
        add("FaceMaskCalls", "Face mask in calls", "Маска лица в звонках", "Маска обличчя у дзвінках", "Қоңыраулардағы бет маскасы");
        add("FaceMaskCallsDesc", "Pixelate the face in video calls. Off by default; after the WebRTC update it could show rotating artefacts on some devices", "Пикселизация лица в видеозвонках. По умолчанию выключена: после обновления WebRTC на некоторых устройствах могла давать вращающиеся артефакты", "Пікселізація обличчя у відеодзвінках. За замовчуванням вимкнена: після оновлення WebRTC на деяких пристроях могла давати артефакти, що обертаються", "Бейнеқоңыраулардағы бетті пиксельдеу. Әдепкіде өшірулі: WebRTC жаңартылғаннан кейін кейбір құрылғыларда айналмалы артефактілер беруі мүмкін");

        add("GeoTitle", "Geo spoof", "Спуф геолокации", "Спуф геолокації", "Геолокация спуфы");
        add("GeoHeader", "Location", "Геолокация", "Геолокація", "Геолокация");
        add("GeoRun", "Spoof location", "Подменять геолокацию", "Підміняти геолокацію", "Геолокацияны алмастыру");
        add("GeoRunDesc", "Maps, shared location, bots and weather get the chosen place instead of your real one", "Карты, отправка геопозиции, боты и погода получают выбранное место вместо реального", "Карти, надсилання геопозиції, боти й погода отримують обране місце замість реального", "Карталар, геопозиция жіберу, боттар және ауа райы нақты орынның орнына таңдалған орынды алады");
        add("GeoAuto", "Start with the app", "Автозапуск при старте", "Автозапуск під час старту", "Қолданба ашылғанда іске қосу");
        add("GeoAutoDesc", "Turn the spoof on automatically when the client starts (needs a chosen country)", "Автоматически включать спуф при запуске клиента (нужна выбранная страна)", "Автоматично вмикати спуф під час запуску клієнта (потрібна обрана країна)", "Клиент іске қосылғанда спуфты автоматты түрде қосу (ел таңдалуы керек)");
        add("GeoPlace", "Place", "Место", "Місце", "Орын");
        add("GeoCountry", "Country", "Страна", "Країна", "Ел");
        add("GeoNotSelected", "Not selected", "Не выбрана", "Не обрана", "Таңдалмаған");
        add("GeoReroll", "New point in this country", "Новая точка в этой стране", "Нова точка в цій країні", "Осы елде жаңа нүкте");
        add("GeoNote", "The point is picked once near a big city and stays fixed until you pick a country or a new point. System mock location is not used.", "Точка выбирается один раз рядом с крупным городом и не меняется, пока ты не выберешь страну или новую точку. Системный Mock Location не используется.", "Точка обирається один раз біля великого міста й не змінюється, доки ти не обереш країну чи нову точку. Системний Mock Location не використовується.", "Нүкте үлкен қаланың маңынан бір рет таңдалады және ел немесе жаңа нүкте таңдағанша өзгермейді. Жүйелік Mock Location қолданылмайды.");
        add("GeoOn", "On", "Вкл", "Увімк.", "Қосулы");
        add("GeoOff", "Off", "Выкл", "Вимк.", "Өшірулі");

        add("DeviceTitle", "Device spoof", "Спуф устройства", "Спуф пристрою", "Құрылғы спуфы");
        add("DeviceHeader", "Device", "Устройство", "Пристрій", "Құрылғы");
        add("DeviceRun", "Spoof device data", "Подменять данные устройства", "Підміняти дані пристрою", "Құрылғы деректерін алмастыру");
        add("DeviceRunDesc", "Off by default. When enabled, Telegram receives a model, OS version and official Telegram build from the device database (Android and iPhone) instead of your real ones. Interface and system languages stay real.", "По умолчанию выключено. При включении Telegram получает модель, версию ОС и официальную сборку Telegram из базы устройств (Android и iPhone) вместо реальных. Язык интерфейса и системный язык остаются настоящими.", "За замовчуванням вимкнено. Після ввімкнення Telegram отримує модель, версію ОС і офіційну збірку Telegram з бази пристроїв (Android і iPhone) замість реальних. Мова інтерфейсу та системна мова залишаються справжніми.", "Әдепкіде өшірулі. Қосылғанда Telegram нақты деректердің орнына құрылғылар базасынан модель, ОЖ нұсқасын және Telegram-дың ресми жинағын (Android және iPhone) алады. Интерфейс және жүйе тілдері нақты күйінде қалады.");
        add("DeviceModel", "Model", "Модель", "Модель", "Модель");
        add("DeviceOs", "System version", "Версия ОС", "Версія ОС", "Жүйе нұсқасы");
        add("DeviceApp", "Telegram build", "Сборка Telegram", "Збірка Telegram", "Telegram жинағы");
        add("DevicePick", "Choose device", "Выбрать устройство", "Вибрати пристрій", "Құрылғыны таңдау");
        add("DevicePickBrand", "Manufacturer", "Производитель", "Виробник", "Өндіруші");
        add("DevicePickModel", "Model", "Модель", "Модель", "Модель");
        add("DeviceSearch", "Search model or OS...", "Поиск модели или ОС...", "Пошук моделі або ОС...", "Модельді немесе ЖО-ны іздеу...");
        add("DeviceReroll", "Regenerate device", "Перегенерировать устройство", "Перегенерувати пристрій", "Құрылғыны қайта жасау");
        add("DeviceRerollValue", "New random device", "Новое случайное устройство", "Новий випадковий пристрій", "Жаңа кездейсоқ құрылғы");
        add("DeviceChanged", "Device changed", "Устройство изменено", "Пристрій змінено", "Құрылғы өзгертілді");
        add("DeviceNeedPick", "Choose or generate a device", "Выберите или сгенерируйте устройство", "Виберіть або згенеруйте пристрій", "Құрылғыны таңдаңыз немесе жасаңыз");
        add("DeviceNeedPickDesc", "Device spoofing needs a specific device. Pick one from the database or generate a random one — it is never enabled silently with a random model.", "Для спуфа устройства нужна конкретная модель. Выбери её из базы или сгенерируй случайную — спуф никогда не включается молча со случайной моделью.", "Для спуфу пристрою потрібна конкретна модель. Вибери її з бази або згенеруй випадкову — спуф ніколи не вмикається мовчки з випадковою моделлю.", "Құрылғы спуфына нақты модель қажет. Оны базадан таңдаңыз немесе кездейсоқ модель жасаңыз — спуф ешқашан кездейсоқ модельмен үнсіз қосылмайды.");
        add("DeviceRandom", "Random", "Случайное", "Випадкове", "Кездейсоқ");
        add("SideGeo", "Geo spoof", "Спуф гео", "Спуф гео", "Гео спуфы");
        add("SideDevice", "Device spoof", "Спуф тела", "Спуф пристрою", "Құрылғы спуфы");
        add("DeviceNote", "Spoofing is opt-in: it stays off until you choose a device or press regenerate. If you only enable it without a chosen device, nothing is spoofed — pick a model or generate a random one first. The chosen device (Android or iPhone) is stored from a large database of models with matching OS versions and stays the same across restarts, app updates and re-logins. It changes only when you pick/regenerate a device or clear app data.", "Спуф включается только вручную: он выключен, пока ты не выберешь устройство или не нажмёшь «Перегенерировать». Если включить тумблер без выбранного устройства, спуф не применяется — сначала выбери модель или сгенерируй случайную. Выбранное устройство (Android или iPhone) сохраняется из большой базы моделей с подходящими версиями ОС и не меняется при перезапусках, обновлениях приложения и повторных входах. Оно меняется только при выборе/перегенерации устройства или очистке данных приложения.", "Спуф вмикається лише вручну: він вимкнений, доки ти не вибереш пристрій або не натиснеш «Перегенерувати». Якщо увімкнути перемикач без вибраного пристрою, спуф не застосовується — спочатку вибери модель або згенеруй випадкову. Вибраний пристрій (Android або iPhone) зберігається з великої бази моделей з відповідними версіями ОС і не змінюється під час перезапусків, оновлень застосунку та повторних входів. Він змінюється лише під час вибору/перегенерації пристрою або очищення даних застосунку.", "Спуф тек қолмен қосылады: сіз құрылғыны таңдамайынша немесе «Қайта жасау» түймесін баспайынша ол өшірулі. Егер құрылғы таңдамай қосқышты қоссаңыз, спуф қолданылмайды — алдымен модельді таңдаңыз немесе кездейсоқ модель жасаңыз. Таңдалған құрылғы (Android немесе iPhone) сәйкес ЖО нұсқалары бар үлкен модельдер базасынан сақталады және қайта іске қосу, қолданбаны жаңарту және қайта кіру кезінде өзгермейді. Ол тек құрылғыны таңдағанда/қайта жасағанда немесе қолданба деректерін тазалағанда өзгереді.");

        add("TabPrivacy", "Privacy", "Приватность", "Приватність", "Құпиялылық");
        add("TabTools", "Tools", "Инструменты", "Інструменти", "Құралдар");
        add("TabAbout", "More", "Ещё", "Ще", "Тағы");
        add("HubHeroSubtitle", "Customisation, privacy and convenience", "Кастомизация, приватность и удобство", "Кастомізація, приватність і зручність", "Теңшеу, құпиялылық және ыңғайлылық");
        add("PrivacyGhostSettings", "Ghost settings", "Настройки призрака", "Налаштування привида", "Елес баптаулары");
        add("AccountHeader", "Account", "Аккаунт", "Акаунт", "Аккаунт");
        add("HubPlugins", "Plugins", "Плагины", "Плагіни", "Плагиндер");
        add("AccountId", "Account ID", "ID аккаунта", "ID акаунта", "Аккаунт ID");
        add("AccountIdCopied", "ID copied", "ID скопирован", "ID скопійовано", "ID көшірілді");
        add("AccountCreated", "Created approximately", "Создан примерно", "Створено приблизно", "Шамамен құрылған");
        add("AccountCreatedHint", "The date is estimated from the account ID", "Дата рассчитана приблизительно по ID аккаунта", "Дата розрахована приблизно за ID акаунта", "Күн аккаунт ID бойынша шамамен есептелген");
        add("SpyArchive", "Deleted archive", "Архив удалённых", "Архів видалених", "Жойылғандар мұрағаты");
        add("SpyArchiveDesc", "View and clear · RemovalSealGram", "Просмотр и очистка · RemovalSealGram", "Перегляд і очищення · RemovalSealGram", "Қарау және тазалау · RemovalSealGram");
        add("SpyAntiDox", "Anti-dox", "Анти-докс", "Анти-докс", "Анти-докс");
        add("SpyAntiDoxDesc", "Threats and personal data from strangers: auto-report, block and delete the chat. Text is kept in RemovalSealGram", "Угрозы и личные данные от незнакомцев: авто-жалоба, блок и удаление чата. Текст сохраняется в RemovalSealGram", "Погрози й особисті дані від незнайомців: авто-скарга, блокування й видалення чату. Текст зберігається в RemovalSealGram", "Бейтаныстардан қауіп пен жеке деректер: автоматты шағым, блоктау және чатты жою. Мәтін RemovalSealGram ішінде сақталады");
        add("SpyAntiBot", "Anti-spam bots and scam", "Анти-спам боты и скам", "Анти-спам боти та скам", "Спам боттарға және алаяқтыққа қарсы");
        add("SpyAntiBotDesc", "A bot, an account marked as scam or fake, or a deleted account that writes first is blocked on its first message and the chat is removed. Chats you started yourself and contacts are not touched. Works on all accounts", "Бот, аккаунт с меткой скам или фейк и удалённый аккаунт, который написал первым, блокируется с первого сообщения, чат удаляется. Чаты, которые вы начали сами, и контакты не затрагиваются. Работает на всех аккаунтах", "Бот, акаунт із позначкою скам чи фейк і видалений акаунт, який написав першим, блокується з першого повідомлення, чат видаляється. Чати, які ви почали самі, і контакти не чіпаються. Працює на всіх акаунтах", "Бірінші жазған бот, скам немесе жалған деп белгіленген аккаунт және жойылған аккаунт алғашқы хабарламадан блокталады, чат жойылады. Өзіңіз бастаған чаттарға және контактілерге қол тигізілмейді. Барлық аккаунтта жұмыс істейді");
        add("SpyOneView", "Unlimited view-once", "Одноразовые без ограничений", "Одноразові без обмежень", "Бір реттік шектеусіз");
        add("SpyOneViewDesc", "Re-open view-once media and keep it", "Смотреть повторно и не терять view-once медиа", "Дивитися повторно й не втрачати view-once медіа", "Бір реттік медианы қайта ашу және сақтау");
        add("SpySaveOneView", "Save view-once", "Сохранять одноразовые", "Зберігати одноразові", "Бір реттікті сақтау");
        add("SpySaveOneViewDesc", "Save media to the gallery when opened", "Сохранять медиа в галерею при открытии", "Зберігати медіа в галерею під час відкриття", "Ашқанда медианы галереяға сақтау");
        add("SpyScreenshots", "Screenshots in secret chats", "Скриншоты в секретных чатах", "Скріншоти в секретних чатах", "Құпия чаттардағы скриншоттар");
        add("SpyScreenshotsDesc", "Allow screenshots of protected media", "Разрешить снимки экрана и защищённых медиа", "Дозволити знімки екрана й захищених медіа", "Қорғалған медианың скриншотын рұқсат ету");
        add("SpyForward", "Forward protected content", "Пересыл защищённого", "Пересилання захищеного", "Қорғалғанды жіберу");
        add("SpyForwardDesc", "Copy content from chats with forwarding disabled", "Копировать контент из чатов с запретом пересылки", "Копіювати контент із чатів із забороною пересилання", "Жіберуге тыйым салынған чаттардан контентті көшіру");
    }

    static {
        add("GhostOnToast", "Ghost mode enabled", "Режим призрака включён", "Режим привида увімкнено", "Елес режимі қосылды");
        add("GhostOffToast", "Ghost mode disabled", "Режим призрака выключен", "Режим привида вимкнено", "Елес режимі өшірілді");
        add("QuickRepliesMenu", "Quick replies", "Быстрые ответы", "Швидкі відповіді", "Жылдам жауаптар");
        add("ExportMenu", "Export history (ZIP)", "Экспорт истории (ZIP)", "Експорт історії (ZIP)", "Тарихты экспорттау (ZIP)");
        add("SttMenu", "Recognize text (offline)", "Распознать текст (офлайн)", "Розпізнати текст (офлайн)", "Мәтінді тану (офлайн)");
        add("AdminMenu", "Admin actions", "Действия админа", "Адмін-дії", "Әкімші әрекеттері");
        add("IdCopied", "ID copied", "ID скопирован", "ID скопійовано", "ID көшірілді");
        add("CreatedApprox", "Creation date is approximate", "Дата создания приблизительная", "Дата створення приблизна", "Құрылған күні шамамен");
        add("Created", "Created", "Создан", "Створено", "Құрылған");
        add("CreatedApproxLabel", "Created (approx.)", "Создан примерно", "Створено приблизно", "Шамамен құрылған");
        add("PinnedLocal", "Pinned locally", "Закреплено локально", "Закріплено локально", "Жергілікті бекітілді");
        add("UnpinnedLocal", "Local pin removed", "Локальный закреп снят", "Локальний закреп знято", "Жергілікті бекіту алынды");
        add("LocalPinMenu", "Local pin (on/off)", "Локальный закреп (вкл/выкл)", "Локальний закреп (вкл/викл)", "Жергілікті бекіту (қос/өшір)");
        add("GhostStatus", "ghost · offline", "призрак · не в сети", "привид · не в мережі", "елес · желіде емес");
        add("AdmMute1h", "Mute for 1 hour", "Мут на 1 час", "Мут на 1 годину", "1 сағатқа үнсіз қылу");
        add("AdmMute1d", "Mute for 1 day", "Мут на 1 день", "Мут на 1 день", "1 күнге үнсіз қылу");
        add("AdmMute7d", "Mute for 7 days", "Мут на 7 дней", "Мут на 7 днів", "7 күнге үнсіз қылу");
        add("AdmMuteForever", "Mute forever", "Мут навсегда", "Мут назавжди", "Мәңгіге үнсіз қылу");
        add("AdmBan", "Ban", "Бан", "Бан", "Бан");
        add("AdmDeleteAll", "Delete all their messages", "Удалить все его сообщения", "Видалити всі його повідомлення", "Оның барлық хабарламаларын жою");
        add("AdmBanDelete", "Ban and delete everything", "Бан и удалить всё", "Бан і видалити все", "Бан және бәрін жою");
        add("AdmBanQ", "Ban %s?", "Забанить %s?", "Забанити %s?", "%s банға жіберілсін бе?");
        add("AdmDeleteAllQ", "Delete all messages of %s?", "Удалить все сообщения %s?", "Видалити всі повідомлення %s?", "%s барлық хабарламалары жойылсын ба?");
        add("AdmBanDeleteQ", "Ban %s and delete all their messages?", "Забанить %s и удалить все его сообщения?", "Забанити %s і видалити всі його повідомлення?", "%s банға жіберіп, барлық хабарламаларын жою керек пе?");
        add("AdmConfirm", "Confirmation", "Подтверждение", "Підтвердження", "Растау");
        add("AdmYes", "Yes", "Да", "Так", "Иә");
        add("AdmDone", "Done", "Готово", "Готово", "Дайын");
        add("GsTitle", "Ghost", "Призрак", "Привид", "Елес");
        add("GsMode", "Ghost mode", "Режим призрака", "Режим привида", "Елес режимі");
        add("GsModeDesc", "The side panel button does the same", "То же действие выполняет кнопка в боковой панели", "Ту саму дію виконує кнопка в бічній панелі", "Бүйір панеліндегі түйме де осыны орындайды");
        add("GsHide", "What to hide", "Что скрывать", "Що приховувати", "Нені жасыру");
        add("GsNoOnline", "Don't send online", "Не отправлять онлайн", "Не надсилати онлайн", "Онлайнды жібермеу");
        add("GsNoOnlineDesc", "Status isn't updated and \"last seen\" doesn't change", "Статус не обновляется, а «был(а) в сети» не меняется", "Статус не оновлюється, а «був(ла) в мережі» не змінюється", "Күй жаңартылмайды, «соңғы рет» өзгермейді");
        add("GsNoRead", "Don't read messages", "Не читать сообщения", "Не читати повідомлення", "Хабарламаларды оқымау");
        add("GsNoReadDesc", "The other person won't see the \"read\" mark", "Собеседник не увидит отметку «прочитано»", "Співрозмовник не бачитиме позначку «прочитано»", "Әңгімелесуші «оқылды» белгісін көрмейді");
        add("GsNoStories", "Don't read stories", "Не читать истории", "Не читати історії", "Тарихтарды оқымау");
        add("GsNoStoriesDesc", "Story views won't be counted", "Просмотр историй не засчитывается", "Перегляд історій не зараховуватиметься", "Тарих көрулері есептелмейді");
        add("GsNoTyping", "Don't show typing", "Не показывать набор текста", "Не показувати набір тексту", "Теруді көрсетпеу");
        add("GsNoTypingDesc", "Hide \"typing…\" and other actions", "Скрыть «печатает…» и другие действия", "Приховати «пише…» та інші дії", "«Теріп жатыр…» және басқа әрекеттерді жасыру");
        add("GsNoUpload", "Don't show uploading", "Не показывать загрузку", "Не показувати завантаження", "Жүктеуді көрсетпеу");
        add("GsNoUploadDesc", "Hide media sending progress", "Скрыть прогресс отправки медиа", "Приховати прогрес відправлення медіа", "Медиа жіберу барысын жасыру");
        add("GsSilent", "Send without sound", "Отправлять без звука", "Надсилати без звуку", "Дыбыссыз жіберу");
        add("GsMore", "Learn more", "Подробнее", "Докладніше", "Толығырақ");
        add("GsSoundGhost", "In ghost mode", "В режиме призрака", "У режимі привида", "Елес режимінде");
        add("GsSoundAlways", "Always", "Всегда", "Завжди", "Әрқашан");
        add("GsSoundNever", "Never", "Никогда", "Ніколи", "Ешқашан");
        add("PlTitle", "Plugins", "Плагины", "Плагіни", "Плагиндер");
        add("PlHow", "How to create a plugin", "Как создать плагин", "Як створити плагін", "Плагинді қалай жасау керек");
        add("PlHowNote", "A plugin is a small Lua script. \"Learn more\" has full documentation with examples, so you don't have to guess.", "Плагин — это небольшой Lua-скрипт. В «Подробнее» есть полная документация с примерами, чтобы ничего не угадывать.", "Плагін — це маленький Lua-скрипт. У «Докладніше» є повна документація з прикладами, щоб нічого не вгадувати.", "Плагин — шағын Lua-скрипт. «Толығырақ» бөлімінде мысалдармен толық құжаттама бар, ештеңені болжаудың қажеті жоқ.");
        add("PlInstalled", "Installed", "Установленные", "Встановлені", "Орнатылған");
        add("PlNone", "You have no plugins yet. Add your first one: see \"How to create a plugin\". Ghost is controlled by the side panel button.", "Своих плагинов пока нет. Добавь первый: см. «Как создать плагин». Призрак управляется кнопкой в боковой панели.", "Своїх плагінів ще немає. Додай перший: див. «Як створити плагін». Привид керується кнопкою в бічній панелі.", "Өз плагиндеріңіз әлі жоқ. Біріншісін қосыңыз: «Плагинді қалай жасау керек» бөлімін қараңыз. Елес бүйір панельдегі түймемен басқарылады.");
        add("PlAdd", "Add", "Добавить", "Додати", "Қосу");
        add("PlAddFile", "Add from file (.lua)", "Добавить из файла (.lua)", "Додати з файлу (.lua)", "Файлдан қосу (.lua)");
        add("PlAddClip", "Add from clipboard", "Добавить из буфера обмена", "Додати з буфера обміну", "Буферден қосу");
        add("PlRefresh", "Refresh list", "Обновить список", "Оновити список", "Тізімді жаңарту");
        add("PlAddNote", "New plugins are added disabled: review the code first, then enable.", "Новые плагины добавляются выключенными: сначала посмотри код, потом включай.", "Нові плагіни додаються вимкненими: спочатку подивись код, потім вмикай.", "Жаңа плагиндер өшірулі күйде қосылады: алдымен кодты қарап, содан кейін қосыңыз.");
        add("PlLog", "Log", "Журнал", "Журнал", "Журнал");
        add("PlDelete", "Delete", "Удалить", "Видалити", "Жою");
        add("PlLogTitle", "Log: %s", "Журнал: %s", "Журнал: %s", "Журнал: %s");
        add("PlLogEmpty", "Empty. Entries appear after seal.log(...) and errors.", "Пусто. Записи появляются после seal.log(...) и ошибок.", "Порожньо. Записи з'являються після seal.log(...) та помилок.", "Бос. Жазбалар seal.log(...) және қателерден кейін пайда болады.");
        add("PlDeleteQ", "Delete plugin?", "Удалить плагин?", "Видалити плагін?", "Плагин жойылсын ба?");
        add("PlClipEmpty", "Clipboard is empty", "Буфер обмена пуст", "Буфер обміну порожній", "Буфер бос");
        add("PlReadFail", "Could not read the file (256 KB max)", "Не удалось прочитать файл (максимум 256 КБ)", "Не вдалося прочитати файл (максимум 256 КБ)", "Файлды оқу мүмкін болмады (ең көбі 256 КБ)");
        add("PlAdded", "Plugin added. Enable it with the switch.", "Плагин добавлен. Включи его переключателем.", "Плагін додано. Увімкни його перемикачем.", "Плагин қосылды. Оны қосқышпен іске қосыңыз.");
        add("PlGhostName", "Ghost", "Призрак", "Привид", "Елес");
        add("PlGhostDesc", "Doesn't mark as read, doesn't show \"typing\", online and uploads.", "Не помечает прочитанным, не показывает «печатает», онлайн и загрузку.", "Не позначає прочитаним, не показує «друкує», онлайн і завантаження.", "Оқылды деп белгілемейді, «теріп жатыр», онлайн және жүктеуді көрсетпейді.");
        add("PdTitle", "Plugin documentation", "Документация плагинов", "Документація плагінів", "Плагин құжаттамасы");
        add("PdNote", "Tap a section to expand it. Tap a code block to copy it.", "Нажми на раздел, чтобы развернуть. Нажми на блок кода, чтобы скопировать его.", "Натисни на розділ, щоб розгорнути. Натисни на блок коду, щоб скопіювати його.", "Бөлімді ашу үшін басыңыз. Кодты көшіру үшін код блогын басыңыз.");
        add("PdLoadFail", "Could not load the documentation", "Не удалось загрузить документацию", "Документацію не вдалося завантажити", "Құжаттаманы жүктеу мүмкін болмады");
        add("PdCopied", "Code copied", "Код скопирован", "Код скопійовано", "Код көшірілді");
        add("PeEmpty", "Empty file", "Пустой файл", "Порожній файл", "Бос файл");
        add("PeBig", "File is larger than 256 KB", "Файл больше 256 КБ", "Файл більший за 256 КБ", "Файл 256 КБ-тан үлкен");
        add("PeCode", "Error in code: %s", "Ошибка в коде: %s", "Помилка в коді: %s", "Кодтағы қате: %s");
        add("PeError", "Error: %s", "Ошибка: %s", "Помилка: %s", "Қате: %s");
        add("PeReserved", "The name \"ghost\" is reserved", "Имя «ghost» зарезервировано", "Ім'я «ghost» зарезервоване", "«ghost» аты резервтелген");
        add("PeExists", "A plugin with this id already exists. Delete it first.", "Плагин с таким id уже существует. Сначала удалите его.", "Плагін із таким id уже існує. Спершу видаліть його.", "Бұл id-мен плагин бар. Алдымен оны жойыңыз.");
        add("PeSave", "Could not save the file", "Не удалось сохранить файл", "Не вдалося зберегти файл", "Файлды сақтау мүмкін болмады");
        add("PeLoadHang", "Plugin hung while loading", "Плагин завис при загрузке", "Плагін завис під час завантаження", "Плагин жүктелу кезінде қатты");
        add("PeDisabled", "Disabled: %s", "Выключен: %s", "Вимкнено: %s", "Өшірілді: %s");
        add("PeHang2", "Plugin hung for more than 2 s", "Плагин завис дольше 2 с", "Плагін завис довше за 2 с", "Плагин 2 с-тан артық қатты");
        add("PeOutgoingSlow", "on_outgoing ran longer than 300 ms", "on_outgoing работал дольше 300 мс", "on_outgoing працював довше за 300 мс", "on_outgoing 300 мс-тан артық жұмыс істеді");
        add("PeKeyLong", "key is longer than 64 characters", "ключ длиннее 64 символов", "ключ довший за 64 символи", "кілт 64 таңбадан ұзын");
        add("PeValueLong", "value is longer than 4096 characters", "значение длиннее 4096 символов", "значення довше за 4096 символів", "мән 4096 таңбадан ұзын");
        add("PeValueType", "only a number, string or true/false can be stored", "можно хранить только число, строку или true/false", "можна зберігати лише число, рядок або true/false", "тек сан, жол немесе true/false сақтауға болады");
        add("PeGhostTable", "seal.ghost expects a table, for example seal.ghost{ enabled = true }", "seal.ghost ожидает таблицу, например seal.ghost{ enabled = true }", "seal.ghost очікує таблицю, наприклад seal.ghost{ enabled = true }", "seal.ghost кесте күтеді, мысалы seal.ghost{ enabled = true }");
        add("PeSendSkipped", "seal.send skipped: not more than once per second", "seal.send пропущен: не чаще 1 раза в секунду", "seal.send пропущено: не частіше 1 на секунду", "seal.send өткізілді: секундына 1 реттен жиі емес");
        add("PeSendDenied", "seal.send is disabled: plugin has no \"send\" permission", "seal.send запрещён: у плагина нет разрешения \"send\"", "seal.send заборонено: плагін не має дозволу \"send\"", "seal.send тыйым салынған: плагинде \"send\" рұқсаты жоқ");
        add("ExTitle", "Export history", "Экспорт истории", "Експорт історії", "Тарихты экспорттау");
        add("ExMsg", "The whole history of this chat will be saved as a ZIP. Text only: no photos, videos, files or voice messages.", "Вся история этого чата будет сохранена в ZIP. Только текст: без фото, видео, файлов и голосовых.", "Усю історію цього чату буде збережено в ZIP. Тільки текст: без фото, відео, файлів і голосових.", "Бұл чаттың бүкіл тарихы ZIP ретінде сақталады. Тек мәтін: фото, бейне, файл және дауыстық хабарламасыз.");
        add("ExDo", "Export", "Экспортировать", "Експортувати", "Экспорттау");
        add("ExLoading", "Downloaded: %d", "Загружено: %d", "Завантажено: %d", "Жүктелді: %d");
        add("ExWait", "Waiting %d s…", "Ожидание %d с…", "Очікування %d с…", "Күту %d с…");
        add("ExFailed", "Export failed", "Экспорт не удался", "Експорт не вдався", "Экспорт сәтсіз болды");
        add("ExError", "Error", "Ошибка", "Помилка", "Қате");
        add("ExPhoto", "[Photo]", "[Фото]", "[Фото]", "[Фото]");
        add("ExVoice", "[Voice]", "[Голосовое]", "[Голосове]", "[Дауыстық]");
        add("ExAudio", "[Audio]", "[Аудио]", "[Аудіо]", "[Аудио]");
        add("ExSticker", "[Sticker]", "[Стикер]", "[Стікер]", "[Стикер]");
        add("ExRound", "[Round video]", "[Кружок]", "[Кружок]", "[Дөңгелек бейне]");
        add("ExVideo", "[Video]", "[Видео]", "[Відео]", "[Бейне]");
        add("ExFileNamed", "[File: %s]", "[Файл: %s]", "[Файл: %s]", "[Файл: %s]");
        add("ExFile", "[File]", "[Файл]", "[Файл]", "[Файл]");
        add("ExPoll", "[Poll]", "[Опрос]", "[Опитування]", "[Сауалнама]");
        add("ExGeo", "[Location]", "[Геолокация]", "[Геолокація]", "[Геолокация]");
        add("ExContact", "[Contact]", "[Контакт]", "[Контакт]", "[Контакт]");
        add("ExMedia", "[Media]", "[Медиа]", "[Медіа]", "[Медиа]");
        add("ExService", "[Service message]", "[Служебное сообщение]", "[Службове повідомлення]", "[Қызметтік хабарлама]");
        add("ExReplyTo", " (reply to #%d)", " (ответ на #%d)", " (відповідь на #%d)", " (#%d хабарламасына жауап)");
        add("ExFwd", " (forwarded from %s)", " (переслано от %s)", " (переслано від %s)", " (%s жіберген, қайта жіберілген)");
        add("ExEdited", " (edited)", " (изменено)", " (змінено)", " (өзгертілген)");
        add("ExDownloads", "Downloads/SealGram/", "Загрузки/SealGram/", "Завантаження/SealGram/", "Жүктеулер/SealGram/");
        add("ExHeader", "Chat: %s\nExported: %s\nMessages: %d\n\n", "Чат: %s\nЭкспортировано: %s\nСообщений: %d\n\n", "Чат: %s\nЕкспортовано: %s\nПовідомлень: %d\n\n", "Чат: %s\nЭкспортталды: %s\nХабарламалар: %d\n\n");
        add("ExZipFail", "Could not create the ZIP", "Не удалось создать ZIP", "Не вдалося створити ZIP", "ZIP жасау мүмкін болмады");
        add("ExDone", "Done", "Готово", "Готово", "Дайын");
        add("ExCount", "Messages: %d\n%s", "Сообщений: %d\n%s", "Повідомлень: %d\n%s", "Хабарламалар: %d\n%s");
        add("ExShare", "Share", "Поделиться", "Поділитись", "Бөлісу");
        add("ExClose", "Close", "Закрыть", "Закрити", "Жабу");
        add("QrTagName", "{name}", "{имя}", "{ім'я}", "{аты}");
        add("QrTagGreeting", "{greeting}", "{приветствие}", "{привітання}", "{сәлем}");
        add("QrTagDate", "{date}", "{дата}", "{дата}", "{күні}");
        add("QrTagTime", "{time}", "{время}", "{час}", "{уақыт}");
        add("QrTagDay", "{day}", "{день}", "{день}", "{апта}");
        add("QrDefGreeting", "Greeting", "Приветствие", "Привітання", "Сәлемдесу");
        add("QrDefGreetingText", "{greeting}, {name}!", "{приветствие}, {имя}!", "{привітання}, {ім'я}!", "{сәлем}, {аты}!");
        add("QrDefBusy", "Busy", "Занят", "Зайнятий", "Бос емеспін");
        add("QrDefBusyText", "I'm busy right now, I'll reply later.", "Сейчас занят, отвечу позже.", "Зараз зайнятий, відпишу пізніше.", "Қазір бос емеспін, кейінірек жауап беремін.");
        add("QrDefThanks", "Thanks", "Спасибо", "Дякую", "Рахмет");
        add("QrDefThanksText", "Thank you, {name}!", "Спасибо, {имя}!", "Дякую, {ім'я}!", "Рахмет, {аты}!");
        add("QrNight", "Good night", "Доброй ночи", "Доброї ночі", "Қайырлы түн");
        add("QrMorning", "Good morning", "Доброе утро", "Доброго ранку", "Қайырлы таң");
        add("QrDay", "Good afternoon", "Добрый день", "Доброго дня", "Қайырлы күн");
        add("QrEvening", "Good evening", "Добрый вечер", "Доброго вечора", "Қайырлы кеш");
        add("QrNew", "New quick reply", "Новый быстрый ответ", "Нова швидка відповідь", "Жаңа жылдам жауап");
        add("QrDelete", "Delete a reply", "Удалить ответ", "Видалити відповідь", "Жауапты жою");
        add("QrModeDirect", "Mode: send immediately (change)", "Режим: отправлять сразу (изменить)", "Режим: надсилати одразу (змінити)", "Режим: бірден жіберу (өзгерту)");
        add("QrModeInsert", "Mode: insert into the field (change)", "Режим: вставлять в поле (изменить)", "Режим: вставляти в поле (змінити)", "Режим: өріске қою (өзгерту)");
        add("QrTitle", "Quick replies", "Быстрые ответы", "Швидкі відповіді", "Жылдам жауаптар");
        add("QrWillSend", "I'll send immediately", "Буду отправлять сразу", "Надсилатиму одразу", "Бірден жіберемін");
        add("QrWillInsert", "I'll insert into the field", "Буду вставлять в поле", "Вставлятиму в поле", "Өріске қоямын");
        add("QrName", "Title", "Название", "Назва", "Атауы");
        add("QrTextHint", "Text: %s", "Текст: %s", "Текст: %s", "Мәтін: %s");
        add("QrWhichDelete", "Which one to delete?", "Какой удалить?", "Яку видалити?", "Қайсысын жою керек?");
        add("SideFeed", "Feed", "Лента", "Стрічка", "Лента");
        add("SideGhostOff", "Turn off ghost mode", "Выключить режим призрака", "Вимкнути режим привида", "Елес режимін өшіру");
        add("SideGhostOn", "Turn on ghost mode", "Включить режим призрака", "Увімкнути режим привида", "Елес режимін қосу");
        add("UnitMs", "ms", "мс", "мс", "мс");
        add("UnitB", "B", "Б", "Б", "Б");
        add("UnitKB", "KB", "КБ", "КБ", "КБ");
        add("CrashTitle", "SealGram: crash", "SealGram: сбой", "SealGram: збій", "SealGram: ақау");
        add("CrashCopy", "Copy", "Копировать", "Копіювати", "Көшіру");
        add("CrashShare", "Share", "Поделиться", "Поділитись", "Бөлісу");
        add("CrashClose", "Close", "Закрыть", "Закрити", "Жабу");
    }

    static {
        add("HubWhatsNew", "What's new", "Что нового", "Що нового", "Не жаңалық");
        add("HubWhatsNewDesc", "Changes in each update", "Изменения в каждом обновлении", "Зміни в кожному оновленні", "Әр жаңартудағы өзгерістер");
        add("CgTitle", "What's new", "Что нового", "Що нового", "Не жаңалық");
        add("CgNote", "Tap a version to expand it. The latest one is open.", "Нажми на версию, чтобы развернуть. Последняя уже открыта.", "Натисни на версію, щоб розгорнути. Остання вже відкрита.", "Нұсқаны ашу үшін басыңыз. Соңғысы ашық тұр.");
    }

    static {
        add("UpdateAvailablePost", "A new SealGram update was posted", "Вышло новое обновление SealGram", "Вийшло нове оновлення SealGram", "SealGram жаңартуы шықты");
    }

    static {
        add("StatsTitle", "Anonymous usage statistics", "Анонимная статистика использования", "Анонімна статистика використання", "Анонимді пайдалану статистикасы");
        add("StatsDesc", "Counts installs, daily users and launches. Only the app version and two marks (first launch, first launch of the day) are sent to the developer's Cloudflare server. No ID. Cloudflare sees your IP like any website", "Считает установки, активных за день и запуски. На сервер разработчика в Cloudflare отправляются только версия приложения и две отметки (первый запуск, первый запуск за день). Без ID. Cloudflare видит IP, как любой сайт", "Рахує встановлення, активних за день і запуски. На сервер розробника в Cloudflare надсилаються лише версія застосунку та дві позначки (перший запуск, перший запуск за день). Без ID. Cloudflare бачить IP, як будь-який сайт", "Орнатуларды, күндік пайдаланушыларды және іске қосуларды санайды. Әзірлеушінің Cloudflare серверіне тек қолданба нұсқасы мен екі белгі (алғашқы іске қосу, күннің алғашқы іске қосуы) жіберіледі. ID жоқ. Cloudflare кез келген сайт сияқты IP көреді");
    }

    static {
        add("VoiceFemale", "Female", "Женский", "Жіночий", "Әйел");
        add("VoiceMale", "Male", "Мужской", "Чоловічий", "Ер");
        add("VoiceChild", "Child", "Детский", "Дитячий", "Бала");
        add("VoiceDemon", "Demon", "Демон", "Демон", "Жын");
        add("VoicePhone", "Telephone", "Телефон", "Телефон", "Телефон");
        add("VoiceMegaphone", "Megaphone", "Мегафон", "Мегафон", "Мегафон");
        add("VoiceEcho", "Echo", "Эхо", "Відлуння", "Жаңғырық");
        add("VoiceGhost", "Ghost", "Призрак", "Привид", "Елес");
        add("VoiceWater", "Underwater", "Под водой", "Під водою", "Су астында");
        add("VoiceBigRobot", "Big robot", "Большой робот", "Великий робот", "Үлкен робот");
        add("VoiceCallBtn", "Voice", "Голос", "Голос", "Дауыс");
        add("VoiceRibbonNote", "While recording a voice message, tap or hold the timer to open the quick voice strip: pick a voice and the strip closes. In a call use the \"Voice\" button.", "При записи голосового нажми или зажми таймер, чтобы открыть быструю ленту голосов: выбери голос, и лента закроется. В звонке есть кнопка «Голос».", "Під час запису голосового натисни або затисни таймер, щоб відкрити швидку стрічку голосів: обери голос, і стрічка закриється. У дзвінку є кнопка «Голос».", "Дауыстық хабарлама жазғанда таймерді басыңыз немесе ұстап тұрыңыз: дауыстардың жылдам таспасы ашылады, дауысты таңдасаңыз жабылады. Қоңырауда «Дауыс» түймесі бар.");
    }

    private SealGramI18n() {
    }

    private static void add(String key, String en, String ru, String uk, String kk) {
        STRINGS.put(key, new String[] { en, ru, uk, kk });
    }

    private static int codeToIndex(String code) {
        if (code == null) return -1;
        code = code.toLowerCase(Locale.ROOT);
        if (code.startsWith("ru")) return 1;
        if (code.startsWith("uk") || code.startsWith("ua")) return 2;
        if (code.startsWith("kk") || code.startsWith("kz")) return 3;
        return -1;
    }

    /**
     * Mod UI language: Telegram's selected language if it is ru/uk/kk, otherwise the
     * phone's system language if it is ru/uk/kk (so an English Telegram UI on a Ukrainian
     * phone still gives a Ukrainian mod), otherwise English.
     */
    private static int languageIndex() {
        try {
            LocaleController.LocaleInfo info = LocaleController.getInstance().getCurrentLocaleInfo();
            int fromApp = codeToIndex(info != null ? info.shortName : null);
            if (fromApp >= 0) return fromApp;
        } catch (Throwable ignore) {
        }
        try {
            int fromDevice = codeToIndex(Locale.getDefault().getLanguage());
            if (fromDevice >= 0) return fromDevice;
        } catch (Throwable ignore) {
        }
        return 0;
    }

    public static String languageCode() {
        return new String[] {"en", "ru", "uk", "kk"}[languageIndex()];
    }

    private static final Map<String, Map<String, String>> EXTRA = new HashMap<>();

    private static String extraCode() {
        try {
            LocaleController.LocaleInfo info = LocaleController.getInstance().getCurrentLocaleInfo();
            String code = info != null ? info.shortName : null;
            if (code == null) return null;
            code = code.toLowerCase(Locale.ROOT);
            for (String c : new String[] {"es", "de", "fr", "pt", "tr", "pl"}) {
                if (code.startsWith(c)) return c;
            }
        } catch (Throwable ignore) {
        }
        return null;
    }

    private static synchronized Map<String, String> loadExtra(String code) {
        Map<String, String> map = EXTRA.get(code);
        if (map != null) return map;
        map = new HashMap<>();
        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(
                ApplicationLoader.applicationContext.getAssets().open("sealgram_i18n_" + code + ".txt"), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) {
                int eq = line.indexOf('=');
                if (eq > 0) map.put(line.substring(0, eq), line.substring(eq + 1));
            }
        } catch (Throwable ignore) {
        }
        EXTRA.put(code, map);
        return map;
    }

    public static String t(String key) {
        String extra = extraCode();
        if (extra != null) {
            String v = loadExtra(extra).get(key);
            if (v != null && !v.isEmpty()) return v;
        }
        String[] values = STRINGS.get(key);
        if (values == null) return key;
        String value = values[languageIndex()];
        return value == null || value.isEmpty() ? values[0] : value;
    }

    public static String format(String key, Object... args) {
        try {
            Locale locale = LocaleController.getInstance().getCurrentLocale();
            return String.format(locale != null ? locale : Locale.getDefault(), t(key), args);
        } catch (Throwable ignore) {
            return t(key);
        }
    }

    public static String[] autoReplyDelayNames() {
        return new String[] {
            t("Delay15Minutes"), t("Delay30Minutes"), t("Delay1Hour"),
            t("Delay3Hours"), t("Delay6Hours"), t("Delay12Hours"), t("Delay24Hours")
        };
    }
}
