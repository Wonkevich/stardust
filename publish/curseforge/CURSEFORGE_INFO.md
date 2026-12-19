# Stardust - данные для CurseForge

Все поля по порядку, как их спрашивает CurseForge. Копируй значения как есть.
Кабинет автора: https://authors.curseforge.com

## 0. Перед началом

1. Собери моды: `build-26.3.bat` (файлы окажутся в `release\26.3`).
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
- Если картинки в предпросмотре не показываются, загрузи их кнопкой картинки в самом редакторе из папки `publish\page`
  и замени ссылки. Сами картинки лежат там же, имена совпадают.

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
| `publish/gifs/stardust_comets.gif` | `Comets in game` | `Glowing comets fly into the experience bar` |
| `publish/gifs/stardust_classic.gif` | `Classic orbs in game` | `Vanilla-style orbs fly into the experience bar` |
| `publish/gallery_banner.png` | `Stardust (illustration)` | `Illustration, not a game screenshot` |
| `publish/page/step_comets.png` | `Comets (illustration)` | `Comets circling above the grass` |
| `publish/page/step_bar.png` | `Into the bar (illustration)` | `A comet diving into the experience bar` |
| `publish/page/step_level.png` | `Level up (illustration)` | `A ring of sparks around the level number` |
| `publish/page/colors.png` | `Colors (illustration)` | `Orb colors from green to violet by value` |

- Первыми ставь гифки из игры: они показывают мод как есть.
- Рисунки подписаны как illustration: у CurseForge есть правило, что картинка не должна обманывать насчёт того,
  как мод выглядит в игре. Подпись снимает вопрос.
- Если CurseForge не примет гифку по размеру (comets - 8 МБ), запиши покороче или загрузи как видео на YouTube
  и вставь ссылкой.
- Хорошо бы добавить 2-3 своих скриншота: кометы ночью над травой, кольцо нового уровня, стол зачарования.
  Быстро без мобов - `/stardust test 30`.

## 5. Файлы (Upload File)

Один файл - одна загрузка, всего 3. У всех одинаково:

- **Release type:** Release (CurseForge требует хотя бы один Release, иначе мод не попадёт в приложение).
- **Changelog:** `publish/CHANGELOG_1.0.0.md`, формат Markdown. Без списка изменений файл не примут.
- **Environment:** Client (если есть такое поле).
- **Java:** 25 (если есть такое поле).

| Файл из `release\26.3` | Display name | Game versions и загрузчики | Related projects |
|---|---|---|---|
| `stardust-fabric-1.0.0+26.3.jar` | `Stardust 1.0.0 (Fabric 26.3)` | `26.3`, Fabric, Quilt | Fabric API - Required Dependency, Mod Menu - Optional Dependency |
| `stardust-neoforge-1.0.0+26.3.jar` | `Stardust 1.0.0 (NeoForge 26.3)` | `26.3`, NeoForge | нет |
| `stardust-forge-1.0.0.jar` | `Stardust 1.0.0 (Forge 26.3)` | `26.3`, Forge | нет |

- У Forge-файла в имени нет `+26.3` - так его называет сборка Forge. На сайте видно Display name, так что это не мешает.
- Quilt запускает Fabric-моды как есть, поэтому у Fabric-файла отмечены оба загрузчика: CurseForge просит отмечать
  все загрузчики, на которых мод работает.
- Если 26.3 ещё нет в списке версий игры - значит, CurseForge её пока не добавил. Тогда подожди или выложи позже.

## 6. Отправка

- Проверь предпросмотр страницы: английский сверху, картинки открываются, кнопки внизу.
- Submit for review. Обычно проверяют от нескольких часов до пары дней.
- Если вернут на доработку - исправь то, что написано в письме, и отправь снова. Проект не удаляй и не создавай
  заново: CurseForge прямо просит так не делать.
