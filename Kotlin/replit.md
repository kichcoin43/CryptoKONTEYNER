# CryptoContainer Android Project

## Overview
Полнофункциональное Android приложение с криптографической защитой данных, шифрованной БД, биометрической аутентификацией и встроенным браузером.

## ✅ Project Status
**ГОТОВО К СБОРКЕ В ANDROID STUDIO**

### Исправления и улучшения:
- ✅ Исправлена структура проекта (правильная директория src/)
- ✅ Все Kotlin файлы скопированы и переименованы
- ✅ Все XML ресурсы (layouts, manifests) на месте
- ✅ build.gradle.kts настроен с нужными зависимостями
- ✅ AndroidManifest.xml исправлен и актуален
- ✅ gradle.properties оптимизирован для Java 21
- ✅ Добавлены цвета, строки, темы и другие ресурсы
- ✅ Proguard rules для SQLCipher и Room

## 📱 Project Structure
```
CryptoContainer/
├── app/
│   ├── src/main/
│   │   ├── kotlin/com/crypto/container/
│   │   │   ├── ui/         (7 Activities + 2 Adapters)
│   │   │   ├── db/         (Room Database + DAO)
│   │   │   ├── security/   (Crypto, PinVault, SecureFlags)
│   │   │   ├── files/      (EncryptedFiles, Backup)
│   │   │   ├── util/       (Extensions)
│   │   │   └── App.kt
│   │   ├── res/
│   │   │   ├── layout/     (7 activity layouts)
│   │   │   ├── values/     (strings, colors, themes)
│   │   │   ├── drawable/   (icons)
│   │   │   ├── mipmap/     (launcher icons)
│   │   │   └── xml/        (network security config)
│   │   └── AndroidManifest.xml
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── local.properties

```

## 🚀 КАК СОБРАТЬ APK

### Вариант 1: В Android Studio (РЕКОМЕНДУЕТСЯ)
1. Откройте проект в Android Studio
2. Убедитесь что Android SDK установлен (SDK Manager)
3. Выберите Build → Build Bundle(s) / APK(s) → Build APK(s)
4. APK будет в `app/build/outputs/apk/debug/app-debug.apk`

### Вариант 2: Через Gradle (требует Android SDK)
```bash
export ANDROID_HOME=/path/to/android/sdk
gradle assembleDebug
```

## 🔐 Особенности приложения

### Безопасность
- **PIN-код**: Минимум 6 символов, PBKDF2 хеширование
- **Биометрия**: Поддержка отпечатка пальца/лица
- **SQLCipher**: Полностью зашифрованная база данных
- **FLAG_SECURE**: Защита от скриншотов
- **Auto-lock**: Автоматическая блокировка при паузе

### Функциональность
1. **MainActivity**: Главный экран, проверка инициализации
2. **UnlockActivity**: Ввод PIN и биометрическая аутентификация
3. **HomeActivity**: Главная страница с меню и заметками
4. **BrowserActivity**: Встроенный WebView браузер
5. **FileManagerActivity**: Управление файлами
6. **ViewerActivity**: Просмотр изображений
7. **SettingsActivity**: Настройки безопасности

## 📦 Зависимости
- AndroidX: Core, AppCompat, Constraint Layout, Lifecycle
- Room: Для локальной БД
- SQLCipher: Шифрование БД
- Biometric: Биометрическая аутентификация
- Security Crypto: Защищенное хранилище
- WebKit: Встроенный браузер

## 🎯 Следующие шаги
1. Откройте проект в Android Studio
2. Дайте Android Studio синхронизировать Gradle
3. Подключите устройство или запустите эмулятор
4. Выберите Build → Build APK(s)

## 📝 Notes
- Требует Android SDK 26+ (для targetSdk 35)
- Скомпилирован с Java 17/Kotlin
- Использует современные API и best practices

---
**Дата обновления**: 23 декабря 2024
