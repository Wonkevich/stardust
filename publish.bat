@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

rem Выкладывает проект на твой GitHub: первый раз создаёт репозиторий, потом просто отправляет новые изменения.
rem Автор коммитов - ты: имя и почта из настроек git.

where git >nul 2>nul
if errorlevel 1 goto no_git
where gh >nul 2>nul
if errorlevel 1 goto no_gh

gh auth status >nul 2>nul
if errorlevel 1 gh auth login
gh auth status >nul 2>nul
if errorlevel 1 goto no_auth

git config user.name >nul 2>nul
if not errorlevel 1 goto have_name
set "GITNAME="
set /p "GITNAME=Твой ник для коммитов: "
git config --global user.name "%GITNAME%"
:have_name

git config user.email >nul 2>nul
if not errorlevel 1 goto have_mail
set "GITMAIL="
set /p "GITMAIL=Почта для коммитов, лучше адрес users.noreply.github.com: "
git config --global user.email "%GITMAIL%"
:have_mail

echo Коммиты будут от:
git config user.name
git config user.email
echo.

if exist ".git" goto update

set "REPO=stardust"
set /p "REPO=Название репозитория [stardust]: "
set "VIS=public"
set /p "VIS=Видимость - public или private [public]: "

git init -b main
if errorlevel 1 goto fail
git add -A
git commit -m "Stardust - Better Experience 1.0.0"
if errorlevel 1 goto fail
gh repo create "%REPO%" --%VIS% --source . --push --description "Stardust - Better Experience: picked up experience flies into your experience bar, classic orbs or glowing comets in any color. Client-side Minecraft mod for Fabric, NeoForge and Forge."
if errorlevel 1 goto create_failed

echo.
echo Готово. Ссылку на репозиторий вставь на Modrinth и CurseForge в поле Source.
call "%~dp0make-description.bat"
gh repo view --web
goto done

:update
git add -A
git diff --cached --quiet
if not errorlevel 1 goto nothing
set "MSG=Update"
set /p "MSG=Коротко, что поменялось [Update]: "
git commit -m "%MSG%"
if errorlevel 1 goto fail
git push
if errorlevel 1 goto fail
echo.
echo Готово.
goto done

:nothing
echo Изменений нет - отправлять нечего.
goto done

:no_git
echo Не найден Git. Установи командой: winget install Git.Git
echo Потом закрой это окно и запусти батник заново.
goto done

:no_gh
echo Не найден GitHub CLI. Установи командой: winget install GitHub.cli
echo Потом закрой это окно и запусти батник заново.
goto done

:no_auth
echo Вход в GitHub не выполнен. Запусти в командной строке: gh auth login
goto done

:create_failed
echo.
echo Не получилось создать репозиторий на GitHub.
echo Если такое имя уже занято - запусти батник ещё раз: он спросит название заново.
rmdir /s /q ".git" 2>nul
goto done

:fail
echo.
echo Что-то пошло не так - пришли скриншот этого окна.
goto done

:done
echo.
pause
