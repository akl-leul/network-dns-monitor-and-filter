@echo off
setlocal
set "SCRIPT_DIR=%~dp0"
if exist "C:\Program Files\Java\jdk-27\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Java\jdk-27"
)
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
pushd "%SCRIPT_DIR%"
call "%SCRIPT_DIR%gradlew.bat" :ipmanager-application:run --quiet --console=plain --args="--cli --dns-port=5300 --http-port=8080 --upstream=8.8.8.8 %*"
set "EXIT_CODE=%ERRORLEVEL%"
popd
exit /b %EXIT_CODE%
