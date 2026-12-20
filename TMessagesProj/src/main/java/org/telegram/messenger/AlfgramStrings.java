package org.telegram.messenger;

import java.util.Locale;

public final class AlfgramStrings {

    private AlfgramStrings() {}

    public static String lang() {
        try {
            LocaleController lc = LocaleController.getInstance();
            if (lc != null) {
                LocaleController.LocaleInfo info = lc.getCurrentLocaleInfo();
                if (info != null && info.shortName != null && !info.shortName.isEmpty()) {
                    String s = info.shortName.toLowerCase(Locale.US);
                    int idx = s.indexOf('_');
                    if (idx > 0) s = s.substring(0, idx);
                    idx = s.indexOf('-');
                    if (idx > 0) s = s.substring(0, idx);
                    return s;
                }
            }
        } catch (Throwable ignore) {
        }
        return "en";
    }

    private static String pick(String en, String fa, String ar, String ru, String tr, String es, String de, String fr) {
        switch (lang()) {
            case "fa": return fa;
            case "ar": return ar;
            case "ru": return ru;
            case "tr": return tr;
            case "es": return es;
            case "de": return de;
            case "fr": return fr;
            default: return en;
        }
    }

    public static String appName() {
        return pick("Alfgram", "آلفگرام", "ألفغرام", "Альфграм", "Alfgram", "Alfgram", "Alfgram", "Alfgram");
    }

    public static String versionText() {
        return pick(
                "Alfgram version 1.0",
                "آلفگرام نسخه 1.0",
                "ألفغرام الإصدار 1.0",
                "Альфграм версия 1.0",
                "Alfgram sürüm 1.0",
                "Alfgram versión 1.0",
                "Alfgram Version 1.0",
                "Alfgram version 1.0"
        );
    }

    public static String onOff(boolean enabled) {
        if (enabled) {
            return pick("ON", "روشن", "مفعّل", "ВКЛ", "AÇIK", "SÍ", "AN", "OUI");
        }
        return pick("OFF", "خاموش", "معطّل", "ВЫКЛ", "KAPALI", "NO", "AUS", "NON");
    }

    public static String hidden() {
        return pick("Hidden", "مخفی", "مخفي", "Скрыт", "Gizli", "Oculto", "Versteckt", "Masqué");
    }

    public static String deletedPrefix() {
        return pick("deleted ", "حذف‌شده ", "محذوفة ", "удалено ", "silindi ", "eliminado ", "gelöscht ", "supprimé ");
    }

    public static String firstMessage() {
        return pick("First Message", "اولین پیام", "الرسالة الأولى", "Первое сообщение", "İlk Mesaj", "Primer mensaje", "Erste Nachricht", "Premier message");
    }

    public static String doubleTapLabel(int action) {
        switch (action) {
            case AlfgramConfig.DOUBLE_TAP_REPLY:
                return pick("Reply", "پاسخ", "رد", "Ответ", "Yanıtla", "Responder", "Antworten", "Répondre");
            case AlfgramConfig.DOUBLE_TAP_COPY:
                return pick("Copy", "کپی", "نسخ", "Копия", "Kopyala", "Copiar", "Kopieren", "Copier");
            case AlfgramConfig.DOUBLE_TAP_FORWARD:
                return pick("Forward", "فوروارد", "إعادة توجيه", "Переслать", "İlet", "Reenviar", "Weiterleiten", "Transférer");
            default:
                return pick("Reaction", "واکنش", "تفاعل", "Реакция", "Tepki", "Reacción", "Reaktion", "Réaction");
        }
    }

    // Settings entry
    public static String settingsTitle() {
        return pick("Alfgram Settings", "تنظیمات آلفگرام", "إعدادات ألفغرام", "Настройки Альфграм", "Alfgram Ayarları", "Ajustes de Alfgram", "Alfgram-Einstellungen", "Paramètres Alfgram");
    }

    public static String settingsSubtitle() {
        return pick("Ghost Mode, Anti-Delete, Font & Speed", "حالت روح، آنتی‌دیلیت، مترجم، فونت و سرعت", "وضع الشبح، منع الحذف، الخط والسرعة", "Режим призрака, антиудаление, шрифт и скорость", "Hayalet Modu, Silinmeyi Önle, Yazı Tipi ve Hız", "Modo fantasma, antieliminación, fuente y velocidad", "Geistermodus, Anti-Löschen, Schrift & Tempo", "Mode fantôme, anti-suppression, police et vitesse");
    }

