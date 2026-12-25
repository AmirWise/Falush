@echo off
setlocal
cd /d "%~dp0"

if not defined JAVA_HOME set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
if not exist "%JAVA_HOME%\bin\keytool.exe" (
    echo JDK not found. Set JAVA_HOME and run again.
    goto :fail
)

if not exist debug.keystore (
    "%JAVA_HOME%\bin\keytool.exe" -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
    if errorlevel 1 goto :fail
)

call gradlew.bat :app:assembleDebug
if errorlevel 1 goto :fail

explorer "app\build\outputs\apk\debug"
pause
exit /b 0

:fail
echo Build failed.
pause
exit /b 1
