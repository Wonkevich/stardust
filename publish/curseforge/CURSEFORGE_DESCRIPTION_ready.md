# Stardust - Better Experience

[![Twitch](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/page/link_twitch.png)](https://twitch.tv/wonkevich) [![Telegram](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/page/link_telegram.png)](https://t.me/wonkevich) [![GitHub](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/page/link_github.png)](https://github.com/Wonkevich/stardust)

![Glowing comets fly into the experience bar](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/stardust_comets.gif)

## What is Stardust?

**Stardust** makes experience feel alive. Picked up experience does not just vanish: it leaves the world right where you saw it, flies across your screen and lands in your experience bar, exactly where the fill ends.

The bar fills as each orb arrives, every pickup in a row sounds a note higher, and a new level bursts into a ring of sparks. Keep the classic vanilla orbs or switch to glowing comets with trails, and paint it all in any color you like.

**Client-side, works on any server.**

🇷🇺 Описание на русском - ниже.

---

## How it works

![Two looks: comets on the left, classic orbs on the right](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/looks_both.gif)

**1. Two looks**

Classic vanilla orbs, or comets: a bright star with turning rays and a soft tail that swirls around the real orb.

![Experience orbs fly to the player and on into the bar](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/stardust_classic.gif)

**2. They come to you**

Experience curves toward you and lands right on target. Experience picked up by other players flies to them and fades.

![Comets dive into the experience bar where the fill ends](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/into_bar.gif)

**3. Straight into the bar**

What you pick up leaves the world at its spot on your screen, flies along an arc and hits the bar where the fill ends, with a flash.

![A new level: comets on the left, classic orbs on the right](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/level_up_both.gif)

**4. Level up**

The bar and the level number grow as each orb lands, not in one jump. A new level bursts into a ring of sparks.

![Spent levels fly from the bar into the enchanted item: comets on the left, classic orbs on the right](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/enchanting_both.gif)

**5. Experience in menus**

Spent levels fly out of the bar into the item you enchant.

---

## Features

- **Into the experience bar.** Picked up experience flies from its place on your screen into the bar and lands exactly where the fill ends.
- **Two looks.** Classic vanilla orbs (default) or glowing comets with curving tails. Switch any time: `/stardust style comets` or `classic`.
- **Any color.** Vanilla, by value (green to violet), a single color, a gradient of two colors or a rainbow. Full color picker with hex, rgb(), hsv() and color names. The bar and the level number can take the same color.
- **Smooth bar.** The bar and the level number fill as orbs arrive. Experience from furnaces or commands pours in smoothly.
- **Experience in menus.** In the enchanting table and anvil the bar stays visible over the dark background, and spent levels fly into the item.
- **Mending.** Experience is pulled into the item that is being repaired.
- **On death** your experience scatters out of the bar.
- **Melody.** Each pickup in a row sounds a note higher. Stop for a moment and it starts over.
- **Farm friendly.** Far away or with hundreds of orbs around, tails get shorter and no more than 48 orbs fly to the bar at once, so the frame rate stays smooth.
- **Try it anywhere.** `/stardust test` scatters orbs around you that only you can see: no mobs needed.
- **Client-side only.** Works on vanilla, Paper, Folia and modded servers. Nobody else needs the mod.
- **English and Russian** translations.

## Colors

![Pick a color and the comets, the bar and the level number take it](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/colors.gif)

In *By value* mode the color shows how much experience an orb carries: green for the smallest, then lime, gold, orange, pink and violet for the biggest. Other modes: Vanilla, Single color, Gradient and Rainbow.

---

## Settings

Open them with **Mod Menu → Stardust** (Fabric, Quilt), **Mods → Stardust → Config** (NeoForge, Forge) or the `/stardust` command. Changes apply right away. The file is `config/stardust.json`.

| Option | Default | What it does |
|---|---|---|
| Stardust | On | Master switch. Off - everything is vanilla |
| Style | Classic | Classic orbs or comets with trails |
| Fly into the bar | On | Picked up experience flies into the experience bar |
| Experience in menus | On | Bar over the dark background, levels fly into the item, scatter on death |
| Smooth bar | On | The bar fills as each orb lands instead of jumping |
| Color | Vanilla | Vanilla, By value, Single color, Gradient, Rainbow |
| Color 1, Color 2 | pink, violet | Colors for Single color and Gradient, with a color picker |
| Shimmer speed | 100% | How fast the color changes |
| Colored bar, Colored level | On | The bar and the level number take the experience color |
| Trail length, Brightness, Size | 100% | How the comets look |
| Melody | On | Rising notes for pickups in a row. Off - vanilla random pitch |
| Volume | 60% | Pickup sound volume |

## Commands

| Command | What it does |
|---|---|
| `/stardust` | Open the settings |
| `/stardust style comets` / `classic` | Switch the look |
| `/stardust color mode <mode>` | vanilla, value, solid, gradient or rainbow |
| `/stardust color a <color>`, `b <color>` | Set Color 1 or Color 2: `#FF6FB5`, `rgb(255, 111, 181)`, `pink` |
| `/stardust color speed <25-300>` | Shimmer speed |
| `/stardust test [1-64]` | Scatter orbs around you that only you can see |

---

## Requirements

|  |  |
|---|---|
| Minecraft | 26.3, 26.1.2, 1.21.11, 1.21.1, 1.20.1 |
| Loaders | Fabric, Quilt, NeoForge, Forge (on 1.20.1 NeoForge runs the Forge file) |
| Fabric, Quilt | [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) (Quilt: Quilted Fabric API). Optional: [Mod Menu](https://www.curseforge.com/minecraft/mc-mods/modmenu) for the settings button |
| NeoForge, Forge | Nothing else |
| Java | 25 for 26.x, 21 for 1.21.x, 17 for 1.20.1 |
| Side | Client only |

## Compatibility

- Works on any server: the server keeps sending ordinary experience orbs, Stardust only changes how your game shows them.
- Made to live alongside performance mods: Sodium, Embeddium, Iris, Lithium, FerriteCore, ModernFix, ImmediatelyFast, Entity Culling and others change different parts of the game than Stardust does.
- With a shader pack the comet glow may look a little different.
- Mods that draw the experience bar or the level number themselves may not get along with Stardust. Turn off *Colored bar* and *Colored level*, or *Fly into the bar*.

---

# Stardust - Better Experience

![Светящиеся кометы влетают в полоску опыта](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/stardust_comets.gif)

## Что такое Stardust?

**Stardust** оживляет опыт. Подобранный опыт не просто исчезает: он отрывается от мира ровно там, где ты его видел, летит через экран и влетает в полоску опыта точно туда, где кончается заливка.

Полоска заполняется, когда долетает каждый шарик, каждый подбор подряд звучит на ноту выше, а новый уровень взрывается кольцом искр. Оставь классические ванильные шарики или включи светящиеся кометы с хвостами - и раскрась всё в любой цвет.

**Только клиент, работает на любом сервере.**

---

## Как это работает

![Два вида: слева кометы, справа классические шарики](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/looks_both.gif)

**1. Два вида**

Классические ванильные шарики или кометы: яркая звезда с поворачивающимися лучами и мягким хвостом, который кружит вокруг настоящего шарика.

![Шарики опыта летят к игроку и дальше в полоску](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/stardust_classic.gif)

**2. Летят к тебе**

Опыт летит к тебе по дуге и садится точно в цель. Опыт, подобранный другими игроками, долетает до них и гаснет.

![Кометы ныряют в полоску опыта там, где кончается заливка](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/into_bar.gif)

**3. Прямо в полоску**

Подобранное отрывается от мира в своей точке экрана, летит по дуге и бьёт в полоску там, где кончается заливка, со вспышкой.

![Новый уровень: слева кометы, справа классические шарики](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/level_up_both.gif)

**4. Новый уровень**

Полоска и цифра уровня растут, когда долетает каждый шарик, а не одним рывком. Новый уровень взрывается кольцом искр.

![Потраченные уровни летят из полоски в предмет: слева кометы, справа классические шарики](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/enchanting_both.gif)

**5. Опыт в интерфейсах**

Потраченные уровни вылетают из полоски в предмет, который ты зачаровываешь.

---

## Особенности

- **В полоску опыта.** Подобранный опыт летит со своего места на экране в полоску и попадает точно туда, где кончается заливка.
- **Два вида.** Классические ванильные шарики (по умолчанию) или светящиеся кометы с изогнутыми хвостами. Переключить можно в любой момент: `/stardust style comets` или `classic`.
- **Любой цвет.** Как в ванили, по ценности (от зелёного до фиолетового), один цвет, градиент из двух цветов или радуга. Палитра с hex, rgb(), hsv() и названиями цветов. Полоска и цифра уровня могут быть в том же цвете.
- **Плавная полоска.** Полоска и цифра уровня растут, когда долетают шарики. Опыт из печки или от команд плавно доливается.
- **Опыт в интерфейсах.** В столе зачарования и наковальне полоска видна поверх затемнения, а потраченные уровни улетают в предмет.
- **Починка.** Опыт затягивается в предмет, который чинится.
- **При смерти** опыт разлетается из полоски.
- **Мелодия.** Каждый подбор подряд звучит на ноту выше. Остановишься на секунду - мелодия начинается сначала.
- **Не тормозит на фермах.** Вдали и при сотнях шариков хвосты короче, а в полоску одновременно летит не больше 48 шариков - FPS не проседает.
- **Проверить где угодно.** `/stardust test` насыпает вокруг шарики, которые видишь только ты: мобы не нужны.
- **Только клиент.** Работает на ванильных, Paper, Folia и модовых серверах. Другим игрокам мод не нужен.
- **Английский и русский** языки.

## Цвета

![Выбираешь цвет - его берут кометы, полоска и цифра уровня](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/gifs/colors.gif)

В режиме *По ценности* цвет показывает, сколько опыта в шарике: зелёный у самых мелких, дальше салатовый, золотой, оранжевый, розовый и фиолетовый у самых крупных. Другие режимы: Как в ванили, Один цвет, Градиент и Радуга.

---

## Настройки

Открываются через **Mod Menu → Stardust** (Fabric, Quilt), **Моды → Stardust → Настроить** (NeoForge, Forge) или командой `/stardust`. Изменения применяются сразу. Файл - `config/stardust.json`.

| Опция | По умолчанию | Что делает |
|---|---|---|
| Stardust | Вкл | Главный выключатель. Выкл - всё как в ванили |
| Вид | Классика | Классические шарики или кометы с хвостами |
| Полёт в полоску | Вкл | Подобранный опыт летит в полоску опыта |
| Опыт в интерфейсах | Вкл | Полоска поверх затемнения, уровни улетают в предмет, разлёт при смерти |
| Плавная полоска | Вкл | Полоска заполняется, когда влетает шарик, а не рывком |
| Цвет | Как в ванили | Как в ванили, По ценности, Один цвет, Градиент, Радуга |
| Цвет 1, Цвет 2 | розовый, фиолетовый | Цвета для режимов Один цвет и Градиент, с палитрой |
| Скорость переливания | 100% | Как быстро меняется цвет |
| Цветная полоска, Цветной уровень | Вкл | Полоска и цифра уровня в цвет опыта |
| Длина хвоста, Яркость, Размер | 100% | Как выглядят кометы |
| Мелодия | Вкл | Подбор подряд звучит всё выше. Выкл - как в ванили |
| Громкость | 60% | Громкость звука подбора |

## Команды

| Команда | Что делает |
|---|---|
| `/stardust` | Открыть настройки |
| `/stardust style comets` / `classic` | Переключить вид |
| `/stardust color mode <режим>` | vanilla, value, solid, gradient или rainbow |
| `/stardust color a <цвет>`, `b <цвет>` | Цвет 1 или Цвет 2: `#FF6FB5`, `rgb(255, 111, 181)`, `pink` |
| `/stardust color speed <25-300>` | Скорость переливания |
| `/stardust test [1-64]` | Насыпать вокруг шарики, которые видишь только ты |

---

## Требования

|  |  |
|---|---|
| Minecraft | 26.3, 26.1.2, 1.21.11, 1.21.1, 1.20.1 |
| Загрузчики | Fabric, Quilt, NeoForge, Forge (на 1.20.1 NeoForge запускает файл Forge) |
| Fabric, Quilt | [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) (для Quilt - Quilted Fabric API). По желанию: [Mod Menu](https://www.curseforge.com/minecraft/mc-mods/modmenu) - кнопка настроек |
| NeoForge, Forge | Больше ничего не нужно |
| Java | 25 для 26.x, 21 для 1.21.x, 17 для 1.20.1 |
| Сторона | Только клиент |

## Совместимость

- Работает на любом сервере: сервер по-прежнему присылает обычные шарики опыта, Stardust меняет только то, как их показывает твоя игра.
- Сделан так, чтобы уживаться с модами на оптимизацию: Sodium, Embeddium, Iris, Lithium, FerriteCore, ModernFix, ImmediatelyFast, Entity Culling и другие меняют не те части игры, что Stardust.
- С шейдерпаком свечение комет может выглядеть чуть иначе.
- Моды, которые сами рисуют полоску опыта или цифру уровня, могут не ужиться со Stardust. Выключи *Цветная полоска* и *Цветной уровень* или *Полёт в полоску*.

---

## Author

Made by **Wonkevich**. Streams, devlogs and new mods - come say hi!

Сделал **Wonkevich**. Стримы, девлоги и новые моды - заглядывай!

[![Twitch](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/page/btn_twitch.png)](https://twitch.tv/wonkevich) [![Telegram](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/page/btn_telegram.png)](https://t.me/wonkevich) [![Patreon](https://raw.githubusercontent.com/Wonkevich/stardust/main/publish/page/btn_patreon.png)](https://www.patreon.com/cw/Wonkevich)
