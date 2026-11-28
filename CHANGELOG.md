# Changelog

## v0.14.1

added the mod icon. it is a real png now, the file in the project root was actually a jpeg with a png name. removed the rule that said no branding yet.

## v0.14.0

player 2 no longer loses its input whenever any menu is open. the pause menu and other screens keep p2 controllable, only chat blocks it. this matches the rule that the game keeps running for both players while someone is in a menu.

## v0.13.3

v0.13.2 crashed on launch, the revert call lives in tickPlayer not tick. retargeted, same skip logic.

## v0.13.2

outside dev found it. the packet listener snapped player 2 back to the last acked spot every tick after physics ran, so vanilla movement never stuck. new mixin skips that revert for player 2 only, verified the call in bytecode first. manual travel call deleted, driver only writes look jump sneak and the input impulses now.

## v0.13.1

fixes the lockup when player 2 respawns or chunks stream. view rebuilds only fire when the needed radius actually grows, and the boost is capped so integrated graphics survive it.

## v0.13.0

movement runs through vanilla travel now. the driver only sets look jump sneak and the input impulses, then calls player travel once per tick. no velocity overwrite and no hand rolled gravity. knockback water push swimming drowning falling and friction all come from vanilla physics. covers the checklist sections on combat knockback fluids gravity and entities.

## v0.12.1

chunk unload freeze fixes. view rebuild now only runs when the replica appears and at most once per 10 seconds, and the section grid stays centered on player 1 instead of flip flopping every half.

## v0.12.0

overlays are per half now. water fire suffocation and totem read each half own player through a screen effect mixin, so pops and burns stop leaking across. player 2 chunks stream to the shared client now, chunk and block packets forward while far entity moves stay server side to avoid double apply, render distance grows to cover both players. hands use live swing now.

## v0.11.2

v0.9.4 movement driver is back. arrows walk, pushes move, cliffs fall, same numbers as the version that worked. everything newer stays: keys screen, per half hud and cooldown, creative isolation, input save, health sync, uuid lookup, teleport ack reset. knockback still open.

## v0.11.1

rubberband fix from carpet. the fake connection never acked teleports so the server kept snapping player 2 back, now resetPosition runs every 10 ticks plus chunk tracking moves. player 2 joins with keys unless a pad is saved. selected hotbar slot only syncs on change so the pickup bounce stops looping. sync logs server and replica ids every 30 seconds.

## v0.11.0

driver rewrite after studying carpet fake players. no more custom gravity or velocity overwrite, the driver only writes look jump sneak and the zza xxa impulses on server tick start and vanilla travel does the rest. that brings back falling knockback water push swimming and drowning through normal physics. silent connection uses serverbound now. each half reads its own game mode for the hotbar, so creative on player 1 no longer flips player 2. driver logs one line every 30 seconds for diagnostics.

## v0.10.3

player 2 input is saved now and defaults to custom keys on join, so they move right away every launch. health copies to the replica every tick so damage actually shows in their half.

## v0.10.2

replica lookup now matches by uuid instead of entity id, so camera hands and inventory sync find player 2 even if ids ever overlap. temp hand logging is out.

## v0.10.1

knockback now plays out, the driver leaves velocity alone while hurtTime is up. movement is snappy again, high friction on stop so no more hover drift. crosshair attack indicator reads each half own player plus its own pick target, and the attack ticker syncs to the replica. dead players are skipped by the driver.

## v0.10.0

player 2 keys screen is in. same rows as the vanilla controls list, click to rebind, red on conflict, reset button, saved to config. defaults match the old alt keys so nothing breaks. setup and config both link to it. physics keeps more outside velocity so knockback and flow push less. player 2 hands skip the wrong player fallback and only draw the offhand when it has something. gl flush between halves for the shared fog uniform. inventory sync marks changed.

## v0.9.4

stacked hud shows again. overlays draw fullscreen clipped, crosshair stays centered, hotbar and chat anchor to each half bottom. player 2 falls off edges now, keeps knockback and water push, swims up with jump. air syncs to the replica. camera entity swaps per half so fog and effects stay in their own view. F8 also prints water air and mode.

## v0.9.3

border and names draw again. the hud takeover cancelled the render method which skipped them. they live inside the takeover now

## v0.9.2

player 2 keeps outside velocity now so knockback explosions and pushing work. snappier blend numbers too

## v0.9.1

ground check reads the collision flag instead of the stuck onground state. F8 also prints player 2 physics now

## v0.9.0

each half draws its own hud now. hotbar health hunger air chat crosshair, all per half. hands show each players own items. player 2 inventory food and selected slot sync over. numpad plus minus switch hotbar slots. icons are out

## v0.8.0

setup screen shows device icons now. keyboard strip and controller strip, both drawn from sprite files

## v0.7.0

monitor detection plus per player monitor assignment in setup and mod menu screens. saved to config. spanning across monitors still needs a two monitor rig to prove

## v0.6.1

player names were invisible cause the white had zero alpha lol. fixed

## v0.6.0

split border between the halves now plus your name in your own corner so you always know which half is yours

## v0.5.5

player 2 strafed backwards, left went right and right went left. flipped the sign, one line

## v0.5.4

shader globals update per half with that half camera now, was player 1's for both. entity outline glow follows each half own pick too

## v0.5.3

game crashed on startup cause the keybind category got registered twice. 0.5.2 never even launched lol

## v0.5.2

F8 dumps split state to the log (version, layout, both cameras). built it so we stop guessing which build is running

## v0.5.1

each half renders through its own camera object instead of sharing one. player 2 respawns on its own now plus a button for it in setup. setup also shows status and version

## v0.5.0

layouts. horizontal and vertical split, config file, layout buttons in setup and a mod menu screen. changes apply live

## v0.4.0

input routing. setup screen on F9 and pause menu, per player devices. alt keys drive player 2 (walk look jump attack). pause menu keeps the game running while split is on. every half got its own walk bob outline nametag rules and fov

## v0.3.0

second player. fake player 2 joins singleplayer by itself on a silent connection. each viewport follows its own player. PlayerContext holds the per player stuff

## v0.2.0

split render. world draws twice per frame into left and right, same camera back then. each half own aspect from its own size. crosshair and outline once per half

## v0.1.0

first scaffold. fabric project for 1.21.11 with mojang mappings. loads and logs, thats it
