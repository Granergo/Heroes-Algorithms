@echo off
setlocal
cd /d "%~dp0"
set "LIB=libs\heroes_task_lib-1.0-SNAPSHOT.jar"
if not exist build\main mkdir build\main
if not exist build\test mkdir build\test
if not exist jars mkdir jars
javac --release 17 -encoding UTF-8 -cp "%LIB%" -d build\main src\programs\*.java || exit /b 1
jar --create --file jars\obf.jar -C build\main programs || exit /b 1
javac --release 17 -encoding UTF-8 -cp "%LIB%;jars\obf.jar" -d build\test tests\Checks.java || exit /b 1
java -cp "%LIB%;jars\obf.jar;build\test" Checks
exit /b %errorlevel%
