# knockback in minecraft java, how it is computed, and how it reaches a player's client

research notes for the sidebyside mod, scoped to 1.21 through 1.21.11. every claim carries a source tag like [S8], and sources.md says how much to trust each one. [inference] means my own reasoning, not something a source said. [verify] means open the decompiled code before relying on it.

## 1. the core function (server side)

1.1. LivingEntity.knockback(power, x, z) does this [S9, S18]:  
   - power = power * (1.0 - knockback_resistance attribute)  
   - if power <= 0, nothing happens  
   - hasImpulse = true  
   - new horizontal velocity = old horizontal velocity / 2, minus a horizontal push of size power  
   - new vertical velocity = onGround ? min(0.4, old y / 2 + power) : old y  
1.2. the push vector is built from the x and z arguments. the retrieved code excerpt shows it as a variable named deltaVector but not the line that builds it, so the exact normalizing step is not confirmed [S9] [verify]  
1.3. the hurt path calls knockback with a base strength of 0.4 [S9]  
1.4. x and z point toward the source of the knockback, and the entity is pushed the opposite way [S17]  
1.5. mob melee pushes along the attacker's yaw through this same function [S18]. player melee probably does the same [verify]

## 2. what scales or blocks it

2.1. knockback_resistance multiplies the velocity: A = v * (1 - r/100). each netherite piece gives 10%, 40% for a full set [S8]. attribute range is 0 to 1 [S13]  
2.2. since 22w03a (1.18.2) resistance no longer gives a random chance to ignore all knockback [S8]  
2.3. explosion knockback resistance comes from Blast Protection at 15% per level, stacking across pieces, so two Blast Protection IV pieces reach 100%. it also reduces wind charge and wind burst knockback [S8]. matching attribute: explosion_knockback_resistance, range 0 to 1 [S13]  
2.4. attack_knockback attribute (range 0 to 5) is extra knockback the attacker deals, and knockback has a base strength that the attribute does not represent [S13]  
2.5. the knockback enchantment adds to it and stacks with sprint knockback [S8]  
2.6. natural resistance: iron golem, shulker, warden, ender dragon 100%. hoglin, zoglin, polar bear 60%. ravager 70% in java. squid and glow squid 85%. zombie types 0 to 5% decided on spawn [S8]. players only get resistance from armor and attributes

## 3. attack knockback rules in java [S8]

3.1. grounded targets are knocked into the air and away from the attack  
3.2. airborne targets get horizontal knockback only (since 15w49a)  
3.3. targets inside a minecart, boat, or riding a mount never get knockback  
3.4. during the 0.5 second attack invulnerability window, knockback is negated except when the attacker uses a sword with the knockback enchantment [verify]  
3.5. attacks that deal 0 damage (for example under weakness) deal no knockback  
3.6. snowballs and eggs knock mobs back even without damage. in java they do not knock players back  
3.7. most natural damage (burning, drowning, lightning, falling, suffocation, cramming, starvation, poison, wither, instant damage, fire, cactus, lava, magma, campfire, sweet berry bush) only stutters movement and gives no horizontal knockback  
3.8. indirect sources that do knock back normally: ender dragon breath, guardian beam, warden sonic boom, ravager roar, evoker fangs, thorns, lingering harming clouds  
3.9. sprint knockback attack: extra knockback with its own sound. it cannot happen together with a critical hit or sweep (sprint takes priority over crit), but it can happen with smash attacks. it adds nothing against knockback immune targets, except armor stands [S8]  
3.10. the sprint attack charge threshold conflicts between sources: 84.8% on the wiki [S8], 90% in the NeoForge interaction docs [S13]. unresolved [verify]

## 4. getting the velocity to the player's client

4.1. player movement is simulated on the client. the server only pushes a velocity when a flag is set, and taking damage sets it [S10]  
4.2. the flag is hurtMarked on the entity. at the end of the tick the server sends Set Entity Velocity (set_entity_motion) [S10, S11]  
4.3. the packet is absolute, not additive. the client sets its motion to the packet's vector, and the server computes that vector from its stored velocity for the player plus the knockback [S10]  
4.4. on a dedicated server the stored velocity of a player is often wrong, because the server applies gravity to players even though the client owns that, and input is not mirrored. this is reported in two open Mojira issues [S10]  
4.5. in singleplayer both sides share the value, which hides the problem [S10]  
4.6. a spigot report says damage from non living sources like arrows calls knockback without sending the velocity packet, which makes the knockback too small [S10]. this is a plugin server report, so [verify] on a plain server  
4.7. the packet format changed between protocol copies: three shorts in one copy, an LpVec3 in the other [S11]. check the target version

## 5. explosions

5.1. explosion code adds to the entity's motion: setDeltaMovement(old + knockback vector). the vector is the direction scaled by (1 - distance/power) * exposure, then reduced by blast protection [S12]  
5.2. players that were hit are collected in a map of player to Vec3, and the explosion packet carries player motion x, y, z as floats [S12, S11]  
5.3. how the client applies that motion (add or set) is not confirmed [verify]  
5.4. wind charges and wind burst use explosion knockback resistance [S8]

## 6. what this means for a fake player [inference]

6.1. whatever simulates the second view's movement has to be the thing that receives Set Entity Velocity and explosion motion. if the fake ServerPlayer has no real client behind it, those packets go nowhere and the second view never moves  
6.2. the server side velocity of the fake player has to track the second view's real velocity. otherwise the "old velocity / 2" terms in 1.1 and the absolute packet in 4.3 use wrong numbers, which is the same class of bug as the dedicated server issue in 4.4  
6.3. when player A hits player B, the direction comes from A's server side yaw (1.5). keep each ServerPlayer's yaw synced with its view's camera yaw  
6.4. armor, attributes, and effects must exist on the fake ServerPlayer (for server math) and on whatever client side object the view uses (for display)  
6.5. the invulnerability window and the vehicle rule (3.3, 3.4) are server side state on the fake ServerPlayer, so they work as long as damage goes through the normal hurt path

## unresolved

- sprint attack charge threshold: 84.8% vs 90% [S8, S13]
- knockback behavior during invulnerability frames [S8]
- the exact push vector construction in LivingEntity.knockback [S9]
- how the client applies explosion player motion [S11, S12]

---

this is a research checklist, not a decompiled source dump. section 1 comes from vanilla code visible inside PaperMC patch diffs, so only the lines near Paper's changes were visible. confirm anything the mod depends on in the decompiled server for each target version.
