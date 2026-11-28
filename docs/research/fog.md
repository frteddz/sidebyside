# every type of fog in minecraft java, what triggers it, and how the game picks one

research notes for the sidebyside mod, scoped to 1.21 through 1.21.11. every claim carries a source tag like [S1], and sources.md says how much to trust each one. [inference] means my own reasoning, not something a source said. [verify] means open the decompiled code before relying on it.

## 1. the fog families

1.1. render distance fog: hides the edge of loaded chunks. sight distance equals the render distance and the shape is a cylinder [S1]  
1.2. environmental fog: ambient fog inside far away chunks, added in 1.21.6 (25w19a). it does not change with render distance and gets stronger in rain and thunderstorms [S1]  
1.3. special fog: water, lava, powder snow. these do not change with render distance [S1]  
1.4. mob effect fog: blindness and darkness [S1]  
1.5. dimension or boss fog: nether effect dimensions and the ender dragon boss event pull render distance fog in [S1]  
1.6. wither boss event: fog color gets darker and slightly redder [S1]  
1.7. void fog: removed in 14w34c, not present in 1.21 [S1]

## 2. triggers and numbers

### 2a. render distance fog

2a.1. color depends mainly on the biome the camera is in [S1]  
2a.2. color is also affected by time of day, the dimension effect, the sky color and render distance, the facing direction at sunrise or sunset (only if render distance is 4 or more), and weather [S1]  
2a.3. overworld effect: brightness follows day time. nether effect: not affected by day time. end effect: 15% of the biome fog color [S1]  
2a.4. smaller render distance pushes the fog color toward the sky color. at render distance 32 the sky color has no effect [S1]  
2a.5. shape history: made spherical in 21w10a, changed to a cylinder in 1.18.1 pre-release 1 [S1]  
2a.6. nether effect dimensions or an ender dragon boss event, with no blindness or darkness: sight distance is half the render distance, capped at 96 blocks, and the shape becomes a sphere [S1]  
2a.7. 1.21.11 (25w44a): nether fog no longer gets thicker at low render distances. it always matches how it looked at render distance 32 [S1]

### 2b. environmental fog

2b.1. added in 1.21.6 (25w19a) [S1]  
2b.2. the wiki says it renders in the overworld and marks that as needing verification [S1] [verify]  
2b.3. does not change with render distance [S1]  
2b.4. rain and thunder make it stronger. it gets weaker when the player has less sky light, so it fades when the player is not in the rain [S1]  
2b.5. 25w20a: rain and thunder fog slightly reduced, and significantly reduced when the player is under blocks [S1]  
2b.6. a mod dev reports the overworld version is linear from 0 to 1024 blocks and starts nearer in rain [S16]. third party, treat as a hint only [verify]

### 2c. water fog

2c.1. trigger: camera is in water [S1]  
2c.2. cylinder shaped, color depends on the biome of the camera [S1]  
2c.3. recedes with time spent underwater. since 18w08b water is fully fogged when entered and clears gradually [S1]  
2c.4. color blends over 5 seconds when the camera moves into another biome through water [S1]  
2c.5. swamp and mangrove swamp have thicker fog, controlled by the biome tag has_closer_water_fog [S1]  
2c.6. respiration and water breathing no longer affect water fog (since 18w08b) [S1]  
2c.7. spectator mode makes it far less intense (21w11a) but still present [S1]

### 2d. lava fog

2d.1. trigger: camera is in lava [S1]  
2d.2. sphere, color RGB(0.6, 0.1, 0.0), normal sight distance about 1 block [S1]  
2d.3. fire resistance raises sight distance to about 3 blocks [S1]  
2d.4. spectator mode reveals objects up to half the render distance [S1]

### 2e. powder snow fog

2e.1. trigger: camera is inside powder snow [S1]  
2e.2. sphere, color RGB(0.623, 0.734, 0.785), normal sight distance about 2 blocks [S1]  
2e.3. spectator mode reveals things within half the render distance [S1]

### 2f. blindness and darkness

2f.1. both set the fog color to pure black as a sphere. the live wiki page snippet also says they hide the sky and its objects [S1]  
2f.2. sight distance: blindness 5 blocks, darkness 15 blocks per the fog page [S1]. the darkness page says about 14 blocks [S14]. unresolved, see sources.md  
2f.3. blindness has priority over darkness [S1]  
2f.4. neither works if the camera is in lava or powder snow [S1]  
2f.5. blindness fog only fades out when the effect ends. darkness fog fades in and out [S1]  
2f.6. darkness has a "darkness pulsing" accessibility slider (java only). at 0% the screen no longer pulses but fog still limits sight [S14]

### 2g. modifiers

