@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

rem Подставляет в описания для Modrinth и CurseForge ссылки на картинки и гифки из твоего репозитория GitHub.
rem Результат: publish\MODRINTH_DESCRIPTION_ready.md и publish\curseforge\CURSEFORGE_DESCRIPTION_ready.md.

set URL=
for /f "usebackq delims=" %%U in (`gh repo view --json url -q .url 2^>nul`) do set URL=%%U
if "%URL%"=="" (
	echo Репозиторий не найден. Сначала выложи проект: publish.bat
	pause
	exit /b 1
)

set RAW=%URL:https://github.com/=https://raw.githubusercontent.com/%/main/publish/
powershell -NoProfile -Command "$u = New-Object Text.UTF8Encoding $false; foreach ($p in @(@('publish\MODRINTH_DESCRIPTION.md','publish\MODRINTH_DESCRIPTION_ready.md'), @('publish\curseforge\CURSEFORGE_DESCRIPTION.md','publish\curseforge\CURSEFORGE_DESCRIPTION_ready.md'))) { $t = [IO.File]::ReadAllText($p[0]); [IO.File]::WriteAllText($p[1], $t.Replace('IMAGES_URL/', '%RAW%'), $u) }"

echo Готово:
echo   publish\MODRINTH_DESCRIPTION_ready.md
echo   publish\curseforge\CURSEFORGE_DESCRIPTION_ready.md
echo Картинки берутся отсюда: %RAW%
echo Репозиторий должен быть публичным, иначе картинки не откроются.
pause
