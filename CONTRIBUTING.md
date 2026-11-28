# Contributing

Thanks for wanting to help. The open bug list is in `docs/research/open_bugs.md` and `FIXES.md` shows which version fixed what. Read both before picking something up.

## Reporting bugs

Open an issue with:

- the mod version and Minecraft version
- what you expected and what happened
- the relevant `latest.log` lines

Screenshots help for anything visual. If you are not sure it is a bug, ask first.

## Setting up

Java 21, Gradle, Mojang mappings. Run `gradle build` and the jar lands in `build/libs/`. Drop it into a 1.21.11 Fabric instance with Fabric API. Mod Menu is optional.

The test machine is low end, integrated graphics and about 8 GB RAM. Avoid per frame work and anything that grows the section grid. If you cannot avoid it, say so in the pull request.

## Pull requests

- One bug or one feature per pull request.
- Keep the patch focused. Small diffs get reviewed faster.
- No new global singletons. Per player state goes in `PlayerContext`.
- Put version specific code behind an interface. Game code targets 1.21 to 1.21.11.
- Do not copy code from other mods. Check the license of anything you want to depend on and tell us first.
- If you fix a bug, add the next version and a tick to `FIXES.md`.

Commit messages use a prefix: `Feat:`, `Fix:`, `Docs:`, `Chore:`, `Refactor:`, `Perf:`, `Test:`, `Build:`, `Ci:` or `Revert:`.

## Testing

Say exactly what you tested. Do not claim something works without running it. Logs and screenshots are welcome, and they are how a fix gets confirmed.

By opening a pull request you confirm the work is yours and that the copyright holder may use it in this project. See [LICENSE](https://github.com/frteddz/sidebyside/blob/main/LICENSE).
