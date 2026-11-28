# Open bugs

Things still broken in v0.13.3. If you want to help, pick one and open a pull request. Small patches are much easier to review than a rewrite.

Read `FIXES.md` first. It tracks which version fixed what, and a few items below were marked fixed once and came back. It is the fastest way to check whether your build already has a change.

## Before you start

- One bug per pull request.
- Say which mod version and Minecraft version you tested.
- Include the log lines you looked at, not just "it does not work".
- The test machine is low end, integrated graphics and about 8 GB RAM. If your fix adds per frame work or grows the section grid, call that out.
- No new global singletons. Per player state belongs in `PlayerContext`.
- Game code uses Mojang mappings and targets Java 21.
- Game code targets 1.21 to 1.21.11. Version specific code goes behind an interface.
- Do not copy code from other mods. Check licenses first and tell us if you want to depend on a library.

## Iris hand redirect conflict

Status: confirmed crash on v0.13.3 with Iris 1.10.8.

`GameRendererMixin.sidebyside$splitHands` redirects the same `ItemInHandRenderer.renderHandsWithItems` call as Iris. Both use priority 1000, so Mixin keeps Iris's redirect, drops ours, and our redirect fails its injection check with `defaultRequire: 1`. The game crashes during startup before a world loads.

Workaround: disable Iris.

Fix: move our hand hook to MixinExtras `@WrapOperation` so both mods can wrap the same call. MixinExtras is already present at runtime through Fabric Loader, but the compile dependency needs adding.

## Sodium render distance conflict

Status: confirmed crash on v0.13.3 with Sodium 0.8.14.

Sodium's `LevelRendererMixin` rewrites `LevelRenderer.renderLevel` (`method_74752`) and removes the `Options.getEffectiveRenderDistance()` call that our `sidebyside$halfRenderDistance` redirect targets in `LevelRendererMixin`. The injection finds 0 targets and `defaultRequire: 1` crashes the game during startup.

This is separate from the Iris conflict. Turning Iris off is not enough on its own. Both Iris and Sodium need to be off for this build to start.

Fix: redirect a point Sodium does not rewrite, or use MixinExtras `@WrapOperation`. A quick compatibility option is `require = 0`, which lets the game boot with Sodium but skips the render distance boost inside `renderLevel`.

## Player 2 physics and movement

Status: partly fixed in v0.13.3, needs retest.

Player 2 is a server player with no client sending movement packets. The packet listener used to snap it back to the last acked position every tick. A mixin now skips that for the fake UUID, and `PlayerDriver` only writes look, jump, sneak and input impulses. Vanilla `aiStep` does the travel.

Still need checking: knockback, water push, falling, entity pushing, drowning and arrow key movement. If any of these fail, pull the `[SBS drive]` and `[SBS sync]` lines out of `latest.log` and put them in the issue.

## Picking up items

Status: broken in all versions.

Player 2 does not pick up dropped items. Look at how the fake connection and the server player interact around pickup and pickup animations.

## Respawn

Status: broken in all versions.

Respawning player 2 can leave the camera or the driver pointing at the old entity. There was also a view rebuild lockup on respawn, gated in v0.13.1. Both need checking together, since a fix to one can trigger the other.

## Fog leaking between views

Status: broken in all versions.

Water or biome fog from one half can show up in the other. The camera swap in `GameRendererMixin` was meant to keep them apart. Find where fog state is read before the swap happens.

## Mobs far from player 1 stop moving

Status: broken in all versions.

Relative entity move packets are held back to avoid applying movement twice on the fake connection. Mobs outside player 1 view can freeze as a result. This needs a way to forward them without the double apply.

## Player 2 skin

Status: default skin only.

The fake profile has no session, so a skin never loads. This is not a config fix. It needs a different approach to the fake profile.

## Controllers

Status: written, untested.

`GamepadPoll` and the keys screen have controller support, but nobody with a pad has reported back yet. Testing is as useful as code here.

## More than two players

Status: not built.

Custom three player layouts and the 2x2 grid are planned. The render path already takes a viewport rectangle, so this should be layout work rather than a new render path.

## Multiple monitors

Status: not built.

Assigning players to monitors and sizing each view per monitor are planned. The notes in `docs/research/` cover the tradeoffs.

## Testing a patch

Run `gradle build` and check the jar in `build/libs/`. The dedicated test instance is gone, so drop the jar into whichever 1.21.11 instance you use.

Keep the report short. If your patch fixes something, add the next version and a tick to `FIXES.md`. That file is how people decide which jar to try.

## Asking for help

Open an issue with the log and what you expected to happen. If you are unsure about the cause, ask before opening a pull request. It saves time on both sides.
