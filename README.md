# تولید رمز (PasswordGenerator)

<div dir="rtl">

## دربارهٔ برنامه

**تولید رمز** یک برنامهٔ اندرویدیِ رایگان و متن‌باز برای ساخت رمزهای عبور امن و تصادفی است. تمام داده‌ها فقط روی همان دستگاه ذخیره می‌شود و هیچ دسترسیِ اینترنتی وجود ندارد.

## ویژگی‌ها

- **تولید رمز امن** با `SecureRandom`، طول ۴ تا ۶۴ کاراکتر و انتخاب نوع کاراکترها (حروف بزرگ/کوچک، اعداد، نمادها) با تضمین وجود دست‌کم یک کاراکتر از هر نوعِ انتخاب‌شده
- **سنجش قدرت رمز** به‌همراه بیت‌های آنتروپی و نشانگر رنگی (ضعیف / متوسط / قوی / خیلی قوی)
- **آرشیو نامحدود رمزها** — هر رمزی که کپی کنید به‌طور خودکار آرشیو می‌شود؛ می‌توانید برای هر رمز **نام دلخواه** بنویسید، با نوار پیمایش مرور کنید و تک‌به‌تک کپی یا حذف کنید
- **قفل برنامه با رمز شش‌رقمی** — تنظیم، تغییر یا حذف رمز ورود از بخش تنظیمات؛ رمز فقط به‌صورت درهم‌شده (SHA-256) ذخیره می‌شود
- **دوزبانه** — فارسی و انگلیسی با یک سوییچ داخل برنامه، همراه با ارقام فارسی و تاریخ شمسی
- **تم روشن/تیره** هماهنگ با تنظیمات سیستم

## دانلود

آخرین نسخهٔ آمادهٔ نصب (APK) را از بخش **[Releases](../../releases)** همین مخزن دریافت کنید.

| مشخصات | مقدار |
|---|---|
| حداقل نسخهٔ اندروید | ۸٫۰ (API 26) |
| نسخهٔ هدف | Android 14 (API 34) |
| مجوزهای لازم | ندارد |

## ساخت از سورس

### پیش‌نیازها

- JDK 17 یا بالاتر
- Android SDK با `platforms;android-34` و `build-tools;34.0.0` (یا اندروید استودیو)

### روش اول: اندروید استودیو

مخزن را Clone کنید و در اندروید استودیو باز کنید؛ سپس `app` را اجرا (`Run ▶`) کنید.

### روش دوم: خط فرمان

```bash
./gradlew assembleDebug
```

خروجی در `app/build/outputs/apk/debug/app-debug.apk` ساخته می‌شود.

## ساختار پروژه

```
app/src/main/java/ir/tavilramz/app/
├── MainActivity.kt        # نقطهٔ ورود + گیت قفل برنامه
├── PasswordGeneratorApp.kt # صفحهٔ اصلی: نوار پایین، کارت رمز، تنظیمات طول/کاراکترها
├── ArchiveScreen.kt       # تب آرشیو: فهرست اسکرول‌شونده، نام دلخواه، کپی/حذف
├── PinLock.kt             # صفحهٔ قفل شش‌رقمی + دیالوگ تنظیم رمز ورود
├── SettingsDialog.kt      # تنظیمات: مدیریت قفل و نسخهٔ برنامه
├── PasswordGenerator.kt   # منطق تولید رمز، آنتروپی و قدرت
├── L10n.kt                # تمام رشته‌های فارسی/انگلیسی و توابع عدد و تاریخ
├── Storage.kt             # ذخیره‌سازی محلی (SharedPreferences + JSON)
└── ui/theme/              # پالت رنگ و تم روشن/تیره
```

## حریم خصوصی

- هیچ مجوز اینترنتی درخواست نمی‌شود؛ رمزها هرگز از دستگاه خارج نمی‌شوند
- رمز ورود فقط به‌صورت هش SHA-256 ذخیره می‌شود

## لایسنس

این پروژه با مجوز [MIT](LICENSE) منتشر شده است.

</div>

---

# PasswordGenerator (English)

A free and open-source Android app that generates secure random passwords. Everything stays on the device — the app requests **no permissions at all**.

## Features

- Secure password generation with `SecureRandom` (length 4–64, four character classes, one guaranteed character per selected class, Fisher-Yates shuffle)
- Strength meter with entropy bits and color indicator
- **Unlimited password archive** — copied passwords are archived automatically; each entry gets an editable custom name, with copy / delete / clear-all actions and a scrollbar for browsing
- **6-digit app-lock PIN** (set / change / remove from Settings), stored only as a SHA-256 hash
- Bilingual UI: **Persian / English** in-app switch, Persian digits and Persian (Solar Hijri) dates
- Light / dark theme following the system setting

## Download

Get the latest APK from the **[Releases](../../releases)** page. Requires Android 8.0 (API 26) or newer.

## Build from source

Requirements: JDK 17+, Android SDK (platform 34, build-tools 34.0.0). Then:

```bash
./gradlew assembleDebug
```

Or open the project in Android Studio and press Run.

## License

Released under the [MIT License](LICENSE).
