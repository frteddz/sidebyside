# Progress

## Open bugs

- attack charge never fills for the fake player, so i force full charge every swing with a manual cooldown. works but no idea why the ticker stays zero
- sneak pose never shows on the replica. flag sets, body ignores it
- block use never verified. couldnt get an item into player 2 hands on the test world for ages, then spawn protection ate the test. still open

## Phase 0: Setup (done)

fabric project for 1.21.11, mojang mappings. loom 1.18.4 loader 0.19.5 gradle 9.7 java 25 to configure game targets 21. loads and logs

## Phase 1: Prove the render (done)

same camera rendered left and right. each half draws into its own half size target with its own aspect then both get blitted to main. crosshair once per half. outline and hand followed the half camera from phase 2 on

files: `view/Viewport`, `view/SplitState`, `view/SplitProjection`, `view/SplitTargets`, `mixin/GameRendererMixin`, `mixin/GuiMixin`, `mixin/MinecraftMixin`, `sidebyside.mixins.json`

tested on a clean instance (only fabric api plus this) in a superflat world. both halves pixel identical in the world bit, 60fps vsync, still square after resizing to 1280x720. shots in `docs/shots/`

stuff i learned the hard way:
- global GL scissor does nothing for level draws in 1.21.11. every batch pass resets it. dont bother
- `copyTextureToTexture` takes endpoints not sizes. cant copy to a nonzero offset with it. composite uses raw `glBlitFramebuffer` with two FBOs. one FBO on both ends shares the attachment and reads back garbage
- stale enabled scissor clips blits too, composite disables it first and restores after
- `getProjectionMatrixForCulling` calls `getProjectionMatrix` inside. touch only one or the frustum breaks and the render thread hangs with zero errors in the log. that one cost me an hour

known issues back then: hotbar hearts hunger toasts still full width. hand in both halves

## Phase 2: Second camera and player (done)

fake player 2 joins singleplayer by itself after player 1. silent connection drops everything outbound, skips protocol setup, keepalive gets reset every server tick so it never times out. failed spawns get removed so retry starts clean. `PlayerContext` holds the per player state

each half sets up the main camera from its own player before rendering. camera uses the client replica so first person head stays hidden. `LevelRendererMixin` overwrites entity extraction so the local player also draws in halves where it isnt the camera

files: `player/PlayerContext`, `player/InputSource`, `player/KeepAliveReset`, `player/SecondPlayer`, `net/SilentConnection`, `mixin/ServerCommonMixin`, `mixin/LevelRendererMixin`, camera setup in `GameRendererMixin`

tested: left shows player 2 with nametag, right shows tester. shot in `docs/shots/phase2.png`. session stays up, rotation and pos sync live

more lessons:
- never reference a mixin class from mod code, classloading explodes. expose your own interface and implement it in the mixin
- mixin `server` section doesnt apply on physical client even with integrated server. shared server mixins go top level
- `ModifyExpressionValue` on INSTANCEOF isnt supported here. extract needed a full overwrite
- shadow of a private concrete method cant be abstract. invoker for those
- fake players own login fires fabric join event. ignore its uuid or it respawns every tick and spams chat
- spawn teleport rotation sometimes reaches the replica late. later teleports sync fine

known issues back then: outline and hand followed player 1 in both halves

## Phase 3: Input routing (done)

setup screen on F9 and pause menu. player 1 stuck to keyboard mouse, player 2 cycles unassigned alt keys pads. alt keys (arrows plus numpad) drive player 2 through the same path pads will use. walk look jump attack all verified by reading positions and pig health. pause menu keeps the server running while split is on. gamepad polling is written, no pad here to try it

every half is isolated now: own camera object, own walk bob, own outline from its own pick, own nametag rules, own fov (player 2 gets base fov, player 1 sprint never leaks over). measured it: rotating walking jumping sprinting as player 1 moves zero terrain pixels in player 2 half

files: `player/PlayerInput`, `player/PlayerDriver`, `player/AttackCharge`, `input/GamepadPoll`, `input/AltKeysPoll`, `input/InputPoll`, `gui/SetupScreen`, `mixin/PauseScreenMixin`, `mixin/LivingEntityMixin`, `mixin/LivingEntityRendererMixin`, pause redirects in `MinecraftMixin`, outline redirects, fov redirects, `ClientSideBySide`, `view/SplitPick`

more lessons:
- server players never call `travel()` themselves, client normally drives it with move packets. fakes just freeze. move packets get dropped for fakes that never finish loading so the driver moves them directly with its own gravity and jump numbers
- `Screen.render` override for labels never drew anything. widgets render fine so setup uses `StringWidget`
- pause that keeps running: redirect `isPauseScreen` in client tick so the pause flag never sets while split. one change covers esc focus loss and death screen
- mixin `render` doesnt exist on `Minecraft`, its `runTick`
- keybind categories are records now, register by identifier. label key is `key.category.<path>`
- registering the same category twice crashes startup. ask me how i know (0.5.2 never launched lol)

## Phase 4: Layouts (done, needs a live check)