    // Section headers
    public static String headerPrivacyGhost() {
        return pick("Privacy & Ghost", "حریم خصوصی و حالت روح", "الخصوصية ووضع الشبح", "Приватность и Призрак", "Gizlilik ve Hayalet", "Privacidad y Fantasma", "Datenschutz & Geist", "Confidentialité & Fantôme");
    }

    public static String headerInterface() {
        return pick("Interface & Appearance", "ظاهر و رابط کاربری", "الواجهة والمظهر", "Интерфейс и внешний вид", "Arayüz ve Görünüm", "Interfaz y apariencia", "Oberfläche & Design", "Interface et apparence");
    }

    public static String headerChatMedia() {
        return pick("Chat & Media", "چت و رسانه", "الدردشة والوسائط", "Чаты и медиа", "Sohbet ve Medya", "Chat y multimedia", "Chat & Medien", "Chat et médias");
    }

    // Items
    public static String ghostModeTitle() {
        return pick("Ghost Mode", "حالت روح (Ghost Mode)", "وضع الشبح", "Режим призрака", "Hayalet Modu", "Modo fantasma", "Geistermodus", "Mode fantôme");
    }
    public static String ghostModeSub() {
        return pick("Quick toggle all Ghost options ON/OFF (each works independently)", "کلید سریع روشن/خاموش کردن همه گزینه‌ها (هر گزینه مستقل هم کار می‌کنه)", "تبديل سريع لجميع خيارات وضع الشبح (كل خيار يعمل بشكل مستقل)", "Быстро вкл/выкл все опции призрака (каждая работает отдельно)", "Tüm hayalet seçeneklerini aç/kapat (her biri bağımsız çalışır)", "Activar/desactivar todas las opciones fantasma", "Alle Geister-Optionen schnell umschalten", "Tout activer/désactiver (chaque option fonctionne seule)");
    }

    public static String ghostDontReadTitle() {
        return pick("Ghost: Don't Read Messages", "حالت روح: عدم ارسال تیک دوم", "الشبح: عدم قراءة الرسائل", "Призрак: не читать сообщения", "Hayalet: Okundu Bilgisi Gönderme", "Fantasma: No marcar como leído", "Geist: Keine Lesebestätigung", "Fantôme : Ne pas marquer lu");
    }
    public static String ghostDontReadSub() {
        return pick("Hide read receipts (blue checkmarks)", "مخفی کردن تیک دوم خوانده شدن پیام‌ها", "إخفاء علامات القراءة", "Скрыть статус прочтения сообщений", "Okundu tiklerini gizle", "Ocultar confirmaciones de lectura", "Blaue Häkchen verbergen", "Masquer les confirmations de lecture");
    }

    public static String ghostDontReadStoriesTitle() {
        return pick("Ghost: Don't Read Stories", "حالت روح: عدم سین استوری", "الشبح: عدم مشاهدة القصص", "Призрак: не читать истории", "Hayalet: Hikayeleri Gizli İzle", "Fantasma: No ver historias", "Geist: Storys anonym ansehen", "Fantôme : Voir les stories en secret");
    }
    public static String ghostDontReadStoriesSub() {
        return pick("View stories without marking them seen", "دیدن استوری‌ها بدون ثبت بازدید (سین نخوردن)", "مشاهدة القصص دون علم صاحبها", "Просмотр историй без отметки о просмотре", "Hikayeleri görüldü olmadan izle", "Ver historias sin marcarlas como vistas", "Storys ansehen ohne Gesehen-Status", "Voir les stories sans être vu");
    }

    public static String ghostDontSendTypingTitle() {
        return pick("Ghost: Don't Send Typing", "حالت روح: مخفی کردن در حال تایپ", "الشبح: إخفاء جاري الكتابة", "Призрак: скрыть набор текста", "Hayalet: Yazıyor Bilgisini Gizle", "Fantasma: Ocultar escribiendo", "Geist: Tippen verbergen", "Fantôme : Masquer la saisie");
    }
    public static String ghostDontSendTypingSub() {
        return pick("Hide typing/recording status (OFF to send typing)", "مخفی کردن تایپینگ/ضبط صدا (برای ارسال تایپینگ خاموش کن)", "إخفاء حالة الكتابة والتسجيل", "Скрыть статус набора текста и записи", "Yazıyor/kaydediyor durumunu gizle", "Ocultar estado de escritura/grabación", "Tipp-/Aufnahmestatus verbergen", "Masquer l'état de saisie/enregistrement");
    }

