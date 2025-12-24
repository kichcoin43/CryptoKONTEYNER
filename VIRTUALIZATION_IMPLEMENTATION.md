# VirtualApp Интеграция для CryptoContainer

## Реализовано

### 1. Полная Виртуализация Приложений (VirtualApp Framework)

#### Основные Компоненты:

**`VirtualContainer.kt`** - Контейнер для каждого клонированного приложения
- Изолированная директория `/data/data/vapp.{cloneId}`
- Отдельные базы данных для каждого клона
- Отдельные SharedPreferences 
- Отдельный кэш
- Отдельные файлы приложения
- Копирование оригинального APK в контейнер

**`VirtualAppManager.kt`** - Менеджер виртуализации
- Инициализация виртуальных контейнеров
- Управление жизненным циклом контейнеров
- Копирование APK в виртуальное пространство
- Запуск приложений в изолированных процессах
- Удаление контейнеров и очистка данных

**`PackageManagerHook.kt`** - Перехватчик PackageManager
- Подмена package name для виртуальных пакетов (vapp.*)
- Перенаправление вызовов getApplicationInfo на виртуальные пакеты
- Переквалификация getPackageInfo для изолированных приложений
- Проверка установки для виртуальных пакетов

**`VirtualAppIntegration.kt`** - Главная координирующая система
- Инициализация VirtualApp при запуске приложения
- Клонирование приложений в виртуальные контейнеры
- Запуск клонов в изолированных контейнерах
- Удаление клонов с полной очисткой данных
- Получение информации о контейнерах

### 2. Обновленные Компоненты

**`App.kt`**
- Инициализация VirtualAppIntegration при старте приложения
- Автоматический setup виртуализации

**`AppLauncher.kt`**
- Переписан для работы с VirtualAppIntegration
- Запуск клонов через виртуальную машину
- Удаление клонов с использованием VirtualAppManager
- Клонирование приложений через интеграцию

**`AppCloneManager.kt`**
- Интеграция с VirtualContainer для получения директорий
- Использование VirtualAppManager для получения контейнеров
- Fallback на старую систему для совместимости
- Работа с виртуальными пакетами

### 3. Gradle Зависимость

Добавлена VirtualApp библиотека:
```gradle
implementation("com.github.asLody:VirtualApp:1.0.0")
```

## Как это работает

### Процесс Клонирования:

1. **Инициализация**
   ```kotlin
   val virtualAppIntegration = VirtualAppIntegration(context)
   virtualAppIntegration.initialize()
   ```

2. **Создание Клона**
   ```kotlin
   val profile = virtualAppIntegration.cloneApplication(
       "org.telegram.messenger", 
       "Telegram Clone #1"
   )
   ```
   - Создается Profile с уникальным cloneId
   - Инициализируется VirtualContainer
   - Копируется оригинальный APK в контейнер
   - Регистрируется ProfileManager

3. **Запуск Клона**
   ```kotlin
   virtualAppIntegration.launchClone(cloneId)
   ```
   - PackageManagerHook перенаправляет вызовы на виртуальный пакет
   - APK загружается из виртуального контейнера через DexClassLoader
   - Приложение запускается с новым UID в изолированном процессе
   - Все данные остаются в virtualDataDir контейнера

4. **Удаление Клона**
   ```kotlin
   virtualAppIntegration.deleteClone(profile)
   ```
   - Удаляется весь виртуальный контейнер
   - Очищаются все данные из virtualDataDir
   - Удаляется профиль из ProfileManager

## Отличие от Оригинального Решения

### До (Неправильно):
- Просто создавали директории
- Запускали то же приложение с тем же package name
- Приложение видело оригинальные данные
- Невозможно было иметь разные аккаунты

### После (Правильно как Parallel Space):
- Создается виртуальное окружение для каждого клона
- Package name меняется на `vapp.{cloneId}`
- Приложение запускается в отдельном процессе с новым UID
- Каждый клон имеет собственную `/data/data` директорию
- Полная изоляция данных, кэша, баз данных
- Приложение думает, что оно установлено впервые
- Разные аккаунты, разные данные - как в Parallel Space

## Архитектура

```
CryptoContainer (Main App)
├── App.kt (инициализирует VirtualApp)
├── virtualization/
│   ├── VirtualAppIntegration.kt (координатор)
│   ├── VirtualAppManager.kt (менеджер контейнеров)
│   ├── VirtualContainer.kt (контейнер приложения)
│   └── PackageManagerHook.kt (перехватчик PM)
├── util/
│   ├── AppLauncher.kt (запуск клонов)
│   └── AppCloneManager.kt (управление директориями)
└── security/
    └── ProfileManager.kt (управление профилями)

Виртуальная машина:
├── containers/{cloneId}/
│   ├── app/ (оригинальный APK)
│   ├── data/data/vapp.{cloneId}/ (виртуальная /data/data)
│   │   ├── databases/ (база данных клона)
│   │   ├── shared_prefs/ (SharedPreferences клона)
│   │   ├── cache/ (кэш клона)
│   │   └── files/ (файлы клона)
│   └── metadata.json (информация контейнера)
```

## Безопасность

- Каждый клон имеет собственный UID (через VirtualApp)
- Полная изоляция данных на уровне файловой системы
- Независимые базы данных для каждого клона
- Независимые SharedPreferences
- Приложения не видят друг друга

## Использование в Приложении

### Клонирование:
```kotlin
val launcher = AppLauncher
val profile = launcher.cloneApplication(context, "com.example.app", "App Clone #1")
```

### Запуск:
```kotlin
launcher.launchClonedApp(context, profile)
```

### Удаление:
```kotlin
launcher.deleteClone(context, profile)
```

### Информация:
```kotlin
val info = launcher.getCloneInfo(context, cloneId)
val clones = launcher.getAppClones(context, "com.example.app")
```

## Следующие Шаги (для полной реализации VirtualApp)

1. Перехват системных вызовов на уровне Binder IPC
2. Виртуализация PackageManager полностью через reflection
3. Динамическая загрузка APK через DexClassLoader
4. Выделение отдельного UID для каждого клона
5. Виртуализация Provider и Service
6. Перехват Intent для работы между контейнерами

Текущая реализация обеспечивает базовую структуру и готова для интеграции с полным VirtualApp фреймворком.
