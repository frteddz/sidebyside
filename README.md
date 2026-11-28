# SideBySide (SBS)

![Minecraft Version](https://img.shields.io/badge/Minecraft-1.21.11-brightgreen?style=flat-square&logo=minecraft)
![Mod Loader](https://img.shields.io/badge/Mod_Loader-Fabric-dbd0b4?style=flat-square)
![Environment](https://img.shields.io/badge/Environment-Client-blue?style=flat-square)
![Version](https://img.shields.io/badge/Version-v0.13.3-orange?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-red?style=flat-square&logo=openjdk)
![License](https://img.shields.io/badge/License-All_Rights_Reserved-lightgrey?style=flat-square)
[![GitHub Issues](https://img.shields.io/github/issues/frteddz/sidebyside?style=flat-square)](https://github.com/frteddz/sidebyside/issues)

Split screen for Minecraft Java in a single game instance. Unlike other split screen mods SideBySide **doesn't** need to launch another instance or a window so everything runs in a **single instance**

## What works

Load a singleplayer world and player 2 joins by itself after about a second. The screen splits left and right, and you can switch to stacked in the settings. Each player gets their own view, hotbar, health, crosshair and hand.

Press F9 for the setup screen. Player 1 is always keyboard and mouse. Player 2 can be unassigned, alt keys, or a controller. Alt keys are arrows to move, numpad 8/4/6/2 to look, numpad 0 to jump, decimal to sneak, 1 to attack and enter to use. I added them mostly for testing, but they kinda work '_'

Escape opens the pause menu without pausing the world just like in normal multiplayer and splitscreen on console. Otherwise player 2 would freeze every time player 1 opened a menu.

Chat is shared. Inventory and progress are separate for each player. (very unstable as of right now)

## Install

You need Minecraft 1.21.11, Fabric Loader 0.16 or newer, and Fabric API.

1. Install Fabric for 1.21.11.
2. Drop `sidebyside-v0.13.3+fabric-1.21.11.jar` into your `mods` folder.
3. Launch the game. If you see `[SideBySide] init` in the log, it loaded.

Mod Menu is optional. It adds a settings screen, but the mod runs fine without it.

## Build

`gradle build` with Java 21 and Mojang mappings. The jar ends up in `build/libs/`.

## Known problems

- Controllers are written but I haven't tested one yet. If you try, let me know what happens by opening an issue [here](https://github.com/frteddz/sidebyside/issues).
- Player 2 has the default skin because offline accounts don't have one.
- Fog can bleed between the two views.
- Item pickup and respawning player 2 are broken.

I'm working on knockback, water push and drowning right now. Check `FIXES.md` before reporting those, it lists what got fixed in which version.

I've only tested this on a low end machine with integrated graphics, **and I haven't tried it with other mods.**

## Docs

Setup, troubleshooting and research notes are in `docs/`.

## Contributing

Contributions to SideBySide are always welcome! Here is how you can help:

- **Report bugs:** [Open an issue](https://github.com/frteddz/sidebyside/issues) if you run into any problems or have a feature request.
- **Fix bugs:** Feel free to [fork the repository](https://github.com/frteddz/sidebyside/fork), so you could make your changes, fix bugs or add some more features. (you can find open bugs [here!](https://github.com/frteddz/sidebyside/blob/main/docs/research/open_bugs.md))

## AI Usage

I've used AI for research in these files:

- [sources.md](https://github.com/frteddz/sidebyside/tree/main/docs/research/sources.md)
- [single_instance_limits.md](https://github.com/frteddz/sidebyside/tree/main/docs/research/single_instance_limits.md)
- [knockback.md](https://github.com/frteddz/sidebyside/tree/main/docs/research/knockback.md)
- [chunk_loading.md](https://github.com/frteddz/sidebyside/tree/main/docs/research/chunk_loading.md)
- [fog.md](https://github.com/frteddz/sidebyside/tree/main/docs/research/fog.md)
- [player_movement.md](https://github.com/frteddz/sidebyside/tree/main/docs/research/player_movement.md)

## License

All rights reserved. The source is public so people can read it, study it and send fixes. **but don't copy code into another mod without asking.**
