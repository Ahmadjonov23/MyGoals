# MimiGoals ♡ — kunlik, oylik va yillik maqsadlar rejalashtiruvchisi

Android ilovasi (faqat **Java + XML**, ma'lumotlar bazasi yo'q, tashqi kutubxonasiz).
Dizayn: binafsha/lavanda "kawaii" mobil UI.

## Imkoniyatlar
- **Login oynasi** — yangi foydalanuvchi qo'shish (ro'yxatdan o'tish) va kirish (parol SHA-256 bilan saqlanadi).
- **Bosh sahifa** — bugungi vazifalar halqasi, vazifalarni belgilash, tezkor tugmalar.
- **Maqsadlar** — kunlik / oylik / yillik; filtr va kategoriya **RadioGroup** orqali; progress `+1`; davr o'tgach progress avtomatik nolga tushadi.
- **Vazifalar** — sana, muhimlik va maqsadga bog'lash (hammasi RadioGroup); bajarilganda bog'langan maqsad progressi oshadi.
- **Kalendar**, **Fokus rejimi** (pomodoro), **Tahlil** (hafta/oy/yil), **Yutuqlar**, **Sozlamalar**, **Profil**.
- **Toolbar**, **Toast** va **Snackbar** (qaytarish/Undo bilan).

## Qurish
Android Studio'da papkani oching (Gradle Sync) → Run. Yoki: `gradle assembleDebug`.
Tayyor APK: `apk/MimiGoals.apk` (test kaliti bilan imzolangan).

## Tuzilma
- `app/src/main/java/uz/mimigoals` — Java kodi
- `app/src/main/res` — XML (layout, drawable, values, menu)
- `tools/build-apk.sh` — SDK siz APK yig'ish skripti (aapt2 + javac + dx)
