# ChatGPT Visuals

A client-side Fabric visual mod foundation for **Minecraft 1.21.11**.

## Current features

- Categorized Click GUI with live module search.
- Module enable switches and per-module settings.
- Left-click to increase/cycle a setting; right-click to decrease numeric settings.
- Animated menu entrance and a dark graphite / ice-blue interface.
- HUD editor with draggable elements, visibility controls, and scale adjustment.
- In-game Watermark, FPS, and Coordinates HUD elements.
- JSON configuration saved automatically in `<game directory>/chatgpt-visuals/config.json`.
- Modular categories: HUD, Interface, and Effects.

## Keybinds

| Key | Action |
| --- | --- |
| Right Shift | Open Click GUI |
| Right Ctrl | Open HUD Editor |
| Left click | Toggle module / select / increase setting |
| Right click | Hide or show HUD element / decrease numeric setting |
| Mouse wheel | Adjust selected HUD element scale |

## Build

Requirements: Java 21 and Gradle compatible with Fabric Loom 1.14.

```bash
gradle build
```

The build workflow is configured in GitHub Actions and uploads the built JAR as an artifact when a workflow run completes.

## Notes

This repository is an evolving visual-client foundation, not a finished client release. The current HUD implementation covers the watermark, FPS, and coordinates. Additional widgets, a bundled custom TTF font, and further visual polish remain planned.

## License

MIT