    public static String ghostStayOfflineTitle() {
        return pick("Ghost: Stay Offline", "حالت روح: آفلاین ماندن", "الشبح: البقاء غير متصل", "Призрак: оставаться офлайн", "Hayalet: Çevrimdışı Kal", "Fantasma: Permanecer desconectado", "Geist: Offline bleiben", "Fantôme : Rester hors ligne");
    }
    public static String ghostStayOfflineSub() {
        return pick("Prevent showing online status while active", "عدم نمایش وضعیت آنلاین هنگام استفاده از اپ", "منع ظهور حالة متصل أثناء الاستخدام", "Не показывать статус «в сети»", "Aktifken çevrimiçi durumunu gizle", "Evitar mostrar estado en línea", "Online-Status verbergen", "Ne pas afficher le statut en ligne");
    }

    public static String readOnSendTitle() {
        return pick("Read on Send", "سین شدن هنگام ارسال پیام", "القراءة عند الإرسال", "Читать при отправке", "Gönderince Okundu Yap", "Leer al enviar", "Bei Antwort lesen", "Lire à l'envoi");
    }
    public static String readOnSendSub() {
        return pick("Mark chat read when you reply in Ghost Mode", "وقتی در حالت روح پیام می‌فرستی چت سین بخوره", "تعليم المحادثة كمقروءة عند الرد في وضع الشبح", "Отмечать чат прочитанным при ответе", "Hayalet modda yanıt verince okundu işaretle", "Marcar como leído al responder", "Chat beim Antworten als gelesen markieren", "Marquer comme lu lors d'une réponse");
    }

    public static String antiDeleteTitle() {
        return pick("Anti-Delete", "ضد حذف پیام (Anti-Delete)", "منع حذف الرسائل", "Антиудаление", "Silinmeyi Önle", "Antieliminación", "Anti-Löschen", "Anti-suppression");
    }
    public static String antiDeleteSub() {
        return pick("Keep messages deleted by others with tag", "نگه‌داشتن پیام‌های حذف‌شده با برچسب حذف‌شده", "الاحتفاظ بالرسائل المحذوفة مع علامة", "Сохранять удалённые сообщения с меткой", "Silinen mesajları etiketle sakla", "Conservar mensajes eliminados con etiqueta", "Gelöschte Nachrichten markiert behalten", "Conserver les messages supprimés");
    }

    public static String editHistoryTitle() {
        return pick("Edit History", "تاریخچه ویرایش پیام", "سجل التعديلات", "История изменений", "Düzenleme Geçmişi", "Historial de edición", "Bearbeitungsverlauf", "Historique d'édition");
    }
    public static String editHistorySub() {
        return pick("Keep previous text on edited messages", "نگه‌داشتن متن قبلی پیام‌های ویرایش‌شده", "الاحتفاظ بالنص السابق للرسائل المعدلة", "Сохранять старый текст при редактировании", "Düzenlenen mesajların eski halini sakla", "Conservar texto anterior al editar", "Vorherigen Text bei Bearbeitung behalten", "Conserver le texte avant modification");
    }

    public static String saveRestrictedTitle() {
        return pick("Save Restricted", "ذخیره از چت‌های محدود", "حفظ المحتوى المقيد", "Сохранять запрещённое", "Kısıtlı İçeriği Kaydet", "Guardar contenido restringido", "Geschützte Inhalte speichern", "Enregistrer contenu restreint");
    }
    public static String saveRestrictedSub() {
        return pick("Allow saving & copying from restricted chats", "امکان ذخیره و کپی از کانال‌ها و چت‌های محدود", "السماح بالحفظ والنسخ من القنوات المقيدة", "Разрешить сохранение и копирование из закрытых чатов", "Kısıtlı sohbetlerden kaydetmeye ve kopyalamaya izin ver", "Permitir guardar y copiar de chats restringidos", "Speichern & Kopieren aus geschützten Chats erlauben", "Autoriser la sauvegarde et copie restreinte");
    }

    public static String keepExpiringTitle() {
        return pick("Keep View-Once Media", "نگه‌داشتن مدیای تایم‌دار", "حفظ الوسائط المؤقتة", "Сохранять исчезающие медиа", "Süreli Medyayı Koru", "Conservar multimedia temporal", "Einmal-Medien behalten", "Conserver médias éphémères");
    }
    public static String keepExpiringSub() {
        return pick("Prevent expiring photos/videos from self-destructing", "جلوگیری از حذف خودکار عکس و ویدیوهای تایم‌دار", "منع الصور والفيديوهات المؤقتة من الاختفاء", "Не удалять самоуничтожающиеся фото и видео", "Süreli fotoğraf/videoların silinmesini engelle", "Evitar que fotos/videos temporales se borren", "Selbstzerstörende Fotos/Videos behalten", "Empêcher l'autodestruction des médias");
    }

