# Slotted Armor HUD: unofficial NeoForge 26.3 port (from Fabric 1.2.5)

Status: NOT compiled or tested in game.

## Build
Option A (nothing to install): push this folder to a GitHub repository, open
Actions > build, and download the `mod-jar` artifact.

Option B: install JDK 25 and Gradle 9.2.1, then run `gradle build`
(or `gradle runClient`). The jar appears in `build/libs/`.

## Changes from 1.2.5
- Mixins replaced by NeoForge HUD layers and layer events.
- Mod Menu and Cloth Config replaced by NeoForge's config screen (Mods > Config).
- Settings live in `config/slotted_armor_hud-client.toml`. The old JSON is not imported.
- The live preview while the config screen is open was not ported.
