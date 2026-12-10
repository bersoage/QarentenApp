<p align="center"><img src="docs/marca.png" height="90" alt="QuarentenApp"></p>

# QarentenApp (Q'App)

**English** · [Español](README.es.md)

**Freeze the apps you don't use and wake them up when you need them: by groups, with widgets, shortcuts, a notification and fingerprint protection.**

Inspired by the old, discontinued App Quarantine Pro. Works with **root** or with **[Shizuku](https://shizuku.rikka.app/)** (no root).

> Made by **@Sr.BernS - Bernardo Soage - Corrientes, Argentina**

## ⬇️ Download

Latest APK, always up to date:

**[QarentenApp.apk](https://github.com/bersoage/QarentenApp/releases/latest/download/QarentenApp.apk)**

Every version is also kept with its number in [Releases](https://github.com/bersoage/QarentenApp/releases) (`QarentenApp-beta-N.apk`).

## 🌍 In 13 languages
English, Español, Português (Brasil), 简体中文, 日本語, 한국어, Deutsch, Français, Italiano, Русский, Türkçe, Bahasa Indonesia and हिन्दी. It follows your phone's language, or pick one in **Settings › Language** — look for the translate icon (two speech bubbles, 文 and A), so you can find it even if the menus are in a language you can't read. Spotted a bad translation? Tap **Translation mistake?** in Settings, or [open an issue](https://github.com/bersoage/QarentenApp/issues).

## 🆕 What's new

### 🧊 Pastel groups, with a snowflake
Everything at a glance: **Groups**, **All apps** and **Auto group** in a row at the top, and the engine status (root or Shizuku) next to the name. Lavender pastel theme, **light or dark**. Each group has a name, an icon (over 100 to choose from) and a color, with depth; when it's frozen it gets a **snowflake** ❄️. Show or hide a whole group with a single switch, or app by app. You can also **auto-group** your apps, offline, with confirmation.

![Groups, light and dark theme](docs/grupos.png)

![Group icons: active and frozen, with a snowflake](docs/iconos.png)

### 🪟 Floating group window
Tap a group's shortcut or widget and a window opens with **❄️ Freeze all** and **🔥 Unfreeze all**, and each app with its state. Without opening the app.

![Floating group window](docs/ventana-grupo.png)

### 🧩 Three widgets, easy to tell apart
They fit any launcher, including 6-column ones.
- **Q'App · App:** freezes or unfreezes one app. Active shows an **open padlock**; frozen, grey with **frost** and a snowflake ❄️. So it's never confused with the app's own launcher icon.
- **Q'App · Group:** freezes or unfreezes the whole group with one tap.
- **Q'App · Group window:** opens the floating window.

### 🔒 Per-group protection, with fingerprint or screen lock
You choose which groups are protected and how they unlock:
- **Whole group:** fingerprint or screen lock (pattern, PIN) **once when you enter**. It isn't asked again inside.
- **Only «all»:** you enter freely, and authentication is required for Freeze/Unfreeze all and one-tap actions.
- Methods: fingerprint or screen lock, fingerprint only, or Q'App's own password. Each group can use its own.
- It also applies to widgets, shortcuts, the floating window and the notification. Unprotected groups stay free.
- Optional: lock Q'App itself.

![Per-group protection](docs/proteccion.png)

### 🔎 Combinable filters and search by group
User, Ungrouped, Frozen, Active and System (in red, with a warning). They toggle on and off and combine. Each app shows its groups (`Frozen · Groups: Shopping, Social`) and search finds apps by name **and by group name**.

![Filters and search](docs/filtros-busqueda.png)

### 🎨 And also
- Pastel theme, light or dark, or follow system.
- **Updates from inside the app:** tells you when there's a new beta, downloads it and installs it without going through the browser.
- Active-apps notification with **❄️ Freeze** and **🔥 Unfreeze**, as a grid or a list.
- Re-freeze on restart the apps you unfroze during the session.
- Backup and restore of your setup, for after a factory reset.

## 🖐️ Better with GestuBernS

**Q'App freezes** the apps you barely use: they don't drain battery or memory, don't listen to the microphone, don't read the screen. No ads, offers or pings.
**[GestuBernS](https://github.com/bersoage/GestuBernS) opens them** right when you need them: with a gesture, or from its floating launchpad, which works like a launcher at hand on any screen.

- 3 fingers ↑ → **Banking** group
- 3 fingers ← → **Social** group
- 2 fingers ↘ → launchpad with everything, including your Q'App groups

**Have 100 apps installed, with none of them bothering you in the background.** Everything clean, smooth and fast until you need it.

⬇️ **[Download GestuBernS](https://github.com/bersoage/GestuBernS/releases/latest)**

## What it keeps from App Quarantine Pro

**Freezing**
- With root or Shizuku (detected automatically, or chosen by hand).
- User apps, system apps and system services (with warnings). Essential ones are protected.
- Restart the launcher after freezing (optional).

**Apps**
- List with search and state filters.
- Filter by permissions: internet, location, messages, calls, paid services, accounts, etc.
- Details for each app: version, install date, last update, partition, groups and permissions.
- Favorites.

**Quick access**
- Group or app widgets, with direct launch, black background, hide name and hide state.
- Shortcuts to open a frozen app (it unfreezes on its own).
- Quarantine drawer (window or full screen) and quick menu.
- Quick Settings tiles and shortcuts when you long-press the icon.

**Notification and maintenance**
- Active-apps notification: automatic style, grid (12) or list (3). Persistent, one tap, active only.
- Watch for updates: alerts you (or re-freezes on its own) if a quarantined app was re-enabled.
- Restore quarantine after a reset.
- Backup: export / import, automatic folder and Android backup. Pending apps, with the option to remove them.
- Icon themes and bug reports.

*The images are design illustrations.*

## Installation

1. Download the APK with the link above, **from Chrome** (the built-in browser of some apps can't install APKs).
2. Install and open it. Choose **root** or **Shizuku**; with Shizuku, first enable Developer options and the service.
3. On first launch, Q'App offers to set up your groups automatically (optional).

> Note: Shizuku mode needs Developer options turned on. Some banking apps refuse to open while that's on.

## Status

Beta, under development. If something doesn't work, open an *issue* with your device model and Android version.

## 💜 Help Q'app keep growing

Q'app is free and ad-free. Your support helps us maintain the project, make improvements and build new features.

<p>
  <a href="https://paypal.me/bersoage"><img src="docs/apoyo/paypal.svg" height="44" alt="PayPal"></a>&nbsp;
  <a href="https://cafecito.app/bersoage"><img src="docs/apoyo/cafecito.svg" height="44" alt="Cafecito"></a>
</p>

**PayPal:** from any country, with a card or PayPal account · **Cafecito:** from Argentina, with Mercado Pago

## Credits

- Development and design: **@Sr.BernS - Bernardo Soage - Corrientes, Argentina**
- Inspired by the old, discontinued App Quarantine Pro.
- [Shizuku](https://shizuku.rikka.app/) for no-root mode.
