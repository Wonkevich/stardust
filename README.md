# Stardust - Better Experience

[![Twitch](publish/page/link_twitch.png)](https://twitch.tv/wonkevich) [![Telegram](publish/page/link_telegram.png)](https://t.me/wonkevich)

A client-side Minecraft mod that makes experience feel alive: picked up experience flies across your screen
straight into the experience bar, as classic orbs or glowing comets with trails, in any color you like.

**Русский** - [ниже](#русский).

![Glowing comets fly into the experience bar](publish/gifs/stardust_comets.gif)

## Features

- **Flight into the bar.** Picked up experience leaves the world from the point on the screen where it was,
  flies along an arc and lands in the bar exactly where the fill ends. If the orb was off screen, it rises from below.
- **Two looks.** Classic vanilla orbs (default) or comets: a bright head with rays and a soft trail
  that curls around the real orb.
- **Any color.** Vanilla, by value, a single color, a two-color gradient or a rainbow. A color picker with hex,
  rgb(), hsv() and color names. The experience bar and the level number can follow the same color.
- **Smooth bar.** The bar and the level number grow as each orb lands instead of jumping. A new level bursts into a ring of sparks.
- **Experience in menus.** In the enchanting table and the anvil the bar stays visible and spent levels fly into the item.
  Mending pulls experience into the repaired gear. On death the experience scatters out of the bar.
- **Melody.** Each orb in a row plays one note higher; after a pause the melody starts over.
- Experience picked up by other players flies to them and fades out. `/tick freeze` freezes the comets too.

Two looks:

![Comets on the left, classic orbs on the right](publish/gifs/looks_both.gif)

A new level:

![A new level: comets on the left, classic orbs on the right](publish/gifs/level_up_both.gif)

Any color:

![The color picker and comets in a violet and pink gradient](publish/gifs/colors.gif)

Enchanting:

![Spent levels fly into the item: comets on the left, classic orbs on the right](publish/gifs/enchanting_both.gif)

Stardust is client-side only: install it on your game, and it works on any server - vanilla, Paper, Folia,
with plugins. The server does not notice anything.

## Versions

| Minecraft | Fabric | Quilt | NeoForge | Forge |
|---|---|---|---|---|
| 26.3 | yes | Fabric file | yes | yes |
| 26.1.2 | yes | Fabric file | yes | yes |
| 1.21.11 | yes | Fabric file | yes | yes |
| 1.21.1 | yes | Fabric file | yes | yes |
| 1.20.1 | yes | Fabric file | Forge file | yes |

## Installation

| Loader | Put into `mods` |
|---|---|
| Fabric | Stardust + Fabric API. Mod Menu is optional, for the settings button |
| Quilt | Stardust for Fabric + Quilted Fabric API |
| NeoForge | Stardust only |
| Forge | Stardust only |

## Settings

Mod Menu -> Stardust (Fabric, Quilt), Mods -> Stardust -> Config (NeoForge, Forge), or the `/stardust` command.
The settings are saved to `config/stardust.json`.

- `/stardust style comets|classic` - the look.
- `/stardust color mode vanilla|value|solid|gradient|rainbow` - the color mode.
- `/stardust color a|b [color]` - the colors for solid and gradient modes; without a color it opens the color picker.
- `/stardust color speed 25..300` - the speed of the rainbow and gradient.
- `/stardust test [n]` - spawn up to 64 experience orbs around you, visible only to you, to see how it looks.

## Compatibility

Stardust only changes how experience orbs, the experience bar and the level number are drawn on the client.
It works alongside Sodium, Embeddium, Iris, Lithium, FerriteCore, ModernFix, ImmediatelyFast and Entity Culling.
With a shader pack the glow of the comets can look slightly different. Mods that redraw the experience bar themselves
may clash with it: in that case turn off the colored bar and level in the settings.

## Building from source

Each folder `stardust-<loader>-<version>` is a separate Gradle project. On Windows, `build-all.bat` builds every
version and puts the files into `release/<version>`. A single version: `gradlew build` inside its folder.
Details (in Russian) are in [BUILD.md](BUILD.md).

## License

The code is licensed under the [GNU LGPL-3.0](LICENSE) (together with the text of the [GNU GPL-3.0](COPYING) it is based on).

Forks are welcome and may use the original name, e.g. "Stardust Fork" or "Stardust Plus - a fork of Stardust", as long as:

- the name or description makes it clear that it is a fork;
- the description links to the original mod and credits its author (Wonkevich);
- the fork does not present itself as the official mod or as made by the original author.

Please use your own icon for your fork, so it is not confused with the original.

Author: **Wonkevich** - [twitch.tv/wonkevich](https://twitch.tv/wonkevich), [t.me/wonkevich](https://t.me/wonkevich)

---

## Русский

Клиентский мод для Minecraft, который оживляет опыт: подобранный опыт летит через экран прямо в полоску опыта -
классическими шариками или светящимися кометами с хвостами, в любом цвете.

### Что делает

- **Полёт в полоску.** Подобранный опыт отрывается от мира в той точке экрана, где был, летит по дуге и влетает
  в полоску ровно туда, где кончается заливка. Если шарика не было видно, опыт выныривает снизу.
- **Два вида.** Классические ванильные шарики (по умолчанию) или кометы: яркая голова с лучами и мягкий хвост,
  который закручивается дугами вокруг настоящего шарика.
- **Любой цвет.** Как в ванили, по ценности, один цвет, градиент из двух цветов или радуга. Палитра с hex-кодами,
  rgb(), hsv() и названиями цветов. Полоска опыта и цифра уровня могут быть в том же цвете.
- **Плавная полоска.** Полоска и цифра уровня растут, когда долетает шарик, а не рывком. Новый уровень - кольцо из искр.
- **Опыт в интерфейсах.** В столе зачарования и наковальне полоска видна, а потраченные уровни улетают в предмет.
  «Починка» затягивает опыт в чинящийся предмет. При смерти опыт разлетается из полоски.
- **Мелодия.** Каждый шарик подряд звучит на ноту выше, после паузы - снова с начала.
- Опыт, подобранный другими игроками, долетает до них и гаснет. `/tick freeze` замораживает и кометы.

Мод ставится только игроку и работает на любом сервере: ванильном, Paper, Folia, с плагинами - сервер ничего не замечает.

### Версии и установка

Minecraft 26.3, 26.1.2, 1.21.11, 1.21.1 и 1.20.1 - на каждой версии есть файлы для Fabric, NeoForge и Forge.
Quilt запускает файл для Fabric. Для NeoForge 1.20.1 подходит файл Forge 1.20.1.

| Загрузчик | В папку `mods` |
|---|---|
| Fabric | Stardust + Fabric API. Mod Menu - по желанию, для кнопки настроек |
| Quilt | Stardust для Fabric + Quilted Fabric API |
| NeoForge | только Stardust |
| Forge | только Stardust |

### Настройки

Mod Menu -> Stardust (Fabric, Quilt), «Моды -> Stardust -> Настроить» (NeoForge, Forge) или команда `/stardust`.
Файл настроек: `config/stardust.json`.

- `/stardust style comets|classic` - вид.
- `/stardust color mode vanilla|value|solid|gradient|rainbow` - режим цвета.
- `/stardust color a|b [цвет]` - цвета для режимов «один цвет» и «градиент»; без цвета открывается палитра.
- `/stardust color speed 25..300` - скорость радуги и градиента.
- `/stardust test [n]` - насыпать вокруг себя до 64 шариков опыта (видишь только ты), чтобы посмотреть, как выглядит.

### Совместимость

Stardust меняет только рисование шариков опыта, полоски опыта и цифры уровня на клиенте. Работает вместе с Sodium,
Embeddium, Iris, Lithium, FerriteCore, ModernFix, ImmediatelyFast и Entity Culling. С шейдерпаком свечение комет
может выглядеть чуть иначе. Моды, которые сами перерисовывают полоску опыта, могут конфликтовать - тогда выключи
в настройках цветную полоску и цветной уровень.

### Сборка из исходников

Каждая папка `stardust-<загрузчик>-<версия>` - отдельный проект Gradle. На Windows `build-all.bat` соберёт все версии
и сложит файлы в `release/<версия>`. Одна версия: `gradlew build` в её папке. Подробно - в [BUILD.md](BUILD.md).

### Лицензия

Код мода - под [GNU LGPL-3.0](LICENSE) (вместе с текстом [GNU GPL-3.0](COPYING), на который она опирается).
Можно изучать, менять и использовать в своих проектах и сборках; изменённые версии самого мода должны оставаться
открытыми под той же лицензией и указывать автора.

Форки приветствуются, и называть их можно с оригинальным именем, например «Stardust Fork» или
«Stardust Plus - a fork of Stardust». Условия:

- из названия или описания должно быть понятно, что это форк, а не оригинальный мод;
- в описании - ссылка на оригинал и имя автора (Wonkevich);
- нельзя выдавать форк за официальную версию или за версию от автора оригинала.

Логотип оригинала можно показывать рядом со ссылкой на оригинал, но иконкой своего проекта лучше сделать свою,
чтобы форк не путали с оригиналом.

Автор: **Wonkevich** - [twitch.tv/wonkevich](https://twitch.tv/wonkevich), [t.me/wonkevich](https://t.me/wonkevich)
