# Aether Wings

A client-side Fabric cosmetic mod for Minecraft 26.2 that adds broad, layered, articulated feather wings to your own player model.

## Features
- Independently animated left and right wings with layered feather segments.
- Idle sway, movement flutter, crouch adjustment, and a wide fall-flying pose.
- Four colour palettes: Celestial, Abyss, Inferno, and Ethereal.
- No flight, abilities, dash, packets, server plugin, or server-side installation.
- Wings render only for your own player and are hidden in first-person.

## Controls
- **V** — toggle wings
- **B** — cycle wing palette

Both keybinds can be changed under **Options → Controls → Key Binds → Aether Wings**.

The enabled state and selected palette are stored in `config/aether-wings.properties`.

## Build
Requires JDK 25 and Gradle 9.8.2.

```bash
gradle build
```

The mod JAR is created in `build/libs/`. A GitHub Actions workflow also builds the project and uploads the JAR as an artifact.

## Install
Put the built `aether-wings-*.jar` in your Fabric instance's `mods` folder. Only the client needs the mod.

## Compatibility
- Minecraft 26.2
- Fabric Loader 0.19.5 or newer
- Java 25
