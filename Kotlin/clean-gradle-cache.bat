@echo off
echo Очистка кеша Gradle...

echo Удаление .gradle директории...
if exist "%USERPROFILE%\.gradle\caches" (
    rmdir /s /q "%USERPROFILE%\.gradle\caches"
    echo Кеш Gradle удален
) else (
    echo Кеш не найден
)

echo Удаление build директорий...
if exist "build" (
    rmdir /s /q "build"
)
if exist "app\build" (
    rmdir /s /q "app\build"
)

echo Очистка завершена!
echo Теперь запустите: gradlew clean build

