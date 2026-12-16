KAVIAN SmartComplex - Android WebView Client
نسخه پروژه: 1.0.0

این پروژه یک اپلیکیشن اندروید مستقل است که رابط فعلی KAVIAN SmartComplex را در WebView امن نمایش می‌دهد.
آدرس سرور در اولین اجرا از داخل برنامه وارد می‌شود و بعداً از دکمه «سرور» قابل تغییر است.

نکات اتصال:
- آدرس باید HTTPS باشد؛ HTTP عمداً مسدود شده است.
- گواهی TLS باید معتبر و با IP/دامنه واردشده مطابقت داشته باشد.
- در صورت استفاده از IP عمومی، گواهی باید همان IP را در Subject Alternative Name (IP SAN) داشته باشد؛ گواهی دامنه‌ای معمولی برای IP کافی نیست.
- روی Kerio فقط مسیر/پورت HTTPS ورودی را به Reverse Proxy یا Gateway امن هدایت کنید.
- پورت 8503 و دیتابیس را مستقیم روی اینترنت منتشر نکنید.
- WebView از کوکی‌ها، JavaScript، DOM Storage و WebSocket پشتیبانی لازم برای رابط Streamlit را فعال کرده است.

ساخت APK با Android Studio:
1) Android Studio را نصب کنید و SDK Platform 35 را دریافت کنید.
2) پوشه KAVIAN_Android را با Android Studio باز کنید.
3) صبر کنید Gradle Sync تمام شود.
4) از منوی Build > Build Bundle(s) / APK(s) > Build APK(s) را بزنید.
5) خروجی معمولاً در app/build/outputs/apk/debug/app-debug.apk است.

ساخت نسخه Release:
- از Build > Generate Signed Bundle / APK استفاده کنید.
- یک keystore اختصاصی بسازید و آن را امن نگه دارید.
- فایل keystore و رمز آن را در اختیار دیگران قرار ندهید.

محدودیت:
این تحویل، سورس کامل پروژه Android Studio است، نه APK کامپایل‌شده. محیط ساختی که این پروژه در آن ایجاد شده Android SDK و Gradle نصب‌شده ندارد.
