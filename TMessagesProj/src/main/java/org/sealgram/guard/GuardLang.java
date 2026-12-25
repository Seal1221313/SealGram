/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.guard;

import java.lang.reflect.Method;
import java.util.Locale;

public final class GuardLang {
    public static final int BOT = 0;
    public static final int NO_NAME = 1;
    public static final int YOUR_NUMBER = 2;
    public static final int WARN_SHARE = 3;
    public static final int FLAG_SCAM = 4;
    public static final int FLAG_FAKE = 5;
    public static final int NO_USERNAME = 6;
    public static final int SC_TITLE = 7;
    public static final int SC_CODE = 8;
    public static final int SC_SUPPORT = 9;
    public static final int SC_THREAT = 10;
    public static final int SC_LINK = 11;
    public static final int SC_TAIL = 12;
    public static final int SF_TITLE = 13;
    public static final int SF_MISMATCH = 14;
    public static final int SF_DOUBLE = 15;
    public static final int SF_DANGER = 16;
    public static final int SF_SPOOF = 17;
    public static final int SF_OPEN = 18;
    public static final int SF_CANCEL = 19;
    public static final int SG_TITLE = 20;
    public static final int SG_WARN = 21;
    public static final int SG_OPEN = 22;
    public static final int SG_OK = 23;
    public static final int HUB_TITLE = 24;
    public static final int HUB_PROT = 25;
    public static final int T_CONTACT = 26;
    public static final int T_LOTTIE = 27;
    public static final int T_SCAM = 28;
    public static final int T_SESSION = 29;
    public static final int T_FILE = 30;
    public static final int T_META = 31;
    public static final int ST_HDR = 32;
    public static final int ST_CONTACT = 33;
    public static final int ST_LOTTIE = 34;
    public static final int ST_SCAM = 35;
    public static final int ST_SESSION = 36;
    public static final int ST_FILE = 37;
    public static final int ST_META = 38;
    public static final int HUB_CLOSE = 39;
    public static final int HUB_RESET = 40;
    public static final int C_ON = 41;
    public static final int C_OFF = 42;
    public static final int C_STATUS_ON = 43;
    public static final int C_STATUS_OFF = 44;
    public static final int C_TOO_LONG = 45;
    public static final int C_GEN_TITLE = 46;
    public static final int C_GEN_BODY = 47;
    public static final int C_COPY = 48;
    public static final int C_COPIED = 49;
    public static final int C_BAD = 50;
    public static final int C_WEAK = 51;
    public static final int C_HELP = 52;
    public static final int C_ERR = 53;
    public static final int C_WAIT = 54;
    public static final int G_TITLE = 55;
    public static final int G_TOGGLE = 56;
    public static final int G_STAT = 57;
    public static final int G_HINT = 58;
    public static final int G_SPELL = 59;
    public static final int LAST = G_SPELL;

    public static final String[] LANGS = {"en", "ru", "uk", "kk", "es", "de", "fr", "pt", "it", "tr", "pl", "ar", "id"};

