# Stardust - Better Experience

**English.** A client-side Minecraft mod for Fabric, Quilt, NeoForge and Forge: picked up experience flies across your
screen straight into the experience bar - as classic orbs or glowing comets with trails, in any color. Install it only
on your client: it works on any server. Settings: `/stardust`, Mod Menu (Fabric, Quilt) or the mods list
(NeoForge, Forge). License: LGPL-3.0-only.

**Русский** - ниже.

Клиентский мод для Fabric, Quilt, NeoForge и Forge: подобранный опыт летит через экран прямо в полоску опыта -
классическими шариками или светящимися кометами с хвостами. Ставится только игроку и работает на любом сервере:
ванильном, Paper, Folia, с плагинами - сервер ничего не замечает.

## Что делает

- **Полёт в полоску.** Подобранный опыт отрывается от мира в той точке экрана, где был, летит по дуге и влетает
  в полоску ровно туда, где кончается заливка. Если шарик не было видно, опыт выныривает снизу.
- **Два вида.** Классические ванильные шарики (по умолчанию) или кометы: яркая голова с лучами и мягкий хвост,
  который закручивается дугами вокруг настоящего шарика.
- **Цвет.** Как в ванили, по ценности, один цвет, градиент из двух цветов или радуга. Палитра с hex-кодами,
  rgb(), hsv() и названиями. Полоска опыта и цифра уровня могут быть в том же цвете.
- **Плавная полоска.** Полоска и цифра уровня растут, когда долетает шарик, а не рывком. Новый уровень - кольцо из искр.
- **Опыт в интерфейсах.** В столе зачарования и наковальне полоска видна поверх затемнения, а потраченные уровни
  улетают в предмет. «Починка» затягивает опыт в чинящийся предмет. При смерти опыт разлетается из полоски.
- **Мелодия.** Каждый шарик подряд звучит на ноту выше, пауза - снова с начала.
- Опыт, подобранный другими игроками, долетает до них и гаснет. `/tick freeze` замораживает и кометы.

## Настройки

Mod Menu -> Stardust (Fabric), «Моды -> Stardust -> Настроить» (NeoForge, Forge) или команда `/stardust`.
Файл: `config/stardust.json`.

- `/stardust style comets|classic` - вид.
- `/stardust color mode vanilla|value|solid|gradient|rainbow`, `/stardust color a|b [код]`, `/stardust color speed 25..300` - цвет.
- `/stardust test [n]` - насыпать вокруг себя n шариков опыта (видишь только ты): проверить, как выглядит, без мобов.

## Версии и сборка

Minecraft 26.3, 26.1.2, 1.21.11, 1.21.1 и 1.20.1 - на каждой версии Fabric (и Quilt через него), NeoForge и Forge.
На 1.20.1 NeoForge загружает файл Forge. Каждая папка `stardust-<загрузчик>-<версия>` - отдельный проект.

Двойной клик по `build-all.bat` соберёт всё и сложит готовые файлы в папку `release`.
Подробно - как собрать одну версию, что проверить, что ставить игрокам и как публиковать - в [BUILD.md](BUILD.md).

## Страница на Modrinth

Всё для страницы мода - в папке `publish`:

- `MODRINTH_INFO.md` - что вписать в каждое поле формы Modrinth, по порядку.
- `MODRINTH_DESCRIPTION.md` - оформленное описание (EN + RU) с пиксельными заголовками и картинками из `publish/page`.
  `make-description.bat` подставит ссылки на картинки из твоего репозитория и создаст `MODRINTH_DESCRIPTION_ready.md`.
- `MODRINTH_DESCRIPTION_plain.md` - то же простым текстом, без картинок.
- `stardust_icon_animated.gif` / `stardust_icon_512.png` - иконка проекта. Она же (128x128) лежит внутри мода.
- `gallery_banner.png` - баннер для галереи, `CHANGELOG_1.0.0.md` - список изменений для версии.

## GitHub

`publish.bat` - первый раз создаёт репозиторий на твоём аккаунте и выкладывает проект, дальше отправляет
изменения. Нужны Git и GitHub CLI (`winget install Git.Git GitHub.cli`) и один вход `gh auth login`.

## Как устроено (коротко)

- Рисование шарика опыта заменено своим (на Fabric через `EntityRendererRegistry`, на NeoForge через событие
  регистрации, на Forge - миксином в список рисовальщиков): лента-хвост и голова с добавочным смешиванием, как у молнии.
- Подбор: сервер присылает пакет «игрок подобрал шарик» - вместо ванильного «втягивания» запускаем комету
  в интерфейсе. Точка на экране считается по камере последнего кадра.
- Полоска опыта: показываем «отстающее» значение, к которому прибавляется доля, когда влетает комета.

## Лицензия

Код мода - под [GNU LGPL-3.0](LICENSE) (вместе с текстом [GNU GPL-3.0](COPYING), на который она опирается).
Можно изучать, менять и использовать в своих проектах и сборках; изменённые версии самого мода должны оставаться
открытыми под той же лицензией и указывать автора.

### Форки

Форки приветствуются, и называть их можно с оригинальным именем, например «Stardust Fork», «Stardust (fork)»
или «Stardust Plus - a fork of Stardust». Условия:

- из названия или описания должно быть понятно, что это форк, а не оригинальный мод;
- в описании - ссылка на оригинал и имя автора (Wonkevich);
- нельзя выдавать форк за официальную версию или за версию от автора оригинала.

Логотип оригинала можно показывать рядом со ссылкой на оригинал, но иконкой своего проекта лучше сделать свою,
чтобы форк не путали с оригиналом.

**License (English).** The code is licensed under the GNU LGPL-3.0 (see `LICENSE` and `COPYING`).
Forks are welcome and may use the original name, e.g. "Stardust Fork" or "Stardust Plus - a fork of Stardust", as long as:
the name or description makes it clear that it is a fork; the description links to the original mod and credits
its author (Wonkevich); and the fork does not present itself as the official mod or as made by the original author.
Please use your own icon for your fork, so it is not confused with the original.
