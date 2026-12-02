<div align="center">

<img src="src/main/resources/icon/icon.png" width="130px" alt="mod logo"/>

# SkinTotem

Replaces the Totem of Undying with a 3D doll using your Minecraft skin

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1--26.2-green?style=for-the-badge)
[![Fabric](https://img.shields.io/badge/Loader-Fabric-blue?style=for-the-badge)](https://fabricmc.net)
![Version](https://img.shields.io/badge/Version-1.0.0-orange?style=for-the-badge)

</div>

---

## 📥 Download

<div align="center">

![](https://cdn.modrinth.com/data/cached_images/e867d37a2f6ad224258b75aacf6477e777427717.png)
![](https://cdn.modrinth.com/data/cached_images/ae65154a7b076cd508f14975a27d1e75e3449a1d.png)
![](https://cdn.modrinth.com/data/cached_images/b9c43eaea7fc523285ae0981829b84e206672b48.png)

</div>

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| 🎭 Automatic Skin Loading | Fetches player skins directly from the official Mojang API |
| 💾 Caching | Skins are cached for 10 minutes to reduce API requests |
| 🎨 Slim / Classic Support | Supports both Alex and Steve player models |
| 🌐 Multiplayer Compatible | Works on any server without requiring a server-side mod |
| ⚙️ Configurable | Fully configurable through ModMenu + YACL |
| 🔧 NBT Customization | Customize individual totems via an anvil |
| 🎬 Activation Animation | Smooth and immersive totem activation animation |
| 🔊 Custom Sounds | Own sounds for totem activation, summoning the doll, and skin loading |
| 📂 Sound Pack Folder | Drop `.ogg`, `.mp3` or `.wav` files into `config/skintotem/sounds` — no extra software needed |
| 🌍 65 Languages | English (US/GB), Русский, Українська, Беларуская, Deutsch, Polski, Čeština, Slovenčina, Magyar, Română, Български, Македонски, Српски (ћир./lat.), Hrvatski, Bosanski, Slovenščina, Shqip, Lietuvių, Latviešu, Eesti, Suomi, Svenska, Dansk, Norsk (bokmål/nynorsk), Íslenska, Ελληνικά, Español (ES/MX), Català, Galego, Euskara, Português (BR/PT), Français, Italiano, Nederlands, Afrikaans, Gaeilge, Cymraeg, Türkçe, Azərbaycan, Қазақша, Татарча, Монгол, Հայերեն, ქართული, Bahasa Indonesia, Bahasa Melayu, Filipino, Tiếng Việt, ไทย, हिन्दी, தமிழ், ಕನ್ನಡ, العربية, עברית, فارسی, 日本語, 한국어, 简体中文, 繁體中文, Esperanto |

---

## 📦 Installation

1. Install [Fabric Loader](https://fabricmc.net) for Minecraft 1.20.1 — 1.21.11
2. Install [Fabric API](https://modrinth.com/mod/fabric-api)
3. Download `skintotem-1.0.0.jar` and place it in your `mods/` folder
4. **Optional:** Install [ModMenu](https://modrinth.com/mod/modmenu) and [Cloth Config](https://modrinth.com/mod/cloth-config) for an in-game configuration GUI

---

## 🎮 Usage

### Automatic Mode

Simply hold a Totem of Undying in your hand — it will automatically display your skin.

### Custom Skin (via Anvil)

Place a Totem of Undying into an anvil and rename it using one of the formats below:

| Format | Provider | Example |
|--------|----------|---------|
| `Notch` | Mojang | `Notch` |
| `#Notch` | TLauncher | `#Notch` |
| `@Notch` | Ely.by | `@Notch` |
| `NameMC\|Notch` | NameMC | `NameMC\|Notch` |

### Commands

```
/skintotem                     — Show help
/skintotem refresh all         — Refresh all cached skins
/skintotem refresh player <p>  — Refresh a specific player's skin
/skintotem sounds              — Show the custom sound folder and loaded files
/skintotem sounds list         — List loaded custom sound files
/skintotem sounds reload       — Reload sound files from the folder
/skintotem tl                  — Show TLauncher source info
/skintotem ely                 — Show Ely.by source info
/skintotem url <link>          — Show custom skin URL info
/skintotem info                — Show mod info
/skintotem credits             — Show mod credits
```

---

## 🔊 Custom Sounds

Put your own audio files into `config/skintotem/sounds` (the folder and a `README.txt` are created
on first launch). Name the file after the sound you want to replace:

| File name | Plays when |
|-----------|------------|
| `totem_activate` | the totem saves you |
| `doll_summon` | a doll appears in your hand |
| `skin_change` | a skin was loaded successfully |
| `skin_error` | a skin could not be loaded |

* `.ogg`, `.mp3`, `.wav`, `.aiff` and `.au` work out of the box — nothing to install. The audio is
  used as it is: no resampling, no volume changes, no quality loss.
* Rare formats (`.m4a`, `.flac`, `.opus`, ...) are converted automatically if **ffmpeg** is installed;
  the result is cached, so conversion happens only once per file.
* Several files for one sound (`skin_change_1.ogg`, `skin_change_2.ogg` or a `skin_change/` folder)
  become random variants.
* Changes are applied on resource reload (F3+T) or with `/skintotem sounds reload`.

---

## ⚙️ Configuration (ModMenu)

| Setting | Default | Description |
|---------|---------|-------------|
| Use Current Player Skin | ✅ | Automatically use your own skin |
| Default Username | — | Used when automatic skin loading is disabled |
| Render in First Person | ✅ | Display the totem in first-person view |
| Show Cape | ✅ | Render the player's cape |
| Scale | 1.0 | Doll size (0.5–2.0) |
| Y Rotation | 0° | Rotation angle of the doll |
| Activation Animation | ✅ | Play animation when the totem is activated |
| Custom Sounds | ✅ | Play SkinTotem's own sound effects |
| Volume | 1.0 | Volume multiplier for SkinTotem sounds (0.0–2.0) |
| Replace Vanilla Totem Sound | ❌ | Mute the vanilla totem sound and play only SkinTotem's one |
| Sounds From Folder | ✅ | Use your own files from `config/skintotem/sounds` |
| Convert Any Format | ✅ | Convert rare formats (m4a, flac, opus, ...) with ffmpeg when it is installed |

---

## 📋 Dependencies

| Mod | Required | Description |
|-----|----------|-------------|
| Fabric API | ✅ | Core Fabric API dependency |
| ModMenu | ❌ | Adds a settings button to the mod list |
| Cloth Config | ❌ | Configuration GUI library |
| YetAnotherConfigLib (YACL) | ❌ | Alternative configuration GUI library |

---

## 🌍 Languages

| Language | Status |
|----------|--------|
| English (`en_us`) | ✅ complete |
| Русский (`ru_ru`) | ✅ complete |
| Українська (`uk_ua`) | ✅ complete |
| 日本語 (`ja_jp`) | ✅ complete |
| Polski (`pl_pl`) | ✅ complete |
| Deutsch (`de_de`) | ✅ complete |
| Татарча (`tt_ru`) | ✅ complete |
| 简体中文 (`zh_cn`) | ✅ complete |
| 繁體中文 (`zh_tw`) | ✅ complete |
| Español (`es_es`) | ✅ complete |
| Français (`fr_fr`) | ✅ complete |
| Português — Brasil (`pt_br`) | ✅ complete |
| Italiano (`it_it`) | ✅ complete |
| 한국어 (`ko_kr`) | ✅ complete |
| Nederlands (`nl_nl`) | ✅ complete |
| Čeština (`cs_cz`) | ✅ complete |
| Türkçe (`tr_tr`) | ✅ complete |
| Tiếng Việt (`vi_vn`) | ✅ complete |
| Bahasa Indonesia (`id_id`) | ✅ complete |
| Português — Portugal (`pt_pt`) | ✅ complete |
| Magyar (`hu_hu`) | ✅ complete |
| Română (`ro_ro`) | ✅ complete |
| Svenska (`sv_se`) | ✅ complete |
| ไทย (`th_th`) | ✅ complete |
| Ελληνικά (`el_gr`) | ✅ complete |
| Suomi (`fi_fi`) | ✅ complete |
| Dansk (`da_dk`) | ✅ complete |
| Norsk bokmål (`nb_no`) | ✅ complete |
| Беларуская (`be_by`) | ✅ complete |
| Slovenčina (`sk_sk`) | ✅ complete |
| Български (`bg_bg`) | ✅ complete |
| Hrvatski (`hr_hr`) | ✅ complete |
| Slovenščina (`sl_si`) | ✅ complete |
| Lietuvių (`lt_lt`) | ✅ complete |
| Latviešu (`lv_lv`) | ✅ complete |
| Српски (`sr_sp`) | ✅ complete |
| Eesti (`et_ee`) | ✅ complete |
| Қазақша (`kk_kz`) | ✅ complete |
| Català (`ca_es`) | ✅ complete |
| العربية (`ar_sa`) | ✅ complete |
| עברית (`he_il`) | ✅ complete |
| فارسی (`fa_ir`) | ✅ complete |
| हिन्दी (`hi_in`) | ✅ complete |
| English — United Kingdom (`en_gb`) | ✅ complete |
| Español — México (`es_mx`) | ✅ complete |
| Shqip (`sq_al`) | ✅ complete |
| Македонски (`mk_mk`) | ✅ complete |
| Azərbaycan (`az_az`) | ✅ complete |
| Հայերեն (`hy_am`) | ✅ complete |
| ქართული (`ka_ge`) | ✅ complete |
| Íslenska (`is_is`) | ✅ complete |
| Gaeilge (`ga_ie`) | ✅ complete |
| Galego (`gl_es`) | ✅ complete |
| Euskara (`eu_es`) | ✅ complete |
| Bahasa Melayu (`ms_my`) | ✅ complete |
| Filipino (`fil_ph`) | ✅ complete |
| தமிழ் (`ta_in`) | ✅ complete |
| ಕನ್ನಡ (`kn_in`) | ✅ complete |
| Монгол (`mn_mn`) | ✅ complete |
| Afrikaans (`af_za`) | ✅ complete |
| Cymraeg (`cy_gb`) | ✅ complete |
| Norsk nynorsk (`nn_no`) | ✅ complete |
| Srpski — latinica (`sr_cs`) | ✅ complete |
| Bosanski (`bs_ba`) | ✅ complete |
| Esperanto (`eo_uy`) | ✅ complete |

All 65 languages contain every one of the 157 strings — no fallbacks to English anywhere.

New languages are added release by release. Pull requests with translations are welcome — copy
`src/main/resources/assets/skintotem/lang/en_us.json`, translate the values and run the checker:

```bash
python3 tools/check_lang.py
```

It compares every locale with `en_us` and reports missing or extra keys, broken `&` colour codes,
lost `%s` placeholders and lost line breaks. Colours are written as `&a`, `&l`, ... — a lone `&`
is kept as plain text.

---

## 🛠️ Building

The build does not need the `maven.lopymine.net` server: CI checks out the
[MossyPlugin](https://github.com/LopyMine/MossyPlugin) sources (LGPL-3.0) next to
this repository, patches its Loom 1.17 run-config call, and wires it in as a
composite build from `settings.gradle`.

Two ways to get a jar without a local toolchain:

1. **GitHub Actions (recommended)** — push a commit or run the `Build Fabric`
   workflow manually, then download the `SkinTotem-fabric-26.2` artifact.
2. **Locally** — clone MossyPlugin into `.mossy-plugin` first:

```bash
git clone --depth 1 https://github.com/LopyMine/MossyPlugin .mossy-plugin
./gradlew buildAndCollect+All
```

The jar ends up in `libs/SkinTotem-<version>+<mc>+fabric.jar`.

---

## 🧩 Paper 26.2 plugin

The client mod is mirrored as a **server-side Paper 26.2 plugin** — no client mods
required, every vanilla player sees the doll:

* `/skintotem` — help, pack resend, skins, reload
* totems get a `minecraft:profile` component (holder's skin or a nickname from an anvil)
* the model is replaced through a tiny resource pack the plugin builds and serves itself

A Paper plugin cannot re-render the client, so the doll is a 3D player head (bust)
instead of the full body the Fabric mod draws. Details, commands and config:
 [`paper/README.md`](paper/README.md) · build: `cd paper && ./gradlew build`.

---

## 👥 Credits

| Role | Contributor |
|------|-------------|
| 👨‍💻 Mod Author | Darkz, KlashRaick, LopyMine |
| 🏆 Team | K-TEAM |
| 💛 Special Thanks | KlashRaick |

Inspired by the [SkinTotem](https://github.com/darkz70/SkinTotem) and [My-Totem-Doll](https://github.com/LopyMine/my-totem-doll) projects.

MP3 playback uses [JLayer](http://www.javazoom.net/javalayer/javalayer.html) by JavaZOOM, bundled
inside the mod jar under the LGPL 2.1 license.

---

<div align="center">

Made with ❤️ by Darkz | K-TEAM | KlashRaick | LopyMine

</div>
