@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"
rem Собирает Stardust для всех версий игры и всех загрузчиков: Fabric, Forge, NeoForge.
rem Файл Fabric подходит и для Quilt. Готовые файлы - в папке release, по версиям игры; отчёты сборки - в папке logs.
rem Первый раз долго: каждая версия скачивает свою игру и инструменты, а если нужной Java нет - и её.

set "ROOT=%~dp0"
if not exist "%ROOT%logs" mkdir "%ROOT%logs"
if not exist "%ROOT%release" mkdir "%ROOT%release"

powershell -NoProfile -ExecutionPolicy Bypass -File "%ROOT%tools\unpack-ports.ps1" -Root "%ROOT%." > "%ROOT%logs\unpack.log" 2>&1
if errorlevel 1 goto unpack_failed

set "OK="
set "FAIL="
for /d %%D in ("%ROOT%stardust-*") do call :build "%%~fD" "%%~nxD"

echo.
echo Собрались:%OK%
echo С ошибками:%FAIL%
echo.
echo Файлы модов - в папке release, по версиям игры. Отчёт по каждой версии - в папке logs.
echo Файл Fabric подходит и для Quilt. Для NeoForge 1.20.1 ставь файл Forge 1.20.1.
goto done

:unpack_failed
echo Не получилось распаковать stardust-ports.zip - подробности в logs\unpack.log
goto done

:build
setlocal
set "PORT=%~1"
set "NAME=%~2"
set "LOG=%ROOT%logs\%NAME%.log"
for /f "tokens=2,3 delims=-" %%A in ("%NAME%") do (
	set "LOADER=%%A"
	set "MC=%%B"
)
echo === %NAME% ===

powershell -NoProfile -ExecutionPolicy Bypass -File "%ROOT%tools\prepare-port.ps1" -Port "%PORT%" > "%LOG%" 2>&1
if errorlevel 1 goto build_prepare_failed

set "JDKFILE=%TEMP%\stardust-jdk.txt"
del /q "%JDKFILE%" 2>nul
echo    подбираю Java...
powershell -NoProfile -ExecutionPolicy Bypass -File "%ROOT%tools\pick-jdk.ps1" -Port "%PORT%" -Out "%JDKFILE%" >> "%LOG%" 2>&1
if errorlevel 1 goto build_java_failed
set /p JDK=<"%JDKFILE%"
set "JAVA_HOME=%JDK%"
set "PATH=%JDK%\bin;%PATH%"

echo    собираю...
pushd "%PORT%"
call gradlew.bat clean build --no-daemon --no-build-cache >> "%LOG%" 2>&1
set "ERR=%ERRORLEVEL%"
popd
if not "%ERR%"=="0" goto build_failed

if not exist "%ROOT%release\%MC%" mkdir "%ROOT%release\%MC%"
del /q "%ROOT%release\%MC%\stardust-%LOADER%-*.jar" 2>nul
set "EMPTY="
for %%J in ("%PORT%\build\libs\*.jar") do call :copy_jar "%%~fJ" "%%~nxJ"
if defined EMPTY goto build_empty
echo    готово
endlocal & set "OK=%OK% %~2"
exit /b 0

:build_prepare_failed
echo    не удалось подготовить сборку - подробности в logs\%NAME%.log
endlocal & set "FAIL=%FAIL% %~2"
exit /b 0

:build_java_failed
echo    не нашлась и не скачалась нужная Java - подробности в logs\%NAME%.log
endlocal & set "FAIL=%FAIL% %~2"
exit /b 0

:build_empty
echo    в собранном файле нет кода мода - файл не скопирован, подробности в logs\%NAME%.log
endlocal & set "FAIL=%FAIL% %~2"
exit /b 0

:build_failed
echo    ошибка сборки - подробности в logs\%NAME%.log
endlocal & set "FAIL=%FAIL% %~2"
exit /b 0

:copy_jar
echo %~2 | findstr /i /c:"-sources" /c:"-dev" /c:"-slim" >nul && exit /b 0
tar -tf "%~1" 2>nul | findstr /i /e /c:".class" >nul
if errorlevel 1 goto copy_jar_empty
copy /y "%~1" "%ROOT%release\%MC%\" >nul
exit /b 0

:copy_jar_empty
set "EMPTY=1"
exit /b 0

:done
echo.
pause
