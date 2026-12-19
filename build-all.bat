@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion
rem Собирает Stardust для всех версий и загрузчиков. Готовые файлы - в папке release, отчёты сборки - в папке logs.
rem Первый раз долго: каждая версия скачивает свою игру и инструменты.

set ROOT=%~dp0

rem Версии, которых ещё нет папками, лежат в архиве: распаковываем один раз
if exist "%ROOT%stardust-ports.zip" (
	echo Распаковываю stardust-ports.zip...
	tar -xf "%ROOT%stardust-ports.zip" -C "%ROOT%." && del "%ROOT%stardust-ports.zip"
)
if not exist "%ROOT%release" mkdir "%ROOT%release"
if not exist "%ROOT%logs" mkdir "%ROOT%logs"
del /q "%ROOT%release\*.jar" 2>nul
set OK=
set FAIL=

for /d %%D in ("%ROOT%stardust-*") do (
	echo === %%~nxD ===
	set "LOG=%ROOT%logs\%%~nxD.log"
	powershell -NoProfile -ExecutionPolicy Bypass -File "%ROOT%tools\prepare-port.ps1" -Port "%%D" > "!LOG!" 2>&1

	if errorlevel 1 (
		set FAIL=!FAIL! %%~nxD
		echo    не удалось подготовить сборку - подробности в logs\%%~nxD.log
	) else (
		pushd "%%D"
		call gradlew.bat clean build --no-daemon >> "!LOG!" 2>&1

		if errorlevel 1 (
			set FAIL=!FAIL! %%~nxD
			echo    ошибка - подробности в logs\%%~nxD.log
		) else (
			set OK=!OK! %%~nxD
			for %%J in (build\libs\*.jar) do (
				echo %%~nxJ | findstr /i /c:"-sources" /c:"-dev" /c:"-slim" >nul || copy /y "%%J" "%ROOT%release\" >nul
			)
			echo    готово
		)

		popd
	)
)

echo.
echo Собрались:  !OK!
echo С ошибками: !FAIL!
echo.
echo Файлы модов - в папке release. Отчёт по каждой версии - в папке logs.
pause