    public static String hidePhoneTitle() {
        return pick("Hide Phone Number", "مخفی کردن شماره تلفن", "إخفاء رقم الهاتف", "Скрыть номер телефона", "Telefon Numarasını Gizle", "Ocultar número", "Telefonnummer verbergen", "Masquer le numéro");
    }
    public static String hidePhoneSub() {
        return pick("Mask your phone number in Settings & Profile", "مخفی کردن شماره در تنظیمات و صفحه پروفایل", "إخفاء رقمك في الإعدادات والملف الشخصي", "Скрыть номер в настройках и профиле", "Ayarlar ve profilde numaranı gizle", "Ocultar tu número en ajustes y perfil", "Nummer in Einstellungen & Profil verbergen", "Masquer le numéro dans les paramètres");
    }

    public static String confirmCallTitle() {
        return pick("Confirm Before Call", "تایید قبل از تماس", "تأكيد قبل الاتصال", "Подтверждение звонка", "Aramadan Önce Onayla", "Confirmar llamada", "Vor Anruf bestätigen", "Confirmer avant d'appeler");
    }
    public static String confirmCallSub() {
        return pick("Ask confirmation before starting a call", "پرسیدن تایید قبل از برقراری تماس", "طلب التأكيد قبل بدء المكالمة", "Спрашивать подтверждение перед звонком", "Arama başlatmadan önce onay iste", "Pedir confirmación antes de llamar", "Vor dem Anrufen nachfragen", "Demander confirmation avant d'appeler");
    }

    public static String vazirmatnFontTitle() {
        return pick("Vazirmatn Font", "فونت وزیرمتن (Vazirmatn)", "خط Vazirmatn", "Шрифт Vazirmatn", "Vazirmatn Yazı Tipi", "Fuente Vazirmatn", "Vazirmatn-Schrift", "Police Vazirmatn");
    }
    public static String vazirmatnFontSub() {
        return pick("Use modern Vazirmatn font across Alfgram (restart to apply)", "استفاده از فونت مدرن وزیرمتن در کل آلفگرام", "استخدام خط Vazirmatn العصري في التطبيق", "Использовать современный шрифт Vazirmatn", "Alfgram genelinde modern Vazirmatn yazı tipini kullan", "Usar la fuente moderna Vazirmatn", "Moderne Vazirmatn-Schrift verwenden", "Utiliser la police moderne Vazirmatn");
    }

    public static String showSecondsTitle() {
        return pick("Show Seconds", "نمایش ثانیه در ساعت پیام", "إظهار الثواني", "Показывать секунды", "Saniyeleri Göster", "Mostrar segundos", "Sekunden anzeigen", "Afficher les secondes");
    }
    public static String showSecondsSub() {
        return pick("Show seconds in message timestamps", "نمایش دقیق ثانیه در زمان ارسال پیام‌ها", "عرض الثواني في توقيت الرسائل", "Отображать секунды во времени сообщений", "Mesaj saatlerinde saniyeleri göster", "Mostrar segundos en la hora de los mensajes", "Sekunden in Nachrichtenzeit anzeigen", "Afficher les secondes sur les messages");
    }

    public static String showIdDcTitle() {
        return pick("Show ID & DC", "نمایش آیدی عددی و DC", "إظهار المعرف و DC", "Показывать ID и DC", "ID ve DC Göster", "Mostrar ID y DC", "ID & DC anzeigen", "Afficher ID et DC");
    }
    public static String showIdDcSub() {
        return pick("Display numeric ID and DC in profiles", "نمایش شناسه عددی و دیتاسنتر در پروفایل‌ها", "عرض المعرف الرقمي ومركز البيانات في الملف الشخصي", "Показывать числовой ID и дата-центр в профиле", "Profillerde sayısal ID ve DC bilgisini göster", "Mostrar ID numérico y DC en perfiles", "Numerische ID und DC im Profil anzeigen", "Afficher l'ID numérique et le DC");
    }

    public static String hideStoriesTitle() {
        return pick("Hide Stories", "مخفی کردن استوری‌ها", "إخفاء القصص", "Скрыть истории", "Hikayeleri Gizle", "Ocultar historias", "Storys ausblenden", "Masquer les stories");
    }
    public static String hideStoriesSub() {
        return pick("Hide stories bar for cleaner & faster UI", "حذف نوار استوری‌ها برای ظاهر خلوت‌تر و سریع‌تر", "إخفاء شريط القصص لواجهة أسرع وأنظف", "Скрыть панель историй для чистого интерфейса", "Daha temiz ve hızlı arayüz için hikayeleri gizle", "Ocultar barra de historias", "Story-Leiste für sauberere Oberfläche ausblenden", "Masquer la barre des stories");
    }

