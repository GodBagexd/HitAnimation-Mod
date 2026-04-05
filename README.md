# HitAnimation

A Minecraft 1.8.9 Forge mod that displays a colored overlay on entities when you hit them.

## Features

- Pink translucent box appears on entities you attack
- Smooth fade-out effect over a configurable duration
- Fully configurable RGBA color values
- Works on all living entities

## Installation

1. Install [Minecraft Forge](https://files.minecraftforge.net/) for 1.8.9
2. Drop the `.jar` file into your `.minecraft/mods/` folder
3. Launch Minecraft with the Forge profile

## Configuration

Settings are stored in `.minecraft/config/hitanimation/hitanimation.json`:

| Setting | Default | Description |
|---------|---------|-------------|
| `enabled` | `true` | Master toggle |
| `displayDuration` | `400` | How long the hit overlay stays visible (ms) |
| `colorR` | `1.0` | Red component (0.0 - 1.0) |
| `colorG` | `0.4` | Green component (0.0 - 1.0) |
| `colorB` | `0.7` | Blue component (0.0 - 1.0) |
| `colorA` | `0.5` | Alpha / opacity (0.0 - 1.0) |

## Building

```
gradlew build
```

The compiled jar will be in `build/libs/`.

## License

MIT
