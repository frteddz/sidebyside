# things the vanilla client keeps exactly one of

research notes for the sidebyside mod, scoped to 1.21 through 1.21.11. this file only lists what my sources confirm, so it is short on purpose. every claim carries a source tag like [S6], and sources.md says how much to trust each one. [inference] means my own reasoning. [verify] means open the decompiled code before relying on it.

## 1. confirmed single instance state

1.1. chunk storage: one ClientChunkCache per ClientLevel, with one view center and one radius [S6, S7]. see chunk_loading.md  
1.2. sound listener: SoundEngine has a single Listener field, and SoundManager.updateSource(Camera) takes one Camera [S6]. the javadoc shows names only, not behavior [verify]. [inference] sound for two views needs a choice: follow one player, or mix by distance to both  
1.3. fog: environments are registered once in FogRenderer#FOG_ENVIRONMENTS [S2], and AtmosphericFogEnvironment keeps a rainFogMultiplier field [S3]. see fog.md  
1.4. level render input: LevelRenderer.renderLevel takes one fog buffer slice, one fog color vector, and one foggy flag per call [S2]. [inference] calling it once per view is how fog stays per view

## 2. things vanilla already has that might help

2.1. a clientbound Set Camera packet exists in the protocol constants [S19]. it is the spectator style camera switch. how the client side stores the camera entity is not in my sources [verify]  
2.2. Synchronize Player Position makes the vanilla client reply with a confirm and a position packet [S11]. a fake player needs an equivalent reply or the server will keep resending corrections [inference] [verify]

## 3. not researched yet

these came up while researching but I have no validated source, so do not treat them as facts:

- sky color, clouds, and sun/moon rendering per camera
- weather rendering (rain, snow particles) per camera
- particle engine and which camera it culls against
- hud, crosshair, and hotbar state living on one LocalPlayer
- input handling and what the vanilla client does with multiple controllers
- ambient sounds and music that depend on the listener's position
- block and entity culling, which depends on the camera frustum
- how the game picks the entity it renders as first person (hands, held items)

---

this is a short list on purpose. extend it only with items that have a source tag.
