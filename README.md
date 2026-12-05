# BoongleScoreboard

[![Java](https://img.shields.io/badge/Java-17%2B-F97316.svg)](https://adoptium.net/)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.18%20--%201.21.x%2B-F97316.svg)](https://papermc.io/)
[![License](https://img.shields.io/badge/License-MIT-F97316.svg)](LICENSE)

**BoongleScoreboard** is a flicker-free, 100% configurable sidebar scoreboard plugin for **Minecraft 1.18 – 1.21.x+** (Spigot, Paper, Purpur). It features an orange-accented default layout with zero default placeholders, full **PlaceholderAPI** support when needed, **custom resource-pack Unicode title rendering**, **toggleable sidebar numbers (`1, 2, 3, ...`)**, and a comment-preserving config auto-updater.

---

## Features

- **Flicker-Free Sidebar Scoreboard**: Uses per-player scoreboards and teams so lines update smoothly without blinking.
- **Custom Texture Pack & Animated Title Support**:
  - Supports raw UTF-8 Unicode glyphs and `\uXXXX` escapes (e.g. `\uE001`) in `title-frames` and lines for custom resource-pack fonts, logos, and icons.
  - Supports animated title frames (`title-animation-ticks`) and 24-bit hex colors (`&#RRGGBB` / `<#RRGGBB>`).
- **Toggleable Sidebar Numbers (`1, 2, 3, 4, 5...`)**:
  - Toggle `scoreboard.hide-numbers` in `config.yml` or live in-game with `/sb togglenumbers` (uses Paper 1.20.3+ `NumberFormat.blank()` via reflection while remaining 1.18+ compatible).
- **PlaceholderAPI & Built-in Placeholders**:
  - Default `config.yml` ships clean with **no placeholders**.
  - Automatically hooks **PlaceholderAPI** (`%...%`) if installed, plus supports `{player}`, `{online}`, `{max_online}`, and `{world}`.
- **Smart Comment-Preserving Config Auto-Updater**:
  - Automatically inserts new keys from updates into their exact hierarchical position without losing your configured values or comments.

---

## Commands & Permissions

| Command | Aliases | Description | Permission |
| --- | --- | --- | --- |
| `/boonglescoreboard toggle` | `/sb toggle`, `/bsb toggle` | Toggle your own scoreboard visibility. | `boonglescoreboard.use` |
| `/boonglescoreboard togglenumbers` | `/sb togglenumbers` | Toggle sidebar numbers (`1, 2, 3...`) live. | `boonglescoreboard.admin` |
| `/boonglescoreboard reload` | `/sb reload` | Reload `config.yml` and `messages.yml` live. | `boonglescoreboard.admin` |
| `/boonglescoreboard help` | `/sb help` | Show command help. | — |

---

## Building from Source

```bash
git clone https://github.com/boongledevelopment/BoongleScoreboard.git
cd BoongleScoreboard
mvn clean test package
```

Output JAR: `target/BoongleScoreboard-1.0.0.jar`.

---

## License

This project is licensed under the [MIT License](LICENSE).