    public static String hideAllChatsTitle() {
        return pick("Hide All Chats Tab", "مخفی کردن تب همه چت‌ها", "إخفاء تبويب كل المحادثات", "Скрыть вкладку «Все чаты»", "Tüm Sohbetler Sekmesini Gizle", "Ocultar pestaña Todos", "Tab 'Alle Chats' ausblenden", "Masquer l'onglet Tous");
    }
    public static String hideAllChatsSub() {
        return pick("Hide All Chats tab when custom folders exist", "مخفی کردن تب همه گفتگوها وقتی پوشه داری", "إخفاء تبويب كل المحادثات عند وجود مجلدات", "Скрыть вкладку при наличии папок", "Klasörler varken Tüm Sohbetler sekmesini gizle", "Ocultar cuando existan carpetas", "Ausblenden, wenn Ordner vorhanden sind", "Masquer quand des dossiers existent");
    }

    public static String hideSimilarTitle() {
        return pick("Hide Similar Channels", "مخفی کردن کانال‌های مشابه", "إخفاء القنوات المشابهة", "Скрыть похожие каналы", "Benzer Kanalları Gizle", "Ocultar canales similares", "Ähnliche Kanäle ausblenden", "Masquer les chaînes similaires");
    }
    public static String hideSimilarSub() {
        return pick("Remove recommended channels section", "حذف بخش کانال‌های پیشنهادی زیر کانال‌ها", "إزالة قسم القنوات المقترحة", "Убрать блок рекомендованных каналов", "Önerilen kanallar bölümünü kaldır", "Quitar sección de canales recomendados", "Empfohlene Kanäle entfernen", "Supprimer les chaînes recommandées");
    }

    public static String disableNextChannelTitle() {
        return pick("Disable Next Channel", "غیرفعال کردن پرش به کانال بعدی", "تعطيل القناة التالية", "Отключить следующий канал", "Sonraki Kanala Geçişi Kapat", "Desactivar siguiente canal", "Nächsten Kanal deaktivieren", "Désactiver chaîne suivante");
    }
    public static String disableNextChannelSub() {
        return pick("Stop jumping to next channel on scroll", "جلوگیری از رفتن به کانال بعدی با کشیدن صفحه", "منع الانتقال للقناة التالية عند التمرير", "Не переходить к следующему каналу при прокрутке", "Kaydırırken sonraki kanala geçmeyi durdur", "No saltar al siguiente canal al deslizar", "Kein Wechsel zum nächsten Kanal beim Scrollen", "Ne pas passer à la chaîne suivante");
    }

    public static String freeTranslatorTitle() {
        return pick("Free Message Translator", "مترجم رایگان پیام‌ها و چت‌ها", "مترجم الرسائل المجاني", "Бесплатный переводчик", "Ücretsiz Mesaj Çevirici", "Traductor gratuito", "Kostenloser Übersetzer", "Traducteur gratuit");
    }
    public static String freeTranslatorSub() {
        return pick("Translate messages & chats for free without Premium", "ترجمه رایگان پیام‌ها و کل چت بدون نیاز به پرمیوم", "ترجمة الرسائل والمحادثات مجاناً بدون بريميوم", "Переводите сообщения и чаты бесплатно без Premium", "Premium olmadan mesajları ve sohbetleri ücretsiz çevir", "Traduce mensajes y chats gratis sin Premium", "Nachrichten & Chats kostenlos ohne Premium übersetzen", "Traduire messages et chats gratuitement sans Premium");
    }
    public static String translateDraftTitle() {
        return pick("Translate Draft", "ترجمه متن قبل ارسال", "ترجمة النص قبل الإرسال", "Перевести текст", "Metni Çevir", "Traducir borrador", "Text übersetzen", "Traduire le texte");
    }

    public static String forwardNoQuoteTitle() {
        return pick("Forward No-Quote", "فوروارد بدون نام فرستنده", "إعادة توجيه بدون اقتباس", "Пересылка без автора", "Alıntısız İlet", "Reenviar sin cita", "Ohne Zitat weiterleiten", "Transférer sans citation");
    }
    public static String forwardNoQuoteSub() {
        return pick("Always forward messages without sender name", "فوروارد پیش‌فرض پیام‌ها بدون نقل‌قول و نام فرستنده", "إعادة توجيه الرسائل دائماً بدون اسم المرسل", "Всегда пересылать без имени отправителя", "Mesajları her zaman gönderen adı olmadan ilet", "Reenviar siempre sin nombre del remitente", "Immer ohne Absendernamen weiterleiten", "Toujours transférer sans nom d'expéditeur");
    }

