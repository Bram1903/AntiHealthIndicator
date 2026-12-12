<div align="center">
  <h1>AntiHealthIndicator</h1>
  <img alt="Build" src="https://github.com/Bram1903/AntiHealthIndicator/actions/workflows/gradle.yml/badge.svg">
  <img alt="CodeQL" src="https://github.com/Bram1903/AntiHealthIndicator/actions/workflows/codeql.yml/badge.svg">
  <img alt="GitHub Release" src="https://img.shields.io/github/release/Bram1903/AntiHealthIndicator.svg">
  <br>
  <a href="https://www.spigotmc.org/resources/antihealthindicator.114851/"><img alt="SpigotMC" src="https://img.shields.io/badge/-SpigotMC-blue?style=for-the-badge&logo=SpigotMC"></a>
  <a href="https://modrinth.com/plugin/antihealthindicator"><img alt="Modrinth" src="https://img.shields.io/badge/-Modrinth-green?style=for-the-badge&logo=Modrinth"></a>
  <br>
  <a href="https://discord.deathmotion.com"><img alt="Discord" src="https://img.shields.io/badge/-Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white"></a>
</div>

## Overview

The **AntiHealthIndicator** plugin prevents hackers and modders from seeing other players' health. Designed to be
lightweight with minimal server performance impact, it modifies packets directly, making it impossible to bypass. Additional features include hiding durability, enchantments, item stack amounts, attributes, player saturation,
absorption, and XP.

### Requires Conduit

Ensure the Conduit packet library is installed on your server.

## Table of Contents

- [Overview](#overview)
    - [Requires Conduit](#requires-conduit)
- [Showcase](#showcase)
- [Supported Platforms & Versions](#supported-platforms--versions)
- [Spoofers](#spoofers)
- [Commands](#commands)
- [Permission Nodes](#permission-nodes)
- [Installation](#installation)
- [Compiling From Source](#compiling-from-source)
    - [Prerequisites](#prerequisites)
    - [Steps](#steps)
- [Credits](#credits)
- [License](#license)

## Showcase

![Demo](docs/showcase/AntiHealthIndicator.gif)

## Supported Platforms & Versions

| Platform                           | Supported Versions |
|------------------------------------|--------------------|
| Bukkit (Spigot, Paper, Folia etc.) | 1.8.8 - 26.4       |
| Velocity                           | Latest Major       |
| BungeeCord                         | Latest Major       |
| Sponge                             | 1.19.4 - 26.4      |
| Fabric                             | 1.14.4 - 26.4      |
| NeoForge                           | 1.20.2 - 26.4      |
| Minestom                           | 26.4               |

On Fabric, NeoForge and Minestom it hides alone, with no command and no permissions. On Minestom the server's own
`main` calls `AntiHealthIndicatorMinestom.install(folder)` once Conduit is installed.

## Spoofers

The plugin includes various spoofing features:

- Health (including randomization)
- Air Ticks
- Player Absorption
- Player Saturation
- Player Gamemode
- Player XP
- Item Durability
- Item Enchantments
- Item Stack Amount
- Attributes

## Commands

- `/antihealthindicator` or `/ahi` - Main plugin command.

## Permission Nodes

Operators (OPs) have these permissions by default, except for `AntiHealthIndicator.Bypass`:

- `AntiHealthIndicator.Notify` - Notifies player of updates.
- `AntiHealthIndicator.Bypass` - Prevents receiving spoofed data
- `AntiHealthIndicator.Info` - Grants access to the `/antihealthindicator info` command. Everyone has it by default.
- `AntiHealthIndicator.Reload` - Grants access to the `/antihealthindicator reload` command.

## Installation

1. **Prerequisites**: Install Conduit.
2. **Download**: Get the latest release from
   the [GitHub release page](https://github.com/Bram1903/AntiHealthIndicator/releases/latest).
3. **Installation**: Move the downloaded plugin to your server's plugins directory.
4. **Configuration**: Customize settings in `config.yml`.
5. **Reload**: Reload the plugin using `/antihealthindicator reload` or restart the server to apply changes.

## Compiling From Source

### Prerequisites

- Java Development Kit (JDK) version 25 or higher
- [Git](https://git-scm.com/downloads)

### Steps

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/Bram1903/AntiHealthIndicator.git
   ```

2. **Navigate to Project Directory**:
   ```bash
   cd AntiHealthIndicator
   ```

3. **Compile the Source Code**:
   Use the Gradle wrapper to compile and generate a JAR file for each platform, under `platforms/<platform>/build/libs`:

   <details>
   <summary><strong>Linux / macOS</strong></summary>

   ```bash
   ./gradlew build
   ```
   </details>
   <details>
   <summary><strong>Windows</strong></summary>

   ```cmd
   .\gradlew build
   ```
   </details>

## Credits

Special thanks to:

- **[@Retrooper](https://github.com/retrooper)**: Author of [PacketEvents](https://github.com/retrooper/packetevents).
- **[@Tofaa](https://github.com/Tofaa2)**: Helped design the project infrastructure and logic. Check out
  his [EntityLib](https://github.com/Tofaa2/EntityLib).
- **[@Booky10](https://github.com/booky10)**: Helped with various complex matters.
- **[@Abhigya](https://github.com/AbhigyaKrishna)**: Designed the Gradle Build Chain.

## License

This project is licensed under the [GPL3 License](LICENSE).
