@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion
rem Собирает Stardust для Minecraft 26.3: Fabric (подходит и для Quilt), NeoForge и Forge.
rem Готовые файлы - в папке release\26.3, отчёты сборки - в папке logs. Первый раз долго: скачиваются игра и инструменты.

set ROOT=%~dp0
set "OUT=%ROOT%release\26.3"

rem Forge 26.3 лежит в архиве с другими версиями: достаём только его, архив не трогаем
if not exist "%ROOT%stardust-forge-26.3" if exist "%ROOT%stardust-ports.zip" (
	echo Достаю stardust-forge-26.3 из stardust-ports.zip...
	tar -xf "%ROOT%stardust-ports.zip" -C "%ROOT%." stardust-forge-26.3
)
if not exist "%OUT%" mkdir "%OUT%"
if not exist "%ROOT%logs" mkdir "%ROOT%logs"
del /q "%OUT%\*.jar" 2>nul
set OK=
set FAIL=

for %%N in (stardust-fabric-26.3 stardust-neoforge-26.3 stardust-forge-26.3) do (
	echo === %%N ===
	set "PORT=%ROOT%%%N"
	set "LOG=%ROOT%logs\%%N.log"

	if not exist "!PORT!" (
		set FAIL=!FAIL! %%N
		echo    нет папки %%N
	) else (
		powershell -NoProfile -ExecutionPolicy Bypass -File "%ROOT%tools\prepare-port.ps1" -Port "!PORT!" > "!LOG!" 2>&1

		if errorlevel 1 (
			set FAIL=!FAIL! %%N
			echo    не удалось подготовить сборку - подробности в logs\%%N.log
		) else (
			pushd "!PORT!"
			call gradlew.bat clean build --no-daemon >> "!LOG!" 2>&1

			if errorlevel 1 (
				set FAIL=!FAIL! %%N
				echo    ошибка - подробности в logs\%%N.log
			) else (
				set OK=!OK! %%N
				for %%J in (build\libs\*.jar) do (
					echo %%~nxJ | findstr /i /c:"-sources" /c:"-dev" /c:"-slim" >nul || copy /y "%%J" "%OUT%\" >nul
				)
				echo    готово
			)

			popd
		)
	)
)

echo.
echo Собрались:  !OK!
echo С ошибками: !FAIL!
echo.
echo Файлы модов - в папке release\26.3. Отчёт по каждой версии - в папке logs.
pause
