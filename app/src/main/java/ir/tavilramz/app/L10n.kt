package ir.tavilramz.app

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.Composable
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

/** Persian digits ۰-۹. */
private val FA_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

/** True while the app UI is in Persian; provided by PasswordGeneratorApp. */
val LocalFa: ProvidableCompositionLocal<Boolean> = staticCompositionLocalOf { true }

/** Every user-facing string in Persian and English. */
enum class L(val fa: String, val en: String) {
    APP_NAME("تولید رمز", "PasswordGenerator"),
    APP_TAGLINE("ساخت رمز عبور امن و تصادفی", "Secure random passwords"),
    LENGTH("طول رمز", "Password length"),
    UPPERCASE("حروف بزرگ", "Uppercase"),
    LOWERCASE("حروف کوچک", "Lowercase"),
    DIGITS("اعداد", "Digits"),
    SYMBOLS("نمادها", "Symbols"),
    GENERATE("تولید رمز", "Generate password"),
    TAB_GENERATE("تولید رمز", "Generate"),
    TAB_ARCHIVE("آرشیو رمزها", "Archive"),
    SAVE("ذخیره", "Save"),
    SAVE_TO_ARCHIVE("ذخیره در آرشیو", "Save to archive"),
    SAVED_TO_ARCHIVE("در آرشیو ذخیره شد", "Saved to archive"),
    COPY("کپی", "Copy"),
    COPIED("کپی شد", "Copied"),
    REGENERATE("تولید مجدد", "Regenerate"),
    STRENGTH("قدرت رمز", "Password strength"),
    STRENGTH_WEAK("ضعیف", "Weak"),
    STRENGTH_MEDIUM("متوسط", "Medium"),
    STRENGTH_STRONG("قوی", "Strong"),
    STRENGTH_VERY_STRONG("خیلی قوی", "Very strong"),
    ENTROPY_BITS("بیت آنتروپی", "bits of entropy"),
    NO_CLASS_ERROR("حداقل یک نوع کاراکتر را انتخاب کنید", "Select at least one character type"),
    SETTINGS("تنظیمات", "Settings"),
    APP_LOCK("قفل برنامه", "App lock"),
    APP_LOCK_DESC("برای ورود به برنامه، یک رمز شش‌رقمی لازم است", "A 6-digit PIN is required to open the app"),
    APP_LOCK_ON("فعال", "Enabled"),
    APP_LOCK_OFF("غیرفعال", "Disabled"),
    SET_PIN("تنظیم رمز ورود", "Set PIN"),
    CHANGE_PIN("تغییر رمز ورود", "Change PIN"),
    REMOVE_PIN("حذف رمز ورود", "Remove PIN"),
    ENTER_PIN("رمز ورود را وارد کنید", "Enter your PIN"),
    NEW_PIN("رمز ورود جدید ۶ رقمی را وارد کنید", "Enter a new 6-digit PIN"),
    CONFIRM_PIN("برای تأیید، دوباره وارد کنید", "Re-enter the PIN to confirm"),
    WRONG_PIN("رمز ورود اشتباه است", "Incorrect PIN"),
    PIN_MISMATCH("رمزها یکسان نیستند", "PINs do not match"),
    PIN_SAVED("رمز ورود تنظیم شد", "PIN saved"),
    PIN_REMOVED("رمز ورود حذف شد", "PIN removed"),
    FORGOT_PIN_NOTE("اگر رمز ورود را فراموش کنید، تنها راه بازگشت پاک کردن داده‌های برنامه است.", "If you forget the PIN, clearing the app data is the only way back in."),
    VERSION("نسخه", "Version"),
    ARCHIVE("آرشیو", "Archive"),
    ARCHIVE_TITLE("آرشیو رمزها", "Password archive"),
    ARCHIVE_EMPTY("هنوز رمزی آرشیو نشده است", "No passwords archived yet"),
    ARCHIVE_HINT("هر رمزی که کپی کنید، خودکار در همین‌جا ذخیره می‌شود", "Every password you copy is saved here automatically"),
    COPIED_ARCHIVED("کپی شد و در آرشیو ذخیره شد", "Copied and archived"),
    CUSTOM_NAME("نام دلخواه (اختیاری)", "Custom name (optional)"),
    CLEAR_ARCHIVE("پاک کردن کل آرشیو", "Clear all"),
    CLEAR_ARCHIVE_CONFIRM("همهٔ رمزهای آرشیوشده حذف شوند؟", "Delete all archived passwords?"),
    DELETE("حذف", "Delete"),
    CANCEL("انصراف", "Cancel"),
    CONFIRM_DELETE("بله، حذف شود", "Yes, delete");

    /** Returns the string for the current UI language. */
    @Composable
    fun s(): String = if (LocalFa.current) fa else en
}

/** Renders an integer with Persian digits when the UI is Persian. */
@Composable
fun num(n: Int): String =
    if (LocalFa.current) n.toString().map { FA_DIGITS[it - '0'] }.joinToString("")
    else n.toString()

/** Renders a version like "3.1" with Persian digits and decimal separator. */
@Composable
fun ver(v: String): String =
    if (LocalFa.current) v.map { if (it == '.') '٫' else FA_DIGITS[it - '0'] }.joinToString("")
    else v

/** Formats a timestamp like 1402/09/14 · 18:32 using the Persian calendar in fa mode. */
@Composable
fun formatTs(millis: Long): String {
    val fa = LocalFa.current
    return try {
        val locale = if (fa) Locale.forLanguageTag("fa") else Locale.ENGLISH
        val fmt = DateTimeFormatter.ofPattern("yyyy/MM/dd · HH:mm", locale)
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(fmt)
    } catch (e: Exception) {
        SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(millis))
    }
}
