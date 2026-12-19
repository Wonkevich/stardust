# Stardust - данные для формы Modrinth

Все поля по порядку, как их спрашивает Modrinth. Копируй значения как есть.

## 1. Создание проекта (Create a project)

| Поле | Значение |
|---|---|
| Name | `Stardust - Better Experience` |
| URL (slug) | `stardust-better-experience` (короткое `stardust`, скорее всего, занято) |
| Visibility | Public (или Unlisted, если сначала хочешь проверить страницу) |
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

Важно: проекты, которые «в основном или целиком» сделаны ИИ, Modrinth не показывает в открытом поиске - их можно
выложить только как Unlisted (по ссылке). Решают модераторы. Если так и решат, проект останется доступным по ссылке.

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

Сейчас готовы три файла под 26.3 (папка `release/26.3`). У всех одинаково:

- **Version name:** `Stardust 1.0.0 (<загрузчик> 26.3)`, например `Stardust 1.0.0 (Fabric 26.3)`.
- **Release channel:** Release.
- **Environment:** Client-side only.
- **Changelog:** `publish/CHANGELOG_1.0.0.md`.

| Файл | Version number | Loaders | Game versions | Dependencies |
|---|---|---|---|---|
| `stardust-fabric-1.0.0+26.3.jar` | `1.0.0+26.3-fabric` | Fabric, Quilt | `26.3` | Fabric API - Required, Mod Menu - Optional |
| `stardust-neoforge-1.0.0+26.3.jar` | `1.0.0+26.3-neoforge` | NeoForge | `26.3` | нет |
| `stardust-forge-1.0.0.jar` | `1.0.0+26.3-forge` | Forge | `26.3` | нет |

- Quilt запускает Fabric-версии как есть, поэтому у Fabric-файла отмечены оба загрузчика.
- У Forge-файла в имени нет `+26.3` - так его называет сборка Forge, на работу это не влияет.
- Остальные версии игры (26.1.2, 1.21.11, 1.21.1, 1.20.1) добавятся позже отдельными версиями. Тогда же надо будет
  поправить строку `Minecraft` в разделе Requirements описания и строку версий в `CHANGELOG_1.0.0.md`.

## 8. Перед отправкой на модерацию

- Собрать свежие jar: `build-26.3.bat` (файлы окажутся в `release/26.3`).
- Проверить хотя бы по одной версии каждого загрузчика по списку из `BUILD.md`.
- Зайти в мир, проверить `/stardust test` и подбор опыта с моба.
- Проверить, что в Mod Menu (Fabric) и в списке модов (NeoForge, Forge) у мода иконка и открываются настройки.
- Заполнить галерею своими скриншотами и гифками из игры.
- Включить раскрытие ИИ (раздел 3a).
- Отправить на модерацию (Submit for review).