    public static String doubleTapTitle() {
        return pick("Double-Tap Action", "عملکرد دو بار لمس پیام", "إجراء النقر المزدوج", "Двойное нажатие", "Çift Dokunma Eylemi", "Acción de doble toque", "Doppeltipp-Aktion", "Action double appui");
    }
    public static String doubleTapSub() {
        return pick("Action when double-tapping a message", "کاری که با دو بار زدن روی پیام انجام می‌شه", "الإجراء عند النقر مرتين على رسالة", "Действие при двойном нажатии на сообщение", "Bir mesaja çift dokunulduğunda yapılacak işlem", "Acción al tocar dos veces un mensaje", "Aktion beim Doppeltippen auf eine Nachricht", "Action lors d'un double appui sur un message");
    }

    public static String disableProximityTitle() {
        return pick("Disable Proximity Sensor", "غیرفعال کردن سنسور مجاورت", "تعطيل مستشعر القرب", "Отключить датчик приближения", "Yakınlık Sensörünü Kapat", "Desactivar sensor de proximidad", "Näherungssensor deaktivieren", "Désactiver capteur proximité");
    }
    public static String disableProximitySub() {
        return pick("Prevent screen-off / earpiece switch on voice notes", "جلوگیری از خاموش شدن صفحه هنگام گوش دادن به ویس", "منع إطفاء الشاشة عند الاستماع للرسائل الصوتية", "Не гасить экран при прослушивании голосовых", "Sesli mesajlarda ekranın kapanmasını engelle", "Evitar apagar pantalla al escuchar audios", "Bildschirm bei Sprachnachrichten an lassen", "Empêcher l'extinction lors des vocaux");
    }

    public static String hideSponsoredTitle() {
        return pick("Hide Sponsored Ads", "حذف تبلیغات کانال‌ها", "إخفاء الإعلانات الممولة", "Скрыть рекламу в каналах", "Sponsorlu Reklamları Gizle", "Ocultar anuncios patrocinados", "Gesponserte Werbung ausblenden", "Masquer les publicités");
    }
    public static String hideSponsoredSub() {
        return pick("Remove sponsored messages & video ads in channels", "مخفی کردن پیام‌های اسپانسری و تبلیغات ویدیویی کانال‌ها", "إزالة الرسائل الممولة وإعلانات الفيديو", "Убрать рекламные посты и видеорекламу", "Kanallardaki sponsorlu mesajları kaldır", "Quitar mensajes patrocinados en canales", "Werbung in Kanälen entfernen", "Supprimer les messages sponsorisés");
    }

    public static String ghostChatMenu(boolean active) {
        if (active) {
            return pick("Ghost Mode: ON (Tap to Disable)", "حالت روح: روشن (لمس برای خاموش‌کردن)", "وضع الشبح: مفعّل (لإيقافه)", "Призрак: ВКЛ (выключить)", "Hayalet Modu: AÇIK (Kapat)", "Fantasma: ACTIVO (Desactivar)", "Geistermodus: AN (Aus)", "Fantôme : ACTIVÉ (Désactiver)");
        }
        return pick("Ghost Mode: OFF (Tap to Enable)", "حالت روح: خاموش (لمس برای فعال‌سازی)", "وضع الشبح: متوقف (لتفعيله)", "Призрак: ВЫКЛ (включить)", "Hayalet Modu: KAPALI (Aç)", "Fantasma: INACTIVO (Activar)", "Geistermodus: AUS (An)", "Fantôme : DÉSACTIVÉ (Activer)");
    }

    public static String ghostChatToast(boolean active) {
        if (active) {
            return pick("Ghost Mode enabled for this chat", "حالت روح برای این چت فعال شد", "تم تفعيل وضع الشبح لهذه المحادثة", "Режим призрака включён для этого чата", "Bu sohbet için Hayalet Modu açıldı", "Modo fantasma activado para este chat", "Geistermodus für diesen Chat aktiviert", "Mode fantôme activé pour ce chat");
        }
        return pick("Ghost Mode disabled for this chat", "حالت روح برای این چت غیرفعال شد", "تم إيقاف وضع الشبح لهذه المحادثة", "Режим призрака выключен для этого чата", "Bu sohbet için Hayalet Modu kapatıldı", "Modo fantasma desactivado para este chat", "Geistermodus für diesen Chat deaktiviert", "Mode fantôme désactivé pour ce chat");
    }