    private static final String[][] T = {
            // BOT
            {"Bot", "Бот", "Бот", "Бот", "Bot", "Bot", "Bot", "Bot", "Bot", "Bot", "Bot", "بوت", "Bot"},
            // NO_NAME
            {"no name", "без имени", "без імені", "атаусыз", "sin nombre", "ohne Namen", "sans nom", "sem nome", "senza nome", "adsız", "bez nazwy", "بدون اسم", "tanpa nama"},
            // YOUR_NUMBER
            {"Your number", "Ваш номер", "Ваш номер", "Сіздің нөміріңіз", "Tu número", "Deine Nummer", "Votre numéro", "Seu número", "Il tuo numero", "Numaranız", "Twój numer", "رقمك", "Nomor Anda"},
            // WARN_SHARE
            {
                    "Scammers use this button to steal phone numbers. Share only if you started the bot yourself and fully trust it. If in doubt, tap Cancel.",
                    "Мошенники используют эту кнопку, чтобы украсть номер телефона. Делитесь, только если сами запустили бота и полностью ему доверяете. Если сомневаетесь — нажмите «Отмена».",
                    "Шахраї використовують цю кнопку, щоб викрасти номер телефону. Діліться, лише якщо самі запустили бота й повністю йому довіряєте. Якщо сумніваєтесь — натисніть «Скасувати».",
                    "Алаяқтар бұл түймені телефон нөмірін ұрлау үшін пайдаланады. Ботты өзіңіз іске қосқан және оған толық сенсеңіз ғана бөлісіңіз. Күмәндансаңыз — «Бас тарту» түймесін басыңыз.",
                    "Los estafadores usan este botón para robar números de teléfono. Compártelo solo si tú iniciaste el bot y confías plenamente en él. Si dudas, pulsa «Cancelar».",
                    "Betrüger nutzen diese Schaltfläche, um Telefonnummern zu stehlen. Teile sie nur, wenn du den Bot selbst gestartet hast und ihm voll vertraust. Im Zweifel tippe auf „Abbrechen“.",
                    "Les escrocs utilisent ce bouton pour voler des numéros de téléphone. Ne partagez que si vous avez lancé le bot vous-même et lui faites entièrement confiance. En cas de doute, appuyez sur « Annuler ».",
                    "Golpistas usam este botão para roubar números de telefone. Compartilhe apenas se você mesmo iniciou o bot e confia totalmente nele. Em caso de dúvida, toque em «Cancelar».",
                    "I truffatori usano questo pulsante per rubare i numeri di telefono. Condividilo solo se hai avviato tu il bot e ti fidi completamente. Se hai dubbi, tocca «Annulla».",
                    "Dolandırıcılar bu düğmeyi telefon numaralarını çalmak için kullanır. Yalnızca botu kendiniz başlattıysanız ve ona tamamen güveniyorsanız paylaşın. Şüphedeyseniz «İptal»’e dokunun.",
                    "Oszuści używają tego przycisku do kradzieży numerów telefonów. Udostępnij tylko wtedy, gdy sam uruchomiłeś bota i w pełni mu ufasz. W razie wątpliwości stuknij „Anuluj”.",
                    "يستخدم المحتالون هذا الزر لسرقة أرقام الهواتف. شاركه فقط إذا كنت أنت من بدأ البوت وتثق به تمامًا. وإذا كنت في شك فاضغط «إلغاء».",
                    "Penipu memakai tombol ini untuk mencuri nomor telepon. Bagikan hanya jika Anda sendiri yang memulai bot dan sepenuhnya memercayainya. Jika ragu, ketuk «Batal»."
            },
            // FLAG_SCAM
            {
                    "Telegram has marked this account as SCAM.",
                    "Telegram пометил этот аккаунт как СКАМ.",
                    "Telegram позначив цей акаунт як СКАМ.",
                    "Telegram бұл аккаунтты СКАМ деп белгіледі.",
                    "Telegram ha marcado esta cuenta como SCAM.",
                    "Telegram hat dieses Konto als SCAM markiert.",
                    "Telegram a signalé ce compte comme SCAM.",
                    "O Telegram marcou esta conta como SCAM.",
                    "Telegram ha contrassegnato questo account come SCAM.",
                    "Telegram bu hesabı SCAM olarak işaretledi.",
                    "Telegram oznaczył to konto jako SCAM.",
                    "وضع Telegram علامة «احتيال» على هذا الحساب.",
                    "Telegram menandai akun ini sebagai SCAM."
            },
            // FLAG_FAKE
            {
                    "Telegram has marked this account as FAKE.",
                    "Telegram пометил этот аккаунт как ФЕЙК.",
                    "Telegram позначив цей акаунт як ФЕЙК.",
                    "Telegram бұл аккаунтты ЖАЛҒАН (ФЕЙК) деп белгіледі.",
                    "Telegram ha marcado esta cuenta como FALSA.",
                    "Telegram hat dieses Konto als FAKE markiert.",
                    "Telegram a signalé ce compte comme FAKE.",
                    "O Telegram marcou esta conta como FALSA.",
                    "Telegram ha contrassegnato questo account come FAKE.",
                    "Telegram bu hesabı SAHTE olarak işaretledi.",
                    "Telegram oznaczył to konto jako FAŁSZYWE.",
                    "وضع Telegram علامة «مزيف» على هذا الحساب.",
                    "Telegram menandai akun ini sebagai PALSU."
            },
            // NO_USERNAME
            {
                    "This account has no public @username.",
                    "У этого аккаунта нет публичного @username.",
                    "У цього акаунта немає публічного @username.",
                    "Бұл аккаунтта жалпыға ортақ @username жоқ.",
                    "Esta cuenta no tiene @username público.",
                    "Dieses Konto hat keinen öffentlichen @username.",
                    "Ce compte n’a pas de @username public.",
                    "Esta conta não tem @username público.",
                    "Questo account non ha un @username pubblico.",
                    "Bu hesabın herkese açık @username’i yok.",
                    "To konto nie ma publicznego @username.",
                    "ليس لهذا الحساب @username عام.",
                    "Akun ini tidak memiliki @username publik."
            },
            // SC_TITLE
            {
                    "\u26A0\uFE0F Possible scam",
                    "\u26A0\uFE0F Возможный скам",
                    "\u26A0\uFE0F Можливий скам",
                    "\u26A0\uFE0F Ықтимал алаяқтық",
                    "\u26A0\uFE0F Posible estafa",
                    "\u26A0\uFE0F Möglicher Betrug",
                    "\u26A0\uFE0F Arnaque possible",
                    "\u26A0\uFE0F Possível golpe",
                    "\u26A0\uFE0F Possibile truffa",
                    "\u26A0\uFE0F Olası dolandırıcılık",
                    "\u26A0\uFE0F Możliwe oszustwo",
                    "\u26A0\uFE0F احتيال محتمل",
                    "\u26A0\uFE0F Kemungkinan penipuan"
            },
            // SC_CODE
            {
                    "Someone is asking for a code. Never share Telegram or SMS login codes — they are used to hijack accounts.",
                    "Просят код. Код входа из Telegram или SMS никому не передавайте — по нему взламывают аккаунты.",
                    "Просять код. Код входу з Telegram чи SMS нікому не передавайте — за ним зламують акаунти.",
                    "Код сұрап жатыр. Telegram немесе SMS арқылы келген кіру кодын ешкімге бермеңіз — аккаунттарды осылай бұзады.",
                    "Te piden un código. Nunca compartas los códigos de inicio de sesión de Telegram o SMS: sirven para robar cuentas.",
                    "Es wird nach einem Code gefragt. Gib Telegram- oder SMS-Anmeldecodes niemals weiter – damit werden Konten gekapert.",
                    "On vous demande un code. Ne partagez jamais les codes de connexion Telegram ou SMS : ils servent à pirater des comptes.",
                    "Estão pedindo um código. Nunca compartilhe códigos de login do Telegram ou SMS — eles servem para roubar contas.",
                    "Ti chiedono un codice. Non condividere mai i codici di accesso di Telegram o SMS: servono per rubare gli account.",
                    "Bir kod isteniyor. Telegram veya SMS giriş kodlarını asla paylaşmayın; hesaplar böyle ele geçirilir.",
                    "Ktoś prosi o kod. Nigdy nie udostępniaj kodów logowania z Telegrama ani SMS-ów — służą do przejmowania kont.",
                    "يطلب منك أحدهم رمزًا. لا تشارك أبدًا رموز تسجيل الدخول من Telegram أو الرسائل النصية، فهي تُستخدم لاختراق الحسابات.",
                    "Seseorang meminta kode. Jangan pernah membagikan kode masuk Telegram atau SMS — kode itu dipakai untuk membajak akun."
            },
            // SC_SUPPORT
            {
                    "This is not official support: Telegram does not write first from a regular account.",
                    "Это не официальная поддержка: Telegram не пишет первым с обычного аккаунта.",
                    "Це не офіційна підтримка: Telegram не пише першим зі звичайного акаунта.",
                    "Бұл ресми қолдау емес: Telegram қарапайым аккаунттан бірінші болып жазбайды.",
                    "No es soporte oficial: Telegram no escribe primero desde una cuenta normal.",
                    "Das ist kein offizieller Support: Telegram schreibt nicht zuerst von einem normalen Konto.",
                    "Ce n’est pas le support officiel : Telegram n’écrit pas en premier depuis un compte ordinaire.",
                    "Isto não é suporte oficial: o Telegram não escreve primeiro de uma conta comum.",
                    "Non è il supporto ufficiale: Telegram non scrive per primo da un account normale.",
                    "Bu resmi destek değil: Telegram normal bir hesaptan ilk mesajı atmaz.",
                    "To nie jest oficjalne wsparcie: Telegram nie pisze pierwszy ze zwykłego konta.",
                    "هذا ليس الدعم الرسمي: لا يراسلك Telegram أولًا من حساب عادي.",
                    "Ini bukan dukungan resmi: Telegram tidak mengirim pesan lebih dulu dari akun biasa."
            },
            // SC_THREAT
            {
                    "Threatening to block your account is a classic scammer trick.",
                    "Угрозы блокировкой — типичный приём мошенников.",
                    "Залякування блокуванням — типовий прийом шахраїв.",
                    "Бұғаттаймыз деп қорқыту — алаяқтардың әдеттегі тәсілі.",
                    "Amenazar con bloquear tu cuenta es un truco típico de estafadores.",
                    "Die Drohung, dein Konto zu sperren, ist ein klassischer Betrügertrick.",
                    "Menacer de bloquer votre compte est une ruse classique des escrocs.",
                    "Ameaçar bloquear sua conta é um truque clássico de golpistas.",
                    "Minacciare di bloccare il tuo account è un classico trucco dei truffatori.",
                    "Hesabınızı engelleyeceklerini söyleyerek tehdit etmek klasik bir dolandırıcılık yöntemidir.",
                    "Straszenie blokadą konta to klasyczna sztuczka oszustów.",
                    "التهديد بحظر حسابك حيلة كلاسيكية للمحتالين.",
                    "Mengancam akan memblokir akun Anda adalah trik klasik penipu."
            },
            // SC_LINK
            {
                    "The link leads to a fake site. Don’t enter your number or code there.",
                    "Ссылка ведёт на поддельный сайт. Не вводите там номер и код.",
                    "Посилання веде на підроблений сайт. Не вводьте там номер і код.",
                    "Сілтеме жалған сайтқа апарады. Онда нөмір мен кодты енгізбеңіз.",
                    "El enlace lleva a un sitio falso. No introduzcas allí tu número ni el código.",
                    "Der Link führt zu einer gefälschten Seite. Gib dort weder Nummer noch Code ein.",
                    "Le lien mène à un faux site. N’y saisissez ni numéro ni code.",
                    "O link leva a um site falso. Não digite seu número nem o código lá.",
                    "Il link porta a un sito falso. Non inserire lì numero o codice.",
                    "Bağlantı sahte bir siteye gidiyor. Orada numara veya kod girmeyin.",
                    "Link prowadzi do fałszywej strony. Nie wpisuj tam numeru ani kodu.",
                    "الرابط يؤدي إلى موقع مزيف. لا تُدخل رقمك أو الرمز هناك.",
                    "Tautan mengarah ke situs palsu. Jangan masukkan nomor atau kode di sana."
            },
            // SC_TAIL
            {
                    "Don’t open links and don’t confirm anything.",
                    "Не переходите по ссылкам и ничего не подтверждайте.",
                    "Не переходьте за посиланнями й нічого не підтверджуйте.",
                    "Сілтемелерді ашпаңыз және ештеңені растамаңыз.",
                    "No abras enlaces ni confirmes nada.",
                    "Öffne keine Links und bestätige nichts.",
                    "N’ouvrez aucun lien et ne confirmez rien.",
                    "Não abra links e não confirme nada.",
                    "Non aprire link e non confermare nulla.",
                    "Bağlantıları açmayın ve hiçbir şeyi onaylamayın.",
                    "Nie otwieraj linków i niczego nie potwierdzaj.",
                    "لا تفتح الروابط ولا تؤكد أي شيء.",
                    "Jangan buka tautan dan jangan konfirmasi apa pun."
            },
            // SF_TITLE
            {"Suspicious file", "Подозрительный файл", "Підозрілий файл", "Күдікті файл", "Archivo sospechoso", "Verdächtige Datei", "Fichier suspect", "Arquivo suspeito", "File sospetto", "Şüpheli dosya", "Podejrzany plik", "ملف مشبوه", "File mencurigakan"},
            // SF_MISMATCH
            {"“{0}” looks like a harmless file, but it is really a program ({1}).", "«{0}» выглядит как обычный файл, но на самом деле это программа ({1}).", "«{0}» схожий на звичайний файл, але насправді це програма ({1}).", "«{0}» қарапайым файл сияқты, бірақ шын мәнінде бұл бағдарлама ({1}).", "«{0}» parece un archivo inofensivo, pero en realidad es un programa ({1}).", "„{0}“ sieht wie eine harmlose Datei aus, ist aber in Wirklichkeit ein Programm ({1}).", "« {0} » ressemble à un fichier anodin, mais c’est en réalité un programme ({1}).", "«{0}» parece um arquivo inofensivo, mas na verdade é um programa ({1}).", "«{0}» sembra un file innocuo, ma in realtà è un programma ({1}).", "«{0}» zararsız bir dosya gibi görünüyor ama aslında bir program ({1}).", "„{0}” wygląda na niegroźny plik, ale w rzeczywistości to program ({1}).", "يبدو «{0}» ملفًا عاديًا لكنه في الحقيقة برنامج ({1}).", "«{0}» tampak seperti file biasa, tetapi sebenarnya adalah program ({1})."},
            // SF_DOUBLE
            {"“{0}” has a double extension — a common way to disguise a program.", "У «{0}» двойное расширение — так обычно маскируют программы.", "У «{0}» подвійне розширення — так зазвичай маскують програми.", "«{0}» файлының қос кеңейтімі бар — бағдарламаларды осылай бүркемелейді.", "«{0}» tiene doble extensión: una forma habitual de disfrazar un programa.", "„{0}“ hat eine doppelte Endung – ein üblicher Trick, um Programme zu tarnen.", "« {0} » a une double extension : une astuce courante pour déguiser un programme.", "«{0}» tem extensão dupla — uma forma comum de disfarçar um programa.", "«{0}» ha una doppia estensione: un modo comune per camuffare un programma.", "«{0}» çift uzantılı — programları gizlemenin yaygın bir yoludur.", "„{0}” ma podwójne rozszerzenie — to częsty sposób maskowania programów.", "لـ «{0}» امتداد مزدوج، وهي حيلة شائعة لإخفاء البرامج.", "«{0}» memiliki ekstensi ganda — cara umum untuk menyamarkan program."},
            // SF_DANGER
            {"Files like “{0}” are often used for malware and scams. Opening it is not recommended.", "Файлы вроде «{0}» часто используют для вредоносных программ и обмана. Открывать не рекомендуется.", "Файли на кшталт «{0}» часто використовують для шкідливих програм і шахрайства. Відкривати не рекомендується.", "«{0}» сияқты файлдар зиянды бағдарламалар мен алаяқтықта жиі қолданылады. Ашуға болмайды.", "Archivos como «{0}» se usan a menudo para malware y estafas. No se recomienda abrirlo.", "Dateien wie „{0}“ werden oft für Malware und Betrug genutzt. Vom Öffnen wird abgeraten.", "Les fichiers comme « {0} » servent souvent aux logiciels malveillants et aux arnaques. L’ouvrir n’est pas recommandé.", "Arquivos como «{0}» costumam ser usados em malware e golpes. Não é recomendável abri-lo.", "File come «{0}» sono spesso usati per malware e truffe. Aprirlo è sconsigliato.", "«{0}» gibi dosyalar sıklıkla kötü amaçlı yazılım ve dolandırıcılıkta kullanılır. Açmanız önerilmez.", "Pliki takie jak „{0}” często służą do malware’u i oszustw. Nie zaleca się ich otwierać.", "تُستخدم ملفات مثل «{0}» كثيرًا في البرمجيات الخبيثة والاحتيال. لا يُنصح بفتحه.", "File seperti «{0}» sering dipakai untuk malware dan penipuan. Tidak disarankan untuk dibuka."},
            // SF_SPOOF
            {"The file name contains hidden direction characters that disguise its real extension.", "В имени файла скрытые символы направления текста — ими маскируют настоящее расширение.", "В імені файлу приховані символи напряму тексту — ними маскують справжнє розширення.", "Файл атында мәтін бағытының жасырын таңбалары бар — олар нақты кеңейтімді жасырады.", "El nombre del archivo contiene caracteres de dirección ocultos que disfrazan su extensión real.", "Der Dateiname enthält versteckte Richtungszeichen, die die echte Endung tarnen.", "Le nom du fichier contient des caractères de direction cachés qui masquent sa vraie extension.", "O nome do arquivo contém caracteres de direção ocultos que disfarçam a extensão real.", "Il nome del file contiene caratteri di direzione nascosti che camuffano la vera estensione.", "Dosya adında gerçek uzantıyı gizleyen görünmez yön karakterleri var.", "Nazwa pliku zawiera ukryte znaki kierunku, które maskują prawdziwe rozszerzenie.", "يحتوي اسم الملف على محارف اتجاه مخفية تُخفي امتداده الحقيقي.", "Nama file berisi karakter arah tersembunyi yang menyamarkan ekstensi aslinya."},
            // SF_OPEN
            {"Open anyway", "Всё равно открыть", "Все одно відкрити", "Бәрібір ашу", "Abrir de todos modos", "Trotzdem öffnen", "Ouvrir quand même", "Abrir mesmo assim", "Apri comunque", "Yine de aç", "Otwórz mimo to", "فتح على أي حال", "Tetap buka"},
            // SF_CANCEL
            {"Cancel", "Отмена", "Скасувати", "Бас тарту", "Cancelar", "Abbrechen", "Annuler", "Cancelar", "Annulla", "İptal", "Anuluj", "إلغاء", "Batal"},
            // SG_TITLE
            {"New login to your account", "Новый вход в ваш аккаунт", "Новий вхід у ваш акаунт", "Аккаунтыңызға жаңа кіру", "Nuevo inicio de sesión en tu cuenta", "Neue Anmeldung in deinem Konto", "Nouvelle connexion à votre compte", "Novo login na sua conta", "Nuovo accesso al tuo account", "Hesabınıza yeni giriş", "Nowe logowanie na twoje konto", "تسجيل دخول جديد إلى حسابك", "Login baru ke akun Anda"},
            // SG_WARN
            {"If this wasn’t you, terminate the other sessions right away and turn on two-step verification.", "Если это были не вы — немедленно завершите чужие сеансы и включите двухэтапную проверку.", "Якщо це були не ви — негайно завершіть чужі сеанси й увімкніть двоетапну перевірку.", "Егер бұл сіз болмасаңыз — бөтен сеанстарды дереу аяқтап, екі қадамды растауды қосыңыз.", "Si no fuiste tú, cierra de inmediato las demás sesiones y activa la verificación en dos pasos.", "Falls du das nicht warst, beende sofort die anderen Sitzungen und aktiviere die Zwei-Schritt-Bestätigung.", "Si ce n’était pas vous, fermez immédiatement les autres sessions et activez la validation en deux étapes.", "Se não foi você, encerre imediatamente as outras sessões e ative a verificação em duas etapas.", "Se non sei stato tu, termina subito le altre sessioni e attiva la verifica in due passaggi.", "Siz değilseniz diğer oturumları hemen sonlandırın ve iki adımlı doğrulamayı açın.", "Jeśli to nie ty, natychmiast zakończ pozostałe sesje i włącz weryfikację dwuetapową.", "إذا لم تكن أنت، فأنهِ الجلسات الأخرى فورًا وفعّل التحقق بخطوتين.", "Jika itu bukan Anda, segera akhiri sesi lain dan aktifkan verifikasi dua langkah."},
            // SG_OPEN
            {"Active sessions", "Активные сеансы", "Активні сеанси", "Белсенді сеанстар", "Sesiones activas", "Aktive Sitzungen", "Sessions actives", "Sessões ativas", "Sessioni attive", "Etkin oturumlar", "Aktywne sesje", "الجلسات النشطة", "Sesi aktif"},
            // SG_OK
            {"It was me", "Это был я", "Це був я", "Бұл мен едім", "Fui yo", "Das war ich", "C’était moi", "Fui eu", "Sono stato io", "Bendim", "To byłem ja", "كنتُ أنا", "Itu saya"},
            // HUB_TITLE
            {"SealShield", "SealShield", "SealShield", "SealShield", "SealShield", "SealShield", "SealShield", "SealShield", "SealShield", "SealShield", "SealShield", "SealShield", "SealShield"},
            // HUB_PROT
            {"Protections", "Защита", "Захист", "Қорғаныс", "Protecciones", "Schutzfunktionen", "Protections", "Proteções", "Protezioni", "Korumalar", "Ochrona", "الحماية", "Perlindungan"},
            // T_CONTACT
            {"Check before sharing my number", "Проверка перед отправкой номера", "Перевірка перед надсиланням номера", "Нөмірді жібермес бұрын тексеру", "Comprobar antes de compartir mi número", "Prüfung vor dem Teilen der Nummer", "Vérifier avant de partager mon numéro", "Verificar antes de compartilhar o número", "Controlla prima di condividere il numero", "Numarayı paylaşmadan önce kontrol", "Sprawdzanie przed udostępnieniem numeru", "التحقق قبل مشاركة رقمي", "Periksa sebelum membagikan nomor"},
            // T_LOTTIE
            {"Malicious sticker filter", "Фильтр вредоносных стикеров", "Фільтр шкідливих стікерів", "Зиянды стикер сүзгісі", "Filtro de stickers maliciosos", "Filter für schädliche Sticker", "Filtre de stickers malveillants", "Filtro de stickers maliciosos", "Filtro sticker dannosi", "Zararlı çıkartma filtresi", "Filtr złośliwych naklejek", "مرشّح الملصقات الخبيثة", "Filter stiker berbahaya"},
            // T_SCAM
            {"Anti-scam warnings", "Антискам-предупреждения", "Антискам-попередження", "Алаяқтыққа қарсы ескертулер", "Avisos antiestafa", "Anti-Betrugs-Warnungen", "Alertes anti-arnaque", "Avisos antigolpe", "Avvisi antitruffa", "Dolandırıcılık uyarıları", "Ostrzeżenia przed oszustwami", "تحذيرات مكافحة الاحتيال", "Peringatan anti-penipuan"},
            // T_SESSION
            {"New login alerts", "Оповещения о новых входах", "Сповіщення про нові входи", "Жаңа кіру туралы ескертулер", "Alertas de nuevos inicios de sesión", "Warnungen bei neuen Anmeldungen", "Alertes de nouvelle connexion", "Alertas de novo login", "Avvisi di nuovo accesso", "Yeni giriş uyarıları", "Alerty o nowych logowaniach", "تنبيهات تسجيل الدخول الجديد", "Peringatan login baru"},
            // T_FILE
            {"Suspicious file check", "Проверка подозрительных файлов", "Перевірка підозрілих файлів", "Күдікті файлдарды тексеру", "Comprobación de archivos sospechosos", "Prüfung verdächtiger Dateien", "Vérification des fichiers suspects", "Verificação de arquivos suspeitos", "Controllo file sospetti", "Şüpheli dosya kontrolü", "Kontrola podejrzanych plików", "فحص الملفات المشبوهة", "Pemeriksaan file mencurigakan"},
            // T_META
            {"Strip metadata from files I send", "Удалять метаданные из отправляемых файлов", "Видаляти метадані з файлів, що надсилаю", "Жіберілетін файлдардан метадеректерді жою", "Eliminar metadatos de los archivos que envío", "Metadaten aus gesendeten Dateien entfernen", "Supprimer les métadonnées des fichiers envoyés", "Remover metadados dos arquivos que envio", "Rimuovi i metadati dai file che invio", "Gönderdiğim dosyalardan meta verileri sil", "Usuwaj metadane z wysyłanych plików", "إزالة البيانات الوصفية من الملفات التي أرسلها", "Hapus metadata dari file yang saya kirim"},
            // ST_HDR
            {"Statistics", "Статистика", "Статистика", "Статистика", "Estadísticas", "Statistik", "Statistiques", "Estatísticas", "Statistiche", "İstatistikler", "Statystyki", "الإحصائيات", "Statistik"},
            // ST_CONTACT
            {"Number requests reviewed", "Запросов номера проверено", "Запитів номера перевірено", "Нөмір сұраулары тексерілді", "Solicitudes de número revisadas", "Nummernanfragen geprüft", "Demandes de numéro examinées", "Pedidos de número verificados", "Richieste di numero controllate", "İncelenen numara istekleri", "Sprawdzone prośby o numer", "طلبات الرقم التي تمت مراجعتها", "Permintaan nomor diperiksa"},
            // ST_LOTTIE
            {"Stickers blocked", "Стикеров заблокировано", "Стікерів заблоковано", "Бұғатталған стикерлер", "Stickers bloqueados", "Sticker blockiert", "Stickers bloqués", "Stickers bloqueados", "Sticker bloccati", "Engellenen çıkartmalar", "Zablokowane naklejki", "ملصقات محظورة", "Stiker diblokir"},
            // ST_SCAM
            {"Scam warnings shown", "Скам-предупреждений показано", "Скам-попереджень показано", "Көрсетілген алаяқтық ескертулері", "Avisos de estafa mostrados", "Betrugswarnungen angezeigt", "Alertes d’arnaque affichées", "Avisos de golpe exibidos", "Avvisi di truffa mostrati", "Gösterilen dolandırıcılık uyarıları", "Pokazane ostrzeżenia o oszustwach", "تحذيرات الاحتيال المعروضة", "Peringatan penipuan ditampilkan"},
            // ST_SESSION
            {"Login alerts", "Оповещений о входах", "Сповіщень про входи", "Кіру ескертулері", "Alertas de inicio de sesión", "Anmeldewarnungen", "Alertes de connexion", "Alertas de login", "Avvisi di accesso", "Giriş uyarıları", "Alerty o logowaniu", "تنبيهات الدخول", "Peringatan login"},
            // ST_FILE
            {"Files flagged", "Файлов помечено", "Файлів позначено", "Белгіленген файлдар", "Archivos marcados", "Dateien markiert", "Fichiers signalés", "Arquivos sinalizados", "File segnalati", "İşaretlenen dosyalar", "Oznaczone pliki", "ملفات تم تمييزها", "File ditandai"},
            // ST_META
            {"Files cleaned", "Файлов очищено", "Файлів очищено", "Тазартылған файлдар", "Archivos limpiados", "Dateien bereinigt", "Fichiers nettoyés", "Arquivos limpos", "File ripuliti", "Temizlenen dosyalar", "Oczyszczone pliki", "ملفات تم تنظيفها", "File dibersihkan"},
            // HUB_CLOSE
            {"Close", "Закрыть", "Закрити", "Жабу", "Cerrar", "Schließen", "Fermer", "Fechar", "Chiudi", "Kapat", "Zamknij", "إغلاق", "Tutup"},
            // HUB_RESET
            {"Reset stats", "Сбросить статистику", "Скинути статистику", "Статистиканы тастау", "Restablecer estadísticas", "Statistik zurücksetzen", "Réinitialiser les statistiques", "Zerar estatísticas", "Azzera statistiche", "İstatistikleri sıfırla", "Zresetuj statystyki", "إعادة ضبط الإحصائيات", "Atur ulang statistik"},
            // C_ON
            {"SealCrypt is ON for this chat. Your text messages are encrypted. Give your contact the same key through another channel. Photos, files, voice and captions are not encrypted.", "SealCrypt включён в этом чате. Текстовые сообщения шифруются. Передайте собеседнику такой же ключ по другому каналу. Фото, файлы, голосовые и подписи не шифруются.", "SealCrypt увімкнено в цьому чаті. Текстові повідомлення шифруються. Передайте співрозмовнику такий самий ключ іншим каналом. Фото, файли, голосові й підписи не шифруються.", "SealCrypt осы чатта қосулы. Мәтіндік хабарлар шифрланады. Әңгімелесушіңізге дәл осындай кілтті басқа арна арқылы беріңіз. Фото, файлдар, дауыстық хабарлар мен жазулар шифрланбайды.", "SealCrypt está activado en este chat. Tus mensajes de texto se cifran. Dale la misma clave a tu contacto por otro canal. Fotos, archivos, voz y pies de foto no se cifran.", "SealCrypt ist in diesem Chat aktiviert. Deine Textnachrichten werden verschlüsselt. Gib deinem Kontakt denselben Schlüssel über einen anderen Kanal. Fotos, Dateien, Sprachnachrichten und Bildunterschriften werden nicht verschlüsselt.", "SealCrypt est activé dans ce chat. Vos messages texte sont chiffrés. Donnez la même clé à votre contact par un autre canal. Les photos, fichiers, messages vocaux et légendes ne sont pas chiffrés.", "O SealCrypt está ativado neste chat. Suas mensagens de texto são criptografadas. Passe a mesma chave ao seu contato por outro canal. Fotos, arquivos, áudios e legendas não são criptografados.", "SealCrypt è attivo in questa chat. I tuoi messaggi di testo sono cifrati. Dai la stessa chiave al tuo contatto tramite un altro canale. Foto, file, vocali e didascalie non sono cifrati.", "SealCrypt bu sohbette açık. Metin mesajlarınız şifrelenir. Aynı anahtarı kişinize başka bir kanaldan iletin. Fotoğraflar, dosyalar, sesli mesajlar ve açıklamalar şifrelenmez.", "SealCrypt jest włączony w tym czacie. Twoje wiadomości tekstowe są szyfrowane. Przekaż rozmówcy ten sam klucz innym kanałem. Zdjęcia, pliki, wiadomości głosowe i podpisy nie są szyfrowane.", "SealCrypt مفعّل في هذه المحادثة. رسائلك النصية مشفّرة. أعطِ جهة اتصالك المفتاح نفسه عبر قناة أخرى. الصور والملفات والرسائل الصوتية والتعليقات غير مشفّرة.", "SealCrypt aktif di obrolan ini. Pesan teks Anda dienkripsi. Berikan kunci yang sama kepada kontak Anda lewat saluran lain. Foto, file, pesan suara, dan keterangan tidak dienkripsi."},
            // C_OFF
            {"SealCrypt is OFF for this chat.", "SealCrypt выключен в этом чате.", "SealCrypt вимкнено в цьому чаті.", "SealCrypt осы чатта өшірулі.", "SealCrypt está desactivado en este chat.", "SealCrypt ist in diesem Chat deaktiviert.", "SealCrypt est désactivé dans ce chat.", "O SealCrypt está desativado neste chat.", "SealCrypt è disattivato in questa chat.", "SealCrypt bu sohbette kapalı.", "SealCrypt jest wyłączony w tym czacie.", "SealCrypt متوقف في هذه المحادثة.", "SealCrypt nonaktif di obrolan ini."},
            // C_STATUS_ON
            {"SealCrypt: ON for this chat (.crypt off to disable)", "SealCrypt: включён в этом чате (.crypt off — выключить)", "SealCrypt: увімкнено в цьому чаті (.crypt off — вимкнути)", "SealCrypt: осы чатта қосулы (өшіру үшін .crypt off)", "SealCrypt: activado en este chat (.crypt off para desactivar)", "SealCrypt: in diesem Chat aktiv (.crypt off zum Ausschalten)", "SealCrypt : activé dans ce chat (.crypt off pour désactiver)", "SealCrypt: ativado neste chat (.crypt off para desativar)", "SealCrypt: attivo in questa chat (.crypt off per disattivare)", "SealCrypt: bu sohbette açık (kapatmak için .crypt off)", "SealCrypt: włączony w tym czacie (.crypt off, aby wyłączyć)", "SealCrypt: مفعّل في هذه المحادثة (.crypt off للإيقاف)", "SealCrypt: aktif di obrolan ini (.crypt off untuk mematikan)"},
            // C_STATUS_OFF
            {"SealCrypt: OFF for this chat. Use .crypt <key> or .crypt gen", "SealCrypt: выключен в этом чате. Используйте .crypt <ключ> или .crypt gen", "SealCrypt: вимкнено в цьому чаті. Використайте .crypt <ключ> або .crypt gen", "SealCrypt: осы чатта өшірулі. .crypt <кілт> немесе .crypt gen пайдаланыңыз", "SealCrypt: desactivado en este chat. Usa .crypt <clave> o .crypt gen", "SealCrypt: in diesem Chat aus. Nutze .crypt <Schlüssel> oder .crypt gen", "SealCrypt : désactivé dans ce chat. Utilisez .crypt <clé> ou .crypt gen", "SealCrypt: desativado neste chat. Use .crypt <chave> ou .crypt gen", "SealCrypt: disattivato in questa chat. Usa .crypt <chiave> o .crypt gen", "SealCrypt: bu sohbette kapalı. .crypt <anahtar> veya .crypt gen kullanın", "SealCrypt: wyłączony w tym czacie. Użyj .crypt <klucz> lub .crypt gen", "SealCrypt: متوقف في هذه المحادثة. استخدم .crypt <مفتاح> أو .crypt gen", "SealCrypt: nonaktif di obrolan ini. Gunakan .crypt <kunci> atau .crypt gen"},
            // C_TOO_LONG
            {"Message is too long to encrypt (about 2900 bytes max). Not sent.", "Сообщение слишком длинное для шифрования (максимум около 2900 байт). Не отправлено.", "Повідомлення задовге для шифрування (максимум близько 2900 байт). Не надіслано.", "Хабар шифрлау үшін тым ұзын (шамамен 2900 байттан аспауы керек). Жіберілмеді.", "El mensaje es demasiado largo para cifrarlo (máximo unos 2900 bytes). No se envió.", "Die Nachricht ist zu lang zum Verschlüsseln (maximal etwa 2900 Bytes). Nicht gesendet.", "Le message est trop long pour être chiffré (environ 2900 octets maximum). Non envoyé.", "A mensagem é longa demais para criptografar (máximo de cerca de 2900 bytes). Não enviada.", "Il messaggio è troppo lungo per essere cifrato (massimo circa 2900 byte). Non inviato.", "Mesaj şifrelenemeyecek kadar uzun (en fazla yaklaşık 2900 bayt). Gönderilmedi.", "Wiadomość jest za długa do zaszyfrowania (maksymalnie około 2900 bajtów). Nie wysłano.", "الرسالة أطول من أن تُشفّر (الحد الأقصى نحو 2900 بايت). لم تُرسل.", "Pesan terlalu panjang untuk dienkripsi (maksimal sekitar 2900 byte). Tidak terkirim."},
            // C_GEN_TITLE
            {"Your SealCrypt key", "Ваш ключ SealCrypt", "Ваш ключ SealCrypt", "SealCrypt кілтіңіз", "Tu clave de SealCrypt", "Dein SealCrypt-Schlüssel", "Votre clé SealCrypt", "Sua chave do SealCrypt", "La tua chiave SealCrypt", "SealCrypt anahtarınız", "Twój klucz SealCrypt", "مفتاح SealCrypt الخاص بك", "Kunci SealCrypt Anda"},
            // C_GEN_BODY
            {"Give this key to your contact through a different channel. It is shown only once:\n\n{0}", "Передайте этот ключ собеседнику по другому каналу. Он показывается только один раз:\n\n{0}", "Передайте цей ключ співрозмовнику іншим каналом. Він показується лише один раз:\n\n{0}", "Бұл кілтті әңгімелесушіңізге басқа арна арқылы беріңіз. Ол бір рет қана көрсетіледі:\n\n{0}", "Entrega esta clave a tu contacto por otro canal. Solo se muestra una vez:\n\n{0}", "Gib diesen Schlüssel deinem Kontakt über einen anderen Kanal. Er wird nur einmal angezeigt:\n\n{0}", "Donnez cette clé à votre contact par un autre canal. Elle n’est affichée qu’une seule fois :\n\n{0}", "Passe esta chave ao seu contato por outro canal. Ela é mostrada só uma vez:\n\n{0}", "Dai questa chiave al tuo contatto tramite un altro canale. Viene mostrata una sola volta:\n\n{0}", "Bu anahtarı kişinize başka bir kanaldan iletin. Yalnızca bir kez gösterilir:\n\n{0}", "Przekaż ten klucz rozmówcy innym kanałem. Jest pokazywany tylko raz:\n\n{0}", "أعطِ هذا المفتاح لجهة اتصالك عبر قناة أخرى. يظهر مرة واحدة فقط:\n\n{0}", "Berikan kunci ini kepada kontak Anda lewat saluran lain. Hanya ditampilkan sekali:\n\n{0}"},
            // C_COPY
            {"Copy", "Копировать", "Копіювати", "Көшіру", "Copiar", "Kopieren", "Copier", "Copiar", "Copia", "Kopyala", "Kopiuj", "نسخ", "Salin"},
            // C_COPIED
            {"Key copied", "Ключ скопирован", "Ключ скопійовано", "Кілт көшірілді", "Clave copiada", "Schlüssel kopiert", "Clé copiée", "Chave copiada", "Chiave copiata", "Anahtar kopyalandı", "Skopiowano klucz", "تم نسخ المفتاح", "Kunci disalin"},
            // C_BAD
            {"🔒 SealCrypt: wrong key or damaged message", "🔒 SealCrypt: неверный ключ или повреждённое сообщение", "🔒 SealCrypt: хибний ключ або пошкоджене повідомлення", "🔒 SealCrypt: кілт дұрыс емес немесе хабар бүлінген", "🔒 SealCrypt: clave incorrecta o mensaje dañado", "🔒 SealCrypt: falscher Schlüssel oder beschädigte Nachricht", "🔒 SealCrypt : clé incorrecte ou message endommagé", "🔒 SealCrypt: chave incorreta ou mensagem danificada", "🔒 SealCrypt: chiave errata o messaggio danneggiato", "🔒 SealCrypt: yanlış anahtar veya bozuk mesaj", "🔒 SealCrypt: zły klucz lub uszkodzona wiadomość", "🔒 SealCrypt: مفتاح خاطئ أو رسالة تالفة", "🔒 SealCrypt: kunci salah atau pesan rusak"},
            // C_WEAK
            {"Key is too short (at least 8 characters). Use .crypt gen for a strong one.", "Ключ слишком короткий (минимум 8 символов). Для надёжного ключа используйте .crypt gen.", "Ключ закороткий (щонайменше 8 символів). Для надійного ключа використайте .crypt gen.", "Кілт тым қысқа (кемінде 8 таңба). Сенімді кілт үшін .crypt gen пайдаланыңыз.", "La clave es demasiado corta (mínimo 8 caracteres). Usa .crypt gen para una clave segura.", "Der Schlüssel ist zu kurz (mindestens 8 Zeichen). Nutze .crypt gen für einen sicheren Schlüssel.", "La clé est trop courte (8 caractères minimum). Utilisez .crypt gen pour une clé robuste.", "A chave é curta demais (mínimo de 8 caracteres). Use .crypt gen para uma chave forte.", "La chiave è troppo corta (minimo 8 caratteri). Usa .crypt gen per una chiave sicura.", "Anahtar çok kısa (en az 8 karakter). Güçlü bir anahtar için .crypt gen kullanın.", "Klucz jest za krótki (minimum 8 znaków). Użyj .crypt gen, aby uzyskać silny klucz.", "المفتاح قصير جدًا (8 أحرف على الأقل). استخدم .crypt gen للحصول على مفتاح قوي.", "Kunci terlalu pendek (minimal 8 karakter). Gunakan .crypt gen untuk kunci yang kuat."},
            // C_HELP
            {".crypt <key> — turn on · .crypt gen — new random key · .crypt off — turn off. Only text is encrypted; the key never leaves your device.", ".crypt <ключ> — включить · .crypt gen — новый случайный ключ · .crypt off — выключить. Шифруется только текст; ключ не покидает ваше устройство.", ".crypt <ключ> — увімкнути · .crypt gen — новий випадковий ключ · .crypt off — вимкнути. Шифрується лише текст; ключ не залишає ваш пристрій.", ".crypt <кілт> — қосу · .crypt gen — жаңа кездейсоқ кілт · .crypt off — өшіру. Тек мәтін шифрланады; кілт құрылғыңыздан шықпайды.", ".crypt <clave> — activar · .crypt gen — nueva clave aleatoria · .crypt off — desactivar. Solo se cifra el texto; la clave nunca sale de tu dispositivo.", ".crypt <Schlüssel> — aktivieren · .crypt gen — neuer Zufallsschlüssel · .crypt off — deaktivieren. Nur Text wird verschlüsselt; der Schlüssel verlässt dein Gerät nie.", ".crypt <clé> — activer · .crypt gen — nouvelle clé aléatoire · .crypt off — désactiver. Seul le texte est chiffré ; la clé ne quitte jamais votre appareil.", ".crypt <chave> — ativar · .crypt gen — nova chave aleatória · .crypt off — desativar. Só o texto é criptografado; a chave nunca sai do seu dispositivo.", ".crypt <chiave> — attiva · .crypt gen — nuova chiave casuale · .crypt off — disattiva. Viene cifrato solo il testo; la chiave non lascia mai il tuo dispositivo.", ".crypt <anahtar> — aç · .crypt gen — yeni rastgele anahtar · .crypt off — kapat. Yalnızca metin şifrelenir; anahtar cihazınızdan asla çıkmaz.", ".crypt <klucz> — włącz · .crypt gen — nowy losowy klucz · .crypt off — wyłącz. Szyfrowany jest tylko tekst; klucz nigdy nie opuszcza urządzenia.", ".crypt <مفتاح> — تفعيل · .crypt gen — مفتاح عشوائي جديد · .crypt off — إيقاف. يُشفَّر النص فقط، ولا يغادر المفتاح جهازك أبدًا.", ".crypt <kunci> — aktifkan · .crypt gen — kunci acak baru · .crypt off — nonaktifkan. Hanya teks yang dienkripsi; kunci tidak pernah meninggalkan perangkat Anda."},
            // C_ERR
            {"SealCrypt error. The message was not sent.", "Ошибка SealCrypt. Сообщение не отправлено.", "Помилка SealCrypt. Повідомлення не надіслано.", "SealCrypt қатесі. Хабар жіберілмеді.", "Error de SealCrypt. El mensaje no se envió.", "SealCrypt-Fehler. Die Nachricht wurde nicht gesendet.", "Erreur SealCrypt. Le message n’a pas été envoyé.", "Erro do SealCrypt. A mensagem não foi enviada.", "Errore di SealCrypt. Il messaggio non è stato inviato.", "SealCrypt hatası. Mesaj gönderilmedi.", "Błąd SealCrypt. Wiadomość nie została wysłana.", "خطأ في SealCrypt. لم تُرسل الرسالة.", "Kesalahan SealCrypt. Pesan tidak terkirim."},
            // C_WAIT
            {"Preparing the key… send again in a second.", "Готовлю ключ… отправьте снова через секунду.", "Готую ключ… надішліть знову за секунду.", "Кілт дайындалуда… бір секундтан кейін қайта жіберіңіз.", "Preparando la clave… vuelve a enviar en un segundo.", "Schlüssel wird vorbereitet … sende in einer Sekunde erneut.", "Préparation de la clé… renvoyez dans une seconde.", "Preparando a chave… envie de novo em um segundo.", "Preparazione della chiave… riprova tra un secondo.", "Anahtar hazırlanıyor… bir saniye sonra tekrar gönderin.", "Przygotowuję klucz… wyślij ponownie za sekundę.", "جارٍ تجهيز المفتاح… أعد الإرسال بعد ثانية.", "Menyiapkan kunci… kirim lagi dalam satu detik."},
            // G_TITLE
            {"Auto-grammar", "Авто-грамотность", "Авто-грамотність", "Авто-сауаттылық", "Autocorrección", "Auto-Grammatik", "Correction auto", "Autocorreção", "Correzione automatica", "Otomatik yazım düzeltme", "Autokorekta", "التصحيح التلقائي", "Koreksi otomatis"},
            // G_TOGGLE
            {"Fix punctuation, capitalization and typos in messages I send", "Исправлять пунктуацию, заглавные буквы и опечатки в отправляемых сообщениях", "Виправляти пунктуацію, великі літери й помилки в повідомленнях, що надсилаю", "Жіберілетін хабарларда тыныс белгілерін, бас әріптерді және қателерді түзету", "Corregir puntuación, mayúsculas y erratas en los mensajes que envío", "Zeichensetzung, Großschreibung und Tippfehler in gesendeten Nachrichten korrigieren", "Corriger la ponctuation, les majuscules et les fautes dans mes messages", "Corrigir pontuação, maiúsculas e erros nas mensagens que envio", "Correggi punteggiatura, maiuscole ed errori nei messaggi che invio", "Gönderdiğim mesajlarda noktalama, büyük harf ve yazım hatalarını düzelt", "Poprawiaj interpunkcję, wielkie litery i literówki w wysyłanych wiadomościach", "تصحيح علامات الترقيم والأحرف الكبيرة والأخطاء في الرسائل التي أرسلها", "Perbaiki tanda baca, huruf kapital, dan salah ketik di pesan yang saya kirim"},
            // G_STAT
            {"Messages corrected", "Сообщений исправлено", "Повідомлень виправлено", "Түзетілген хабарлар", "Mensajes corregidos", "Nachrichten korrigiert", "Messages corrigés", "Mensagens corrigidas", "Messaggi corretti", "Düzeltilen mesajlar", "Poprawione wiadomości", "رسائل تم تصحيحها", "Pesan dikoreksi"},
            // G_HINT
            {"Send exactly as typed: .raw <text>", "Отправить как написано: .raw <текст>", "Надіслати як написано: .raw <текст>", "Жазылғандай жіберу: .raw <мәтін>", "Enviar tal cual: .raw <texto>", "Genau wie getippt senden: .raw <Text>", "Envoyer tel quel : .raw <texte>", "Enviar exatamente como digitado: .raw <texto>", "Invia così com’è: .raw <testo>", "Yazdığınız gibi gönder: .raw <metin>", "Wyślij dokładnie jak napisano: .raw <tekst>", "إرسال كما كُتب: .raw <نص>", "Kirim apa adanya: .raw <teks>"},
            // G_SPELL
            {"Fix spelling mistakes (offline dictionary: RU, UK, EN)", "Исправлять орфографические ошибки и опечатки (офлайн-словарь: RU, UK, EN)", "Виправляти орфографічні помилки й описки (офлайн-словник: RU, UK, EN)", "Емле қателері мен қате басуды түзету (офлайн сөздік: RU, UK, EN)", "Corregir faltas de ortografía y erratas (diccionario sin conexión: RU, UK, EN)", "Rechtschreibfehler und Tippfehler korrigieren (Offline-Wörterbuch: RU, UK, EN)", "Corriger l’orthographe et les fautes de frappe (dictionnaire hors ligne : RU, UK, EN)", "Corrigir erros de ortografia e digitação (dicionário offline: RU, UK, EN)", "Correggi errori di ortografia e refusi (dizionario offline: RU, UK, EN)", "Yazım ve yazım hatalarını düzelt (çevrimdışı sözlük: RU, UK, EN)", "Poprawiaj błędy ortograficzne i literówki (słownik offline: RU, UK, EN)", "تصحيح الأخطاء الإملائية والمطبعية (قاموس دون اتصال: RU, UK, EN)", "Perbaiki kesalahan ejaan dan ketik (kamus offline: RU, UK, EN)"}
    };

