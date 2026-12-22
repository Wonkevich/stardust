# Stardust - данные для CurseForge

Все поля по порядку, как их спрашивает CurseForge. Копируй значения как есть.

- Кабинет автора: https://authors.curseforge.com
- Создать проект: https://authors.curseforge.com/#/projects/create/choose-game

## 0. Перед началом

1. Собери моды: `build-all.bat` (файлы окажутся в `release`, по версиям игры).
2. Выложи проект на GitHub: `publish.bat` (репозиторий - **public**). В конце он сам запустит `make-description.bat`,
   и появится `publish\curseforge\CURSEFORGE_DESCRIPTION_ready.md` - описание со ссылками на картинки.
   Если GitHub уже есть, просто запусти `make-description.bat`.

## 1. Создание проекта (Create Project)

| Поле | Значение |
|---|---|
| Game | Minecraft |
| Class | Mods |
| Name | `Stardust - Better Experience` |
| Summary | см. ниже |
| Logo | `publish/curseforge/stardust_logo_400.png` (400x400 - CurseForge принимает только такой размер) |
| Main category | `Cosmetic` |
| Additional categories | `Utility & QoL` |
| License | `GNU Lesser General Public License version 3 (LGPLv3)` |

**Summary** (одно предложение, как просит CurseForge):

```
Picked up experience flies across your screen into the experience bar - classic orbs or glowing comets in any color.
```

Если имени нет в списке категорий - бери ближайшее по смыслу: внешний вид (Cosmetic) и удобство (Utility, QoL).
Лишние категории не ставь: за них отправляют на доработку.

## 2. Описание (Description)

- Если в редакторе есть выбор формата - выбери **Markdown**.
- Вставь `publish\curseforge\CURSEFORGE_DESCRIPTION_ready.md` целиком.
- Английский идёт первым, русский - ниже: CurseForge требует, чтобы английский был первым.
- Кнопки Twitch и Patreon уже стоят в самом низу - туда, где CurseForge разрешает донаты и соцсети.
- В описании только записи из игры (`publish/gifs`), рисунков нет. Картинки берутся с GitHub, поэтому сначала `publish.bat`,
  потом вставляй описание. Копируй из Блокнота и вставляй через Ctrl+Shift+V, иначе редактор обернёт текст в блок кода.

## 3. Ссылки (Project settings → Links / Source)

| Поле | Значение |
|---|---|
| Source | ссылка на репозиторий GitHub из `publish.bat` |
| Issues | `<ссылка на репозиторий>/issues` |
| Donation | Patreon: `https://www.patreon.com/cw/Wonkevich` (если есть такое поле) |

Ссылки на скачивание мода в обход CurseForge запрещены. Ссылка на исходный код на GitHub - можно.

## 4. Картинки (Images / Gallery)

| Файл | Title | Description |
|---|---|---|
| `publish/gifs/stardust_comets.gif` | `Comets` | `Glowing comets fly into the experience bar` |
| `publish/gifs/stardust_classic.gif` | `Classic orbs` | `Vanilla-style orbs fly into the experience bar` |
| `publish/gifs/looks_both.gif` | `Two looks` | `Comets on the left, classic orbs on the right` |
| `publish/gifs/into_bar.gif` | `Into the bar` | `Comets land where the fill ends` |
| `publish/gifs/level_up_both.gif` | `Level up` | `The moment of a new level in both looks` |
| `publish/gifs/colors.gif` | `Colors` | `The color picker and comets in a two-color gradient` |
| `publish/gifs/enchanting_both.gif` | `Enchanting` | `Spent levels fly from the bar into the item` |

- Всё это записи из игры. Рисунки из `publish/page` и баннер в галерею не нужны.
- Если CurseForge не примет гифку по размеру (самая большая - comets, 4 МБ), пропусти её: в описании она всё равно есть.

## 5. Файлы (Upload File)

Один файл - одна загрузка, всего 14, из папки `release` по подпапкам версий игры. У всех одинаково:

- **Release type:** Release (CurseForge требует хотя бы один Release, иначе мод не попадёт в приложение).
- **Changelog:** `publish/CHANGELOG_1.0.0.md`, формат Markdown. Без списка изменений файл не примут.
- **Environment:** Client (если есть такое поле).

