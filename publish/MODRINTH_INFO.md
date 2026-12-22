# Stardust - данные для формы Modrinth

Все поля по порядку, как их спрашивает Modrinth. Копируй значения как есть.

## 1. Создание проекта (Create a project)

| Поле | Значение |
|---|---|
| Name | `Stardust - Better Experience` |
| URL (slug) | `stardust-better-experience` (короткое `stardust`, скорее всего, занято) |
| Visibility | не Public, пока поддержка не ответит (см. раздел 3a) |
| Summary | см. ниже |

**Summary** (EN, 193 символов, лимит 256):

```
Picked up experience flies across your screen into the experience bar, which fills as each orb lands. Classic orbs or glowing comets with trails, in any color. Client-side, works on any server.
```

## 2. Иконка

У Modrinth с 13 августа 2026 правило: картинки, сделанные или изменённые генеративным ИИ, нельзя ставить
никуда на страницу - ни в иконку, ни в галерею, ни в описание. Рисунки из `publish/page`, баннер и иконки из `publish`
нарисованы кодом, который написан с помощью ИИ, поэтому на Modrinth их не используем (на CurseForge - можно).

Варианты иконки:
- вырезать квадрат из своего скриншота игры (например, комета влетает в полоску опыта), 512x512 или меньше, до 256 KiB;
- нарисовать самому (Modrinth прямо пишет, что даже простой рисунок от руки лучше, чем картинка от ИИ);
- оставить без иконки.

## 3. Описание (Description)

`publish/MODRINTH_DESCRIPTION.md` - текст без рисунков, сверху две твои гифки из игры
(`publish/gifs/stardust_comets.gif`, `publish/gifs/stardust_classic.gif`).

1. Выложи проект через `publish.bat` (репозиторий должен быть **public**, иначе гифки не откроются).
2. Запусти `make-description.bat` - он подставит ссылки и создаст `publish/MODRINTH_DESCRIPTION_ready.md`.
3. Вставь `MODRINTH_DESCRIPTION_ready.md` целиком в описание проекта.

## 3a. Раскрытие ИИ (Settings → Disclosures)

Обязательно с 13 августа 2026 (правила Modrinth, раздел 6). Отметка ставится переключателем, а не текстом
в описании, и, по словам Modrinth, не влияет на место в поиске и на доход.

| Поле | Значение |
|---|---|
| Contains AI-generated content | включить |
| AI-generated code | да - большая часть кода написана с помощью ИИ |
| AI-generated text | да - описание и список изменений |
| AI-generated assets | да - иконка мода внутри jar и рисунки для CurseForge |