    private GuardLang() {
    }

    static String rawCode() {
        try {
            Class<?> lc = Class.forName("org.telegram.messenger.LocaleController");
            Object inst = lc.getMethod("getInstance").invoke(null);
            Method gi = lc.getMethod("getCurrentLocaleInfo");
            Object info = gi.invoke(inst);
            if (info != null) {
                Object sn = info.getClass().getField("shortName").get(info);
                if (sn instanceof String && ((String) sn).length() >= 2) {
                    return (String) sn;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            return Locale.getDefault().getLanguage();
        } catch (Throwable ignored) {
        }
        return "en";
    }

    public static String rawCodePublic() {
        return rawCode();
    }

    public static int indexOf(String raw) {
        if (raw == null || raw.length() < 2) {
            return 0;
        }
        String c = raw.toLowerCase(Locale.ROOT).substring(0, 2);
        if (c.equals("be")) {
            c = "ru";
        }
        for (int i = 0; i < LANGS.length; i++) {
            if (LANGS[i].equals(c)) {
                return i;
            }
        }
        return 0;
    }

    public static String t(int key) {
        return T[key][indexOf(rawCode())];
    }

    public static String t(int key, String lang) {
        return T[key][indexOf(lang)];
    }

    public static String fmt(int key, String a, String b) {
        String s = t(key);
        s = s.replace("{0}", a == null ? "" : a);
        return s.replace("{1}", b == null ? "" : b);
    }

    public static boolean consistent() {
        for (String[] row : T) {
            if (row.length != LANGS.length) {
                return false;
            }
            for (String s : row) {
                if (s == null || s.isEmpty()) {
                    return false;
                }
            }
        }
        return T.length == LAST + 1;
    }
}