horizontal and vertical split, config file at `config/sidebyside.json`, layout buttons in setup and a mod menu screen. flips live, targets rebuild themselves on resize. mod menu is soft dep, mod runs fine without it

files: `view/SplitLayout`, `config/SideBySideConfig`, `gui/ConfigScreen`, `compat/ModMenuEntry`, layout aware `Viewport` and crosshair

compiled and the redirects all matched, but i havent seen vertical on screen myself yet. needs eyes on it

next: 3 to 4 players, join and leave mid game, perf pass. then polish

## Per half HUD (done, needs eyes on it)

gui draws twice now, once per half with that half camera swapped in. hotbar health armor food air crosshair chat, all per half. boss bar tab scoreboard titles and potion icons still draw once full width. pause and inventory screens are still shared, thats next

hands show each players own items through renderArmWithItem directly. player 2 inventory food and selected slot copy over every client tick cause the fake connection drops the sync packets. numpad plus minus switch hotbar slots

files: `GuiMixin` split hud, `ItemInHandInvoker`, hand redirect in `GameRendererMixin`, `player/ClientPlayerSync`, slot cycle input

notes:
- hotbar health food air all read the camera player already, swapping the camera entity per half was enough. no copies needed
- renderHandsWithItems takes LocalPlayer so the replica cant go through it. renderArmWithItem takes AbstractClientPlayer so that works
- equipment (hands armor) syncs to tracking players by itself. container slots food and selected slot dont, copied manually same process no packets
- potion icons and exp bar still player 1 only. exp level never syncs to tracking players

## v0.14.1 mod icon

icon.png was sitting untracked in the project root and was a jpeg with a png extension. converted it to a real png, copied it into resources and added the icon field to fabric.mod.json. removed the no branding rule from AGENTS.md.

files: `src/main/resources/icon.png`, `fabric.mod.json`, `AGENTS.md`

## v0.14.0 input during menus

InputPoll dropped player 2 input for every open screen, which includes the pause menu. That contradicts the design where the game keeps running for both players while one is in a menu. narrowed the block to ChatScreen so typing in chat does not drive player 2, but pause and config screens no longer freeze its input.

files: `input/InputPoll`

## v0.13.3 launch crash

v0.13.2 never launched, the absSnapTo revert sits in the private tickPlayer method, not tick. retargeted there. same skip for the fake uuid.

files: `mixin/ServerGamePacketListenerMixin`

## v0.13.2 revert skip

a dev reading the code spotted the real cause. ServerGamePacketListenerImpl.tick runs doTick then absSnapTo back to the last acked spot, wiping every vanilla move for a packetless player. confirmed the exact call in bytecode. new common mixin skips just that revert for the fake uuid, defaultRequire crashes on launch if the target ever drifts. manual travel deleted with it, so single friction gravity knockback and fluid pass like a normal entity.

files: `mixin/ServerGamePacketListenerMixin`, `sidebyside.mixins.json`, `player/PlayerDriver`

## v0.13.1 rebuild throttle

respawn and chunk streaming retriggered full view rebuilds every time the replica flickered, locking the game on weak hardware. rebuilds now only fire when the needed radius grows by 4 or more, and the boost caps at 12 so the section storage stays small.

files: `player/ClientPlayerSync`, `view/SplitRenderDistance`

## v0.13.0 vanilla travel driver

the zza only attempt froze because server players never consume those fields on their own, nothing calls travel for them without move packets. now the driver calls player travel with the wish vector directly after setting look jump sneak and the impulses. vanilla integrates fluids gravity friction knockback and push in one place. deleted the custom move blend and probe code for good.

files: `player/PlayerDriver`

## v0.12.1 unload freeze

replica appear rebuilds were unthrottled and the section grid recentered twice per frame. rebuilds now only fire on appear with a 10 second debounce, grid stays pinned to player 1. still needs the log to settle knockback, drive lines print input wish and velocity every 30 seconds.

files: `player/ClientPlayerSync`, `mixin/LevelRendererMixin`

## v0.12.0 per half overlays and chunks

found where the overlays live: ScreenEffectRenderer reads minecraft.player for suffocation water fire and totem, all p1 in both halves before. new mixin swaps in the half player, totem tracks p2 pops by entity event. chunks for p2 areas now forward over the fake connection with a far check on forgets, view area grows to fit both players and rebuilds on replica change. entity movement packets stay out on purpose, they would apply twice up close. mobs far from p1 stand still for now, noted below.

files: `mixin/ScreenEffectRendererMixin`, `mixin/ClientPacketListenerMixin`, `mixin/LevelRendererMixin`, `net/SilentConnection`, `view/SplitRenderDistance`, `view/SplitState`, `player/ClientPlayerSync`

## v0.11.2 v0.9.4 driver restored

the zza rewrite froze player 2, server players do not consume those fields without move packets. reverted to the v0.9.4 custom move with identical numbers, drive back on end tick after keepalive. kept the newer layers on top: keys screen, hotbar isolation, input save, health sync, uuid lookup, ack reset. added FIXES.md so each version fix can be checked in one place.