    public static String ghostExcludeMenu(boolean excluded) {
        return ghostChatMenu(!excluded);
    }

    public static String ghostExcludeToast(boolean excluded) {
        return ghostChatToast(!excluded);
    }

    public static String deleteAllMyMessages() {
        return pick("Delete All My Messages", "حذف همه پیام‌های من در گروه", "حذف جميع رسائلي", "Удалить все мои сообщения", "Tüm Mesajlarımı Sil", "Eliminar todos mis mensajes", "Alle meine Nachrichten löschen", "Supprimer tous mes messages");
    }

    public static String deleteAllMyMessagesConfirm() {
        return pick("Are you sure you want to delete all your messages in this group?", "مطمئنی می‌خوای تمام پیام‌های خودت در این گروه رو یکجا پاک کنی؟", "هل أنت متأكد من حذف جميع رسائلك في هذه المجموعة؟", "Вы уверены, что хотите удалить все свои сообщения в этой группе?", "Bu gruptaki tüm mesajlarını silmek istediğine emin misin?", "¿Seguro que quieres eliminar todos tus mensajes en este grupo?", "Möchtest du wirklich alle deine Nachrichten in dieser Gruppe löschen?", "Voulez-vous vraiment supprimer tous vos messages dans ce groupe ?");
    }

    public static String deletedMyMessagesCount(int count) {
        switch (lang()) {
            case "fa": return count > 0 ? (count + " پیام شما حذف شد") : "پیامی از شما پیدا نشد";
            case "ar": return count > 0 ? ("تم حذف " + count + " رسالة") : "لم يتم العثور على رسائل";
            case "ru": return count > 0 ? ("Удалено сообщений: " + count) : "Сообщений не найдено";
            default: return count > 0 ? ("Deleted " + count + " of your messages") : "No messages found to delete";
        }
    }

    public static String removeMyReactions() {
        return pick("Remove My Reactions", "برداشتن ری‌اکشن‌های من", "إزالة تفاعلاتي", "Убрать мои реакции", "Tepkilerimi Kaldır", "Quitar mis reacciones", "Meine Reaktionen entfernen", "Retirer mes réactions");
    }

    public static String removeMyReactionsConfirm() {
        return pick("Remove all your reactions from the last 1,000 messages in this chat?", "ری‌اکشن‌های شما از روی ۱۰۰۰ پیام اخیر این چت/گروه برداشته بشه؟", "إزالة جميع تفاعلاتك من آخر 1000 رسالة في هذه المحادثة؟", "Убрать все ваши реакции с последних 1000 сообщений?", "Bu sohbetteki son 1000 mesajdan tüm tepkilerin kaldırılsın mı?", "¿Quitar todas tus reacciones de los últimos 1000 mensajes?", "Alle deine Reaktionen aus den letzten 1000 Nachrichten entfernen?", "Retirer toutes vos réactions des 1000 derniers messages ?");
    }

    public static String removedMyReactionsCount(int count) {
        switch (lang()) {
            case "fa": return count > 0 ? ("ری‌اکشن شما از روی " + count + " پیام برداشته شد") : "هیچ ری‌اکشنی از شما پیدا نشد";
            case "ar": return count > 0 ? ("تمت إزالة تفاعلك من " + count + " رسالة") : "لم يتم العثور على تفاعلات";
            case "ru": return count > 0 ? ("Убрано реакций: " + count) : "Реакции не найдены";
            default: return count > 0 ? ("Removed your reactions from " + count + " messages") : "No reactions found to remove";
        }
    }

    public static String defaultSilentSendTitle() {
        return pick("Always Send Silently", "ارسال بی‌صدا پیش‌فرض", "الإرسال بصمت دائماً", "Всегда отправлять без звука", "Her Zaman Sessiz Gönder", "Enviar siempre en silencio", "Immer lautlos senden", "Toujours envoyer sans son");
    }

    public static String defaultSilentSendSub() {
        return pick("Send messages & GIFs without notification sound by default", "ارسال پیام‌ها و گیف‌ها بدون صدا و نوتیفیکیشن به‌صورت پیش‌فرض", "إرسال الرسائل والصور المتحركة بدون صوت إشعار تلقائياً", "Отправлять сообщения и GIF без уведомления по умолчанию", "Mesajları ve GIF'leri varsayılan olarak sessiz gönder", "Enviar mensajes y GIFs sin sonido por defecto", "Nachrichten und GIFs standardmäßig stumm senden", "Envoyer les messages et GIFs sans son par défaut");
    }

