# Changelog

## Minecraft 26.4 compatibility

### English

- Added Fabric and NeoForge build targets for Minecraft **26.4** while retaining 26.3.
- Ported the client command arguments to Minecraft's serializable 26.4 string argument types, and updated GUI extraction callbacks and GUI pipeline names for 26.4 while preserving the 26.3 code path.
- Adapted Blockbench model loading for 26.4: embedded PNG textures that are not resources are decoded from retained CPU data through reload-safe image suppliers, avoiding removed texture-manager pixel access. Updated 26.4 atlas construction/registration to match the new `TextureAtlas` and `TextureManager` ownership APIs while retaining the 26.3 path.
- Updated the 26.4 build toolchain and libraries: Fabric Loader 0.20.1, Fabric API 0.169.4, NeoForge 26.4.0.16-beta, YACL 3.9.12, Mod Menu 22.0.0-rc.1, Sodium 0.9.4, and the 26.4-compatible Emotecraft/Player Animation Library APIs.
- Updated the active development target and documentation for Java 25 / Minecraft 26.4.

### Русский

- Добавлены сборки Fabric и NeoForge для Minecraft **26.4**; поддержка 26.3 сохранена.
- Клиентские аргументы команд переведены на сериализуемые строковые типы 26.4; обновлены GUI callbacks и pipeline для новой версии, путь для 26.3 сохранён.
- Загрузка моделей Blockbench адаптирована для 26.4: встроенные PNG-текстуры, отсутствующие среди ресурсов, декодируются из сохранённых CPU-данных через повторно используемые при перезагрузке поставщики изображений; удалённый доступ к пикселям через менеджер текстур не используется. Создание и регистрация атласа 26.4 приведены к новым API `TextureAtlas` и `TextureManager`, путь 26.3 сохранён.
- Обновлены инструменты и библиотеки для 26.4: Fabric Loader 0.20.1, Fabric API 0.169.4, NeoForge 26.4.0.16-beta, YACL 3.9.12, Mod Menu 22.0.0-rc.1, Sodium 0.9.4 и совместимые с 26.4 API Emotecraft/Player Animation Library.
- Обновлены активная версия для разработки и документация для Java 25 / Minecraft 26.4.

> Compile and in-game verification are still required. NeoForge 26.4 remains a beta.

## 2.2.1 — NeoForge port

### English

**SkinTotem now runs on NeoForge**

- One source tree, two loaders: the mod is built for **Fabric** and **NeoForge** from the same code
  (Stonecutter multi-loader setup, `mod_loaders = fabric neoforge`), and CI builds both in parallel.
- NeoForge entry point `SkinTotemNeoForgeClient` (`@Mod(dist = CLIENT)`): picture-in-picture renderers,
  tooltip components, the resource reload listener, client commands and the client-stopping hook are all
  registered through the matching NeoForge events.
- The settings screen opens **straight from the NeoForge mod list** (`Mods → SkinTotem → Config`) — ModMenu
  is not needed there. The "YACL is missing / YACL is outdated" screens work on NeoForge too.
- Fabric API is no longer referenced by shared code. Version comparison, "is mod X loaded", the config
  directory and dev-environment detection now go through a thin loader facade (`SkinTotemLoader`) and a new
  `VersionUtils` helper, so the same classes compile for both loaders.
- Commands were rewritten on plain Brigadier with a generic command source: the identical command tree is
  registered by `ClientCommandRegistrationCallback` on Fabric and by `RegisterClientCommandsEvent` on
  NeoForge; chat replies go through one shared `CommandFeedback`.
- **MP3 still needs no ffmpeg on either loader** — the JLayer decoder is bundled with `jarJar` on NeoForge
  and with Fabric's `include` on Fabric.
- Loader metadata and transformers: `neoforge.mods.toml`, the access widener translated into an access
  transformer (`aws/neoforge-26.3.cfg`), and a NeoForge-specific mixin set.

**Known limits of the NeoForge build**

- The ModMenu integration and the Sodium-specific rendering patches stay **Fabric-only**; everything else
  (dolls, skins, tags, sounds, Emotecraft, YACL config) is identical on both loaders.

**2 new languages (63 → 65)**

- Bosanski (`bs_ba`) and Esperanto (`eo_uy`) — both complete: all 163 strings in the canonical `en_us`
  order, verified by `tools/check_lang.py` (keys, `%s` placeholders, `&`-colour codes, line breaks).

### Русский

**SkinTotem теперь работает на NeoForge**

- Один исходник, два загрузчика: мод собирается под **Fabric** и **NeoForge** из одного и того же кода
  (мультилоадерная схема Stonecutter, `mod_loaders = fabric neoforge`), CI собирает обе сборки параллельно.
- Точка входа NeoForge `SkinTotemNeoForgeClient` (`@Mod(dist = CLIENT)`): рендереры «картинка в картинке»,
  компоненты подсказок, слушатель перезагрузки ресурсов, клиентские команды и хук остановки клиента
  регистрируются через соответствующие события NeoForge.
- Экран настроек открывается **прямо из списка модов NeoForge** (`Моды → SkinTotem → Config`) — ModMenu там
  не нужен. Экраны «YACL не установлен» и «YACL устарел» на NeoForge тоже работают.
- Общий код больше не обращается к Fabric API. Сравнение версий, проверка «загружен ли мод X», папка
  конфигов и определение среды разработки идут через тонкий фасад загрузчика (`SkinTotemLoader`) и новый
  помощник `VersionUtils`, поэтому одни и те же классы компилируются под оба загрузчика.
- Команды переписаны на чистом Brigadier с обобщённым источником команды: одно и то же дерево команд
  регистрируется через `ClientCommandRegistrationCallback` на Fabric и через `RegisterClientCommandsEvent`
  на NeoForge; ответы в чат идут через общий `CommandFeedback`.
- **MP3 по-прежнему не требует ffmpeg ни на одном загрузчике** — декодер JLayer вшивается через `jarJar`
  на NeoForge и через `include` на Fabric.
- Метаданные и трансформеры загрузчика: `neoforge.mods.toml`, access widener переведён в access transformer
  (`aws/neoforge-26.3.cfg`), отдельный набор миксинов для NeoForge.

**Ограничения сборки под NeoForge**

- Интеграция с ModMenu и патчи совместимости с Sodium остаются **только на Fabric**; всё остальное (куклы,
  скины, теги, звуки, Emotecraft, настройки YACL) одинаково работает на обоих загрузчиках.

**2 новых языка (63 → 65)**

- Bosanski (`bs_ba`) и Esperanto (`eo_uy`) — оба полные: все 163 строки в каноническом порядке `en_us`,
  проверено скриптом `tools/check_lang.py` (ключи, подстановки `%s`, цветовые коды `&`, переносы строк).