Важно: по правилам (https://modrinth.com/legal/rules, раздел 6) проект, который в основном или целиком сделан ИИ, нельзя
выкладывать публично. Большая часть кода Stardust написана с помощью ИИ, поэтому до отправки спроси у поддержки Modrinth,
допустят ли его. В вопросе скажи про долю ИИ прямо. Пока ответа нет, публикуй на GitHub и CurseForge.

## 4. Настройки проекта (Settings)

| Поле | Значение |
|---|---|
| Project type | Mod |
| Categories (основные) | `Decoration` |
| Additional categories | `Utility` |
| Environment | **Client-side only** (Client: Required, Server: Unsupported) |
| License | `GNU Lesser General Public License v3.0 only` (LGPL-3.0-only) |
| Source code | ссылка на репозиторий GitHub из `publish.bat` - помогает модерации |
| Issue tracker | `<ссылка на репозиторий>/issues` |
| Wiki, Discord | не указывать |

## 5. Ссылки и донаты (Links → Donation links)

| Платформа | Ссылка |
|---|---|
| Patreon | `https://www.patreon.com/cw/Wonkevich` |

## 6. Галерея (Gallery)

Только кадры из игры - рисунки сюда нельзя (см. раздел 2).

| Файл | Title | Description | Featured |
|---|---|---|---|
| `publish/gifs/stardust_comets.gif` | `Comets` | `Glowing comets fly into the experience bar` | да |
| `publish/gifs/stardust_classic.gif` | `Classic orbs` | `Vanilla-style orbs fly into the experience bar` | нет |

Если Modrinth не примет гифку по размеру (comets - 8 МБ), запиши покороче.
Добавь 3-4 своих скриншота: кометы над травой ночью, полёт в полоску, кольцо нового уровня, стол зачарования,
ферма опыта. Быстро без мобов - `/stardust test 30`.

## 7. Версии (Create a version)

Всего 14 файлов из папки `release`, по подпапкам версий игры. Каждый файл - отдельная версия на Modrinth.
У всех одинаково:

- **Version name:** `Stardust 1.0.0 (<загрузчик> <версия игры>)`, например `Stardust 1.0.0 (Fabric 1.21.1)`.
- **Release channel:** Release.
- **Environment:** Client-side only.
- **Changelog:** `publish/CHANGELOG_1.0.0.md`.

Загружай от старых версий игры к новым, 26.3 - последней: Modrinth показывает сверху то, что загружено последним.

| Файл в `release` | Version number | Loaders | Game versions | Dependencies |
|---|---|---|---|---|
| `1.20.1\stardust-fabric-1.0.0+1.20.1.jar` | `1.0.0+1.20.1-fabric` | Fabric, Quilt | `1.20.1` | Fabric API - Required, Mod Menu - Optional |
| `1.20.1\stardust-forge-1.0.0+1.20.1.jar` | `1.0.0+1.20.1-forge` | Forge, NeoForge | `1.20.1` | нет |
| `1.21.1\stardust-fabric-1.0.0+1.21.1.jar` | `1.0.0+1.21.1-fabric` | Fabric, Quilt | `1.21.1` | Fabric API - Required, Mod Menu - Optional |
| `1.21.1\stardust-neoforge-1.0.0+1.21.1.jar` | `1.0.0+1.21.1-neoforge` | NeoForge | `1.21.1` | нет |
| `1.21.1\stardust-forge-1.0.0+1.21.1.jar` | `1.0.0+1.21.1-forge` | Forge | `1.21.1` | нет |
| `1.21.11\stardust-fabric-1.0.0+1.21.11.jar` | `1.0.0+1.21.11-fabric` | Fabric, Quilt | `1.21.11` | Fabric API - Required, Mod Menu - Optional |
| `1.21.11\stardust-neoforge-1.0.0+1.21.11.jar` | `1.0.0+1.21.11-neoforge` | NeoForge | `1.21.11` | нет |
| `1.21.11\stardust-forge-1.0.0+1.21.11.jar` | `1.0.0+1.21.11-forge` | Forge | `1.21.11` | нет |
| `26.1.2\stardust-fabric-1.0.0+26.1.2.jar` | `1.0.0+26.1.2-fabric` | Fabric, Quilt | `26.1.2` | Fabric API - Required, Mod Menu - Optional |
| `26.1.2\stardust-neoforge-1.0.0+26.1.2.jar` | `1.0.0+26.1.2-neoforge` | NeoForge | `26.1.2` | нет |
| `26.1.2\stardust-forge-1.0.0+26.1.2.jar` | `1.0.0+26.1.2-forge` | Forge | `26.1.2` | нет |
| `26.3\stardust-fabric-1.0.0+26.3.jar` | `1.0.0+26.3-fabric` | Fabric, Quilt | `26.3` | Fabric API - Required, Mod Menu - Optional |
| `26.3\stardust-neoforge-1.0.0+26.3.jar` | `1.0.0+26.3-neoforge` | NeoForge | `26.3` | нет |
| `26.3\stardust-forge-1.0.0+26.3.jar` | `1.0.0+26.3-forge` | Forge | `26.3` | нет |

- Quilt запускает Fabric-файлы как есть, поэтому у Fabric-файлов отмечены оба загрузчика.
- Для 1.20.1 отдельного файла NeoForge нет: NeoForge 1.20.1 запускает моды Forge, поэтому у Forge-файла 1.20.1
  отмечены Forge и NeoForge.
- Если Modrinth сам предложит загрузчики и версии по файлу - проверь, что они совпадают с таблицей.

## 8. Перед отправкой на модерацию

- Собрать свежие jar: `build-all.bat` (файлы окажутся в `release`, по версиям игры).
- Проверить каждый файл в игре: зайти в мир, `/stardust test 20`, `/stardust style comets`, `/kill`.
- Зайти в мир, проверить `/stardust test` и подбор опыта с моба.
- Проверить, что в Mod Menu (Fabric) и в списке модов (NeoForge, Forge) у мода иконка и открываются настройки.
- Заполнить галерею своими скриншотами и гифками из игры.
- Включить раскрытие ИИ (раздел 3a).
- Отправить на модерацию (Submit for review).