    public static String dataSaverTitle() {
        return pick("Smart Data Saver", "صرفه‌جویی هوشمند اینترنت", "توفير البيانات الذكي", "Умная экономия трафика", "Akıllı Veri Tasarrufu", "Ahorro inteligente de datos", "Intelligenter Datensparmodus", "Économiseur de données intelligent");
    }

    public static String dataSaverSub() {
        return pick("Block background story/video/audio preloading & save call data", "جلوگیری از پیش‌دانلود مخفی استوری، ویدیو و آهنگ و کاهش مصرف تماس", "منع التحميل المسبق للقصص والفيديو والصوت في الخلفية", "Отключить фоновую предзагрузку историй, видео и аудио", "Arka planda hikaye/video/ses ön yüklemeyi engelle", "Evitar precarga oculta de historias, videos y audio", "Hintergrund-Vorladen von Storys/Videos/Audio stoppen", "Bloquer le préchargement en arrière-plan des stories/vidéos/audio");
    }

    public static String repeatMessage() {
        return pick("Repeat", "تکرار پیام", "تكرار", "Повторить", "Tekrarla", "Repetir", "Wiederholen", "Répéter");
    }

    public static String copyPhoto() {
        return pick("Copy Photo", "کپی عکس", "نسخ الصورة", "Копировать фото", "Fotoğrafı Kopyala", "Copiar foto", "Foto kopieren", "Copier la photo");
    }

    public static String photoCopied() {
        return pick("Photo copied to clipboard", "عکس در کلیپ‌بورد کپی شد", "تم نسخ الصورة إلى الحافظة", "Фото скопировано в буфер", "Fotoğraf panoya kopyalandı", "Foto copiada al portapapeles", "Foto in Zwischenablage kopiert", "Photo copiée dans le presse-papiers");
    }

    public static String hideKeyboardScrollTitle() {
        return pick("Hide Keyboard on Scroll", "بستن کیبورد هنگام اسکرول", "إخفاء لوحة المفاتيح عند التمرير", "Скрывать клавиатуру при прокрутке", "Kaydırırken Klavyeyi Gizle", "Ocultar teclado al desplazar", "Tastatur beim Scrollen ausblenden", "Masquer le clavier au défilement");
    }

    public static String hideKeyboardScrollSub() {
        return pick("Automatically hide keyboard when scrolling through chats", "بستن خودکار کیبورد هنگام اسکرول کردن در چت‌ها و گروه‌ها", "إغلاق لوحة المفاتيح تلقائياً عند التمرير في المحادثات", "Автоматически скрывать клавиатуру при прокрутке чата", "Sohbetlerde kaydırırken klavyeyi otomatik gizle", "Ocultar teclado automáticamente al desplazarse por chats", "Tastatur beim Scrollen in Chats automatisch schließen", "Fermer automatiquement le clavier en faisant défiler les chats");
    }

    public static String autoDeleteSentMenu(int sec) {
        if (sec <= 0) {
            return pick("Auto-Delete My Sent: Off", "حذف خودکار پیام من: خاموش", "الحذف التلقائي لرسائلي: متوقف", "Автоудаление моих: Выкл", "Gönderdiklerimi Oto-Sil: Kapalı", "Auto-borrar mis envíos: No", "Eigene auto-löschen: Aus", "Auto-supprimer mes envois : Non");
        }
        switch (lang()) {
            case "fa": return "حذف خودکار پیام من: " + sec + " ثانیه";
            case "ar": return "الحذف التلقائي لرسائلي: " + sec + " ث";
            case "ru": return "Автоудаление моих: " + sec + "с";
            default: return "Auto-Delete My Sent: " + sec + "s";
        }
    }

    public static String autoDeleteSentToast(int sec) {
        if (sec <= 0) {
            return pick("Auto-delete for your sent messages disabled", "حذف خودکار پیام‌های ارسالی شما خاموش شد", "تم إيقاف الحذف التلقائي لرسائلك", "Автоудаление ваших сообщений выключено", "Gönderdiğin mesajlar için oto-silme kapatıldı", "Auto-borrado de tus mensajes desactivado", "Automatisches Löschen deaktiviert", "Suppression automatique désactivée");
        }
        switch (lang()) {
            case "fa": return "پیام‌ها و گیف‌های ارسالی شما بعد از " + sec + " ثانیه خودکار پاک می‌شوند";
            case "ar": return "سيتم حذف رسائلك تلقائياً بعد " + sec + " ثانية";
            case "ru": return "Ваши сообщения будут удаляться через " + sec + " сек.";
            default: return "Your sent messages & GIFs will auto-delete after " + sec + "s";
        }
    }
}
