# Fixes per version

check here which version has which fix. tick means present and confirmed, cross means missing. based on test reports, marks update on retest.

## movement with arrow keys

- v0.9.4: tick
- v0.10.0: tick
- v0.10.1: tick
- v0.10.2: tick
- v0.10.3: cross, reported frozen
- v0.11.0: cross, zza rewrite froze player 2
- v0.11.1: cross, same rewrite
- v0.11.2: tick, v0.9.4 driver restored, needs retest
- v0.12.1: tick, view rebuild throttle, needs retest
- v0.13.0: tick, vanilla travel driver, needs retest
- v0.13.2: tick, revert skipped so vanilla moves stick, needs retest
- v0.13.3: tick, retargeted to tickPlayer, needs retest
- v0.14.0: tick, input no longer blocked by menus, needs retest

## entity pushing player 2

- v0.9.4: tick
- v0.11.2: tick, same driver as v0.9.4
- v0.13.0: tick, vanilla travel, needs retest
- v0.13.2: tick, single physics pass, needs retest
- v0.13.3: tick, needs retest

## falling off cliffs

- v0.9.4: tick
- v0.11.2: tick, same driver as v0.9.4
- v0.13.0: tick, vanilla gravity, needs retest
- v0.13.2: tick, needs retest
- v0.13.3: tick, needs retest

## knockback

- all versions before v0.13.2: cross
- v0.13.2: never launched, crash
- v0.13.3: tick, revert skipped, needs retest

## separate hotbars

- v0.9.4: cross
- v0.10.0 and up: tick, per half hud

## creative hotbar isolation

- v0.11.0 and up: tick

## player 2 keys screen

- v0.10.0 and up: tick

## per half crosshair cooldown

- v0.10.1 and up: tick

## drown

- all versions before v0.13.0: cross
- v0.13.0: tick, vanilla air logic, needs retest

## water push

- all versions before v0.13.2: cross
- v0.13.2: never launched, crash
- v0.13.3: tick, revert skipped, needs retest

## fog leak

- all versions so far: cross

## overlays like totem and fire

- v0.12.0 and up: tick, per half player

## chunk loading for player 2

- v0.12.0 and up: tick, streams over, unload freeze fixed in v0.12.1, rebuild lockup fixed in v0.13.1, needs retest

## mobs moving far from player 1

- all versions so far: cross, movement packets held back to avoid double apply

## player 2 hands

- v0.10.3 and up: tick, shows but default skin only
- correct skin: cross, fake accounts have no skin

## pickup

- all versions so far: cross

## death respawn stuck

- all versions so far: cross