files: `player/PlayerDriver`, `SideBySide`, `FIXES.md`

## v0.11.1 anti rubberband

the fake connection never acked teleports, so the server snapped player 2 back to the acked spot every tick. that explains frozen in air, no push, no knockback and no pickup all at once. carpet calls resetPosition every 10 ticks and moves chunk tracking, now we do both in keepAlive. spawn also calls stopRiding. p2 input at spawn is keys unless a pad was saved. selected slot sync is guarded so the hotbar bounce ends. sync auto logs both ids every 30 seconds so a missing replica shows in the log.

files: `player/SecondPlayer`, `player/ClientPlayerSync`

## v0.11.0 carpet style driver

studied carpet EntityPlayerMPFake plus FakeClientConnection plus EntityPlayerActionPack, notes in Research. the lesson is drive through input fields and let vanilla travel integrate, never overwrite velocity or call move by hand. deleted the whole custom move method with its blends and ground probe. knockback water push falling swimming and drowning should now behave like a real player. silent connection is serverbound now. hotbar isolation per half game mode covers spectator tabs health xp bar and item name. driver logs pos vel input and air every 600 ticks so a stuck player 2 leaves evidence in the log.

needs full retest: move jump swim drown knockback push pickup fall hands fog death.

files: `player/PlayerDriver`, `SideBySide`, `net/SilentConnection`, `mixin/GuiMixin`, `Research/RESEARCH.md`

## v0.10.3 input default and health sync

player 2 joins with custom keys already on and the choice saves across launches. health syncs to the replica so hits show in the right half even though hurt packets get dropped. if movement is still dead send the F9 status line plus the F8 player2 line, that tells spawn apart from input apart from driver.

files: `config/SideBySideConfig`, `player/SecondPlayer`, `gui/SetupScreen`, `player/ClientPlayerSync`

## v0.10.2 replica lookup by uuid

id lookup could hand back the wrong player, uuid match cannot. camera setup and inventory sync both use it now. hands still render through the replica path, still needs eyes on it in game.

files: `player/ClientPlayerSync`, `mixin/GameRendererMixin`

## v0.10.1 knockback, drift, crosshair

knockback was the focus. the driver used to lerp velocity every tick so a hit never showed. now while hurtTime is up it keeps velocity as is and moves with it, then hands control back. blends are back to snappy values with strong stop friction so walking no longer hovers. crosshair no longer shows player 1 cooldown in player 2 half, it reads the half own player and pick target, ticker copies over every tick. driver skips dead players. player 1 death stuck on loading still needs a repro with a log, nothing conclusive found.

files: `player/PlayerDriver`, `mixin/GuiMixin`, `view/SplitState`, `player/AttackCharge`, `mixin/LivingEntityMixin`, `player/ClientPlayerSync`

## v0.10.0 keys and carryover fixes

keys screen added from setup and config. rows copy the vanilla controls list, rebind with keyboard or mouse, esc clears, red means it clashes with player 1 or another player 2 key. saved in sidebyside.json.

carryover from the last bug list, needs eyes on it: drown still open, fog leak still open, knockback and water push still weak, pickup still open, hand skin still default. what i changed this round: lower blends to keep outside velocity longer, noPhysics and noGravity forced off on spawn, inventory setChanged after sync, hands never fall back to player 1 and offhand only draws with an item, gl flush between halves.

files: `input/Player2Keys`, `gui/Player2KeysScreen`, `input/AltKeysPoll`, `gui/SetupScreen`, `gui/ConfigScreen`, `config/SideBySideConfig`, `ClientSideBySide`, `player/PlayerDriver`, `player/SecondPlayer`, `player/ClientPlayerSync`, `mixin/GameRendererMixin`

## v0.9.4 bugfix round

stacked hud was invisible cause the centered shift moved the bottom anchored hotbar out of the scissor. overlays now draw with no shift, crosshair with centered shift, hotbar and chat with bottom anchored shift. driver now probes ground with -0.08 so walking off an edge falls, keeps upward velocity for knockback, keeps more velocity when idle so pushes and flows accumulate, swims in water and lava. air copies to the replica every client tick. world render swaps the camera entity per half so fog and camera effects stay local. F8 prints water eyeWater air and mode for both.

files: `mixin/GuiMixin`, `player/PlayerDriver`, `player/ClientPlayerSync`, `mixin/GameRendererMixin`, `ClientSideBySide`

needs eyes on it: stacked hotbars, cliff fall, water push, underwater air loss, underwater fog leak. if air still infinite send the F8 log while player 2 is underwater.

## Phase 4b: Multi monitor (half done)

detects monitors through glfw (pos size refresh), refreshes on setup open and every 200 ticks for hotplug. each player gets assigned a monitor in setup and in the mod menu screen, saved to config. viewports were already plain rects so nothing in the render path had to change

files: `view/MonitorInfo`, `view/Monitors`, monitor index on `PlayerContext`, `playerMonitors` in config

honest state: one monitor here so spanning across two never ran. players on separate monitors and different resolutions scaling and refresh are all unverified. needs a two monitor rig before calling it done
