@if "%DEBUG%"=="" @echo off
@rem Gradle startup script for Windows
set APP_BASE_NAME=%~n0
set CLASSPATH=%~dp0gradle\wrapper\gradle-wrapper.jar
java -cp %CLASSPATH% org.gradle.wrapper.GradleWrapperMain %*