Загружай от старых версий игры к новым, 26.3 - последней.

| Файл в `release` | Display name | Game versions и загрузчики | Java | Related projects |
|---|---|---|---|---|
| `1.20.1\stardust-fabric-1.0.0+1.20.1.jar` | `Stardust 1.0.0 (Fabric 1.20.1)` | `1.20.1`, Fabric, Quilt | 17 | Fabric API - Required, Mod Menu - Optional |
| `1.20.1\stardust-forge-1.0.0+1.20.1.jar` | `Stardust 1.0.0 (Forge 1.20.1)` | `1.20.1`, Forge, NeoForge | 17 | нет |
| `1.21.1\stardust-fabric-1.0.0+1.21.1.jar` | `Stardust 1.0.0 (Fabric 1.21.1)` | `1.21.1`, Fabric, Quilt | 21 | Fabric API - Required, Mod Menu - Optional |
| `1.21.1\stardust-neoforge-1.0.0+1.21.1.jar` | `Stardust 1.0.0 (NeoForge 1.21.1)` | `1.21.1`, NeoForge | 21 | нет |
| `1.21.1\stardust-forge-1.0.0+1.21.1.jar` | `Stardust 1.0.0 (Forge 1.21.1)` | `1.21.1`, Forge | 21 | нет |
| `1.21.11\stardust-fabric-1.0.0+1.21.11.jar` | `Stardust 1.0.0 (Fabric 1.21.11)` | `1.21.11`, Fabric, Quilt | 21 | Fabric API - Required, Mod Menu - Optional |
| `1.21.11\stardust-neoforge-1.0.0+1.21.11.jar` | `Stardust 1.0.0 (NeoForge 1.21.11)` | `1.21.11`, NeoForge | 21 | нет |
| `1.21.11\stardust-forge-1.0.0+1.21.11.jar` | `Stardust 1.0.0 (Forge 1.21.11)` | `1.21.11`, Forge | 21 | нет |
| `26.1.2\stardust-fabric-1.0.0+26.1.2.jar` | `Stardust 1.0.0 (Fabric 26.1.2)` | `26.1.2`, Fabric, Quilt | 25 | Fabric API - Required, Mod Menu - Optional |
| `26.1.2\stardust-neoforge-1.0.0+26.1.2.jar` | `Stardust 1.0.0 (NeoForge 26.1.2)` | `26.1.2`, NeoForge | 25 | нет |
| `26.1.2\stardust-forge-1.0.0+26.1.2.jar` | `Stardust 1.0.0 (Forge 26.1.2)` | `26.1.2`, Forge | 25 | нет |
| `26.3\stardust-fabric-1.0.0+26.3.jar` | `Stardust 1.0.0 (Fabric 26.3)` | `26.3`, Fabric, Quilt | 25 | Fabric API - Required, Mod Menu - Optional |
| `26.3\stardust-neoforge-1.0.0+26.3.jar` | `Stardust 1.0.0 (NeoForge 26.3)` | `26.3`, NeoForge | 25 | нет |
| `26.3\stardust-forge-1.0.0+26.3.jar` | `Stardust 1.0.0 (Forge 26.3)` | `26.3`, Forge | 25 | нет |

- Quilt запускает Fabric-моды как есть, поэтому у Fabric-файлов отмечены оба загрузчика: CurseForge просит отмечать
  все загрузчики, на которых мод работает.
- Для 1.20.1 отдельного файла NeoForge нет: NeoForge 1.20.1 запускает моды Forge, поэтому у Forge-файла 1.20.1
  отмечены Forge и NeoForge.
- Если какой-то версии игры ещё нет в списке - значит, CurseForge её пока не добавил. Тогда выложи этот файл позже.

## 6. Отправка

- Проект уходит на проверку сам, когда загружен первый файл. Поэтому описание, ссылки и картинки заполни до файлов.
- Проверь предпросмотр страницы: английский сверху, картинки открываются, кнопки внизу.
- Обычно проверяют от нескольких минут до трёх рабочих дней.
- Если вернут на доработку - исправь то, что написано в письме, и отправь снова. Проект не удаляй и не создавай
  заново: CurseForge прямо просит так не делать.