2g.1. height: when the world is not superflat and the camera is not in lava or powder snow, fog brightness scales with clamp((y - minY) * 0.03125, 0, 1), so color goes to black from minY+32 down to minY. the wiki writes this as power(clamp(...)) and does not give the exponent [S1] [verify]  
2g.2. night vision brightens the fog color if the camera is not in water and the entity has no darkness effect [S1]  
2g.3. wither boss event darkens and reddens the color [S1]

## 3. things fog does not affect

3.1. world border (own draw distance algorithm) [S1]  
3.2. chunk border lines (their core shader ignores fog) [S1]  
3.3. charged creeper armor and wither anti projectile armor [S1]  
3.4. beacon and end gateway beams use an older spherical fog boundary [S1]  
3.5. since 25w20a fog is applied to 3d hud elements such as first person hands and held items [S1]

## 4. version timeline inside 1.21 to 1.21.11

4.1. 1.21.6 (25w19a): environmental fog added, fog code reworked into environments (see section 5) [S1, S2]  
4.2. 1.21.6 (25w20a): fog applied to first person hands and items, rain fog reduced [S1]  
4.3. 1.21.11 (25w44a): nether fog thickness no longer depends on render distance [S1]  
4.4. 26.1 rewrote FogRenderer again. only matters if the mod ports past 1.21.11 [S4]

## 5. how the code is laid out (for hooking)

5.1. 1.21 through 1.21.5: class net.minecraft.client.renderer.FogRenderer with a setupFog taking a Camera and a FogMode. blindness and darkness come from a list of MobEffectFogFunction (field MOB_EFFECT_FOG) [S3]  
5.2. 1.21.3 to 1.21.5: setupFog returns a FogParameters record [S3]. 1.21.6 removed that record [S2]  
5.3. 1.21.6 through 1.21.11: new package net.minecraft.client.renderer.fog with FogRenderer (AutoCloseable), FogData, and one FogEnvironment per case under .fog.environment [S2]  
5.4. environment classes: AirBasedFogEnvironment, AtmosphericFogEnvironment, BlindnessFogEnvironment, DarknessFogEnvironment, DimensionOrBossFogEnvironment, LavaFogEnvironment, MobEffectFogEnvironment, PowderedSnowFogEnvironment, WaterFogEnvironment [S2, S3]. the primer misspells two of these, the mappings history uses BlindnessFogEnvironment [S3]  
5.5. FogType gained DIMENSION_OR_BOSS and ATMOSPHERIC in 1.21.6 [S2]  
5.6. selection rules [S2]:  
   - all environments live in FogRenderer#FOG_ENVIRONMENTS  
   - which ones apply is decided by isApplicable and list order  
   - for the actual fog setup the first applicable environment is used  
   - for color and darkness the last environment in the list whose providesColor or modifiesDarkness returns true is used  
   - onNotApplicable is called on environments that do not apply  
5.7. FogEnvironment.setupFog signature: 1.21.6 to 1.21.10 takes (FogData, Entity, BlockPos, ClientLevel, float, DeltaTracker). 1.21.11 takes (FogData, Camera, ClientLevel, float, DeltaTracker) [S3]. a mod dev confirms the Entity to Camera change and says 1.21.8 and 1.21.10 carry an extra boolean in FogRenderer.setupFog [S4]  
5.8. fog values reach shaders through a GpuBufferSlice. LevelRenderer.renderLevel takes that slice, a fog color vector, and a boolean for whether the position is foggy (1.21.6) [S2]  
5.9. 26.1: setupFog returns the FogData and the color is written into a Vector4f out parameter [S4]

## 6. what this means for a second view [inference]

6.1. fog is computed from a camera and a client level at render time (1.21.11 passes both into setupFog), so each view probably needs its own fog pass with its own camera. sharing one FogData would give both halves the first player's water or lava fog  
6.2. blindness and darkness are read from the entity (1.21.6 to 1.21.10) or from the camera's entity (1.21.11). the fake player needs its own client side effect list or it will never be blind [verify]  
6.3. AtmosphericFogEnvironment has a rainFogMultiplier field [S3], so rain fog smoothing is shared state between views unless the environment is duplicated or swapped per view [verify]  
6.4. where the "water fog recedes over time" timer and the 5 second biome blend live is not confirmed by any source I found [verify]  
6.5. first person hands go through fog since 25w20a [S1], so each view's hand render must use that view's fog data  
6.6. spectator mode changes lava, water, and powder snow fog [S1]. if the fake player's game mode differs from the host's, fog should differ too

## unresolved

- darkness sight distance: 15 blocks on the fog page, about 14 on the darkness page [S1, S14]
- the exponent in the height modifier formula [S1]
- whether environmental fog is overworld only [S1]
- exact FogRenderer.setupFog signatures for 1.21 through 1.21.5, because the mappings history page was only partly readable [S3]

---

this is a research checklist, not a decompiled source dump. the wiki pages were read from a mirror snapshot dated 2025-10-29 and cross checked against search snippets of the live pages. numbers can drift between versions, so confirm anything the mod depends on in the decompiled client for each target version.
