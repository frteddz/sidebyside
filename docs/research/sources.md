# sources, how much to trust them, and what is still unproven

every [S#] tag in fog.md, chunk_loading.md, knockback.md, and single_instance_limits.md points to a row below. research was done on 2026-11-28.

## trust grades

- A: Mojang or official site
- B: community docs or wiki built from Mojang data, with bug tracker references or Mojang names
- C: third party reimplementations, mod issue threads, or gists that describe vanilla behavior. consistent hints, not proof
- D: forum posts and single snippets

## sources

| id | source | used for | grade | notes |
|----|--------|----------|-------|-------|
| S1 | minecraft.wiki Fog, via mirror https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Fog (snapshot of oldid 3240751, 2025-10-29). canonical page: https://minecraft.wiki/w/Fog | fog types, numbers, history | B | direct fetch of minecraft.wiki was blocked by bot detection. the live page was only seen as search snippets, which matched the mirror on blindness 5, darkness 15, 1.21.6 environmental fog, and the nether/dragon 96 block cap |
| S2 | NeoForged primer 1.21.5 to 1.21.6, https://docs.neoforged.net/primer/docs/1.21.6/ | fog rework, environment list, selection rules, renderLevel args, chunk class changes | B | uses official Mojang names, written by modders, licensed CC BY 4.0. misspells two class names |
| S3 | mappings.dev history pages for FogRenderer, FogEnvironment, BlindnessFogEnvironment, AtmosphericFogEnvironment (https://mappings.dev/history/e86e2cda6d.html, 9b8ad1f8e6.html, b958d5eb32.html, 12fd6a2e34.html) | method signatures and fields per version | B | auto generated mapping tables, partly garbled in the text I could read |
| S4 | labymod-addons/fogcustomizer PR 1 (https://github.com/labymod-addons/fogcustomizer/pull/1) and clear-water PR 2 (https://github.com/labymod-addons/clear-water/pull/2) | setupFog signature drift 1.21.6 to 26.2 | C | mod developers describing what changed between versions |
| S5 | minecraft.wiki Chunk, via mirror https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Chunk (oldid 3240677, 2025-10-29) | tickets, levels, distances, history | B | still shows an outdated image notice and a few unreferenced claims |
| S6 | javadocs: ClientChunkCache and Storage (https://mcstreetguy.github.io/ForgeJavaDocs/1.20-46.0.14/net/minecraft/client/multiplayer/ClientChunkCache.html, https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.21.x-neoforge/net/minecraft/client/multiplayer/ClientChunkCache.html), SoundManager and SoundEngine (https://mappings.dev/1.21/net/minecraft/client/sounds/SoundEngine.html) | class structure: fields, method names | B | proves names exist, says nothing about behavior |
| S7 | third party client reimplementations and a real mod: https://github.com/yuyu1815/Client/issues/3, https://github.com/ludovic111/horizon/pull/655, https://github.com/sunrise-org/sunrise/pull/4794, https://github.com/Lukarbonite/ISeeYourChunks | client chunk cache range rules, storage range formula, widening the radius | C | the Rust clients were audited against vanilla and agree with each other, but none is Mojang source. ISeeYourChunks is a real mod doing the widening |
| S8 | minecraft.wiki Knockback (mechanic), via mirror https://wiki.ronlab.site/content/minecraftwiki_en_all_maxi_2025-11/Knockback_(mechanic) | rules, resistance, history | B | |
| S9 | PaperMC patch of LivingEntity (https://github.com/PaperMC/Paper/blob/main/paper-server/patches/sources/net/minecraft/world/entity/LivingEntity.java.patch) and PR 7170 diff (https://github.com/PaperMC/Paper/pull/7170/files) | vanilla LivingEntity.knockback body | B | real vanilla code, but only the hunks near Paper's edits are visible |
| S10 | Mojira MC-252140 (https://bugs.mojang.com/browse/MC-252140), MC-252141, forge forums topic 100725 (https://forums.minecraftforge.net/topic/100725-player-velocities-being-weird), Spigot SPIGOT-7363 | hurtMarked flag, absolute velocity packet, server side gravity on players | B for Mojira, D for the forum and Spigot | MC-252140 and MC-252141 are bug reports, not specs |
| S11 | minecraft.wiki protocol wiki.vg merge (https://minecraft.wiki/w/Minecraft_Wiki:Projects/wiki.vg_merge/Protocol) and https://wiki.vg/Protocol | packet names and fields | B | the two copies disagree on the Set Entity Velocity format, so check your version |
| S12 | lntricate1 TNT gist (https://gist.github.com/lntricate1/e7a2c3f0e10eaa40ac932cab74619ea7) | explosion push code and hitPlayers map | C | Yarn names, version unknown |
| S13 | NeoForged docs: https://docs.neoforged.net/docs/items/interactions and https://docs.neoforged.net/docs/entities/attributes/ | attack call order, attribute ranges | B | |
| S14 | minecraft.wiki Darkness (search snippet, https://minecraft.wiki/w/Darkness) | darkness sight distance, darkness pulsing option | B | snippet only |
| S15 | minecraft.net Java Edition 26.2 article (https://www.minecraft.net/en-us/article/minecraft-java-edition-26-2) | confirms 26.x versions exist | A | only used for that fact |
| S16 | living-horizon PR 206 (https://github.com/MC-Skin-Creator/living-horizon/pull/206) | overworld environmental fog range hint | C | one mod developer's description |
| S17 | Paper API javadoc LivingEntity.knockback (https://jd.papermc.io/paper/26.1.2/org/bukkit/entity/LivingEntity.html) | knockback direction convention | B | API doc, not vanilla |
| S18 | horizon-rust issue 6110 and PR 6130 (https://github.com/horizon-rust/horizon/issues/6110, https://github.com/horizon-rust/horizon/pull/6130) | knockback function summary and attacker yaw | C | Rust reimplementation notes about vanilla |
| S19 | Go package constants list (https://pkg.go.dev/github.com/qrjhamron/feast/pkg/protocol/consts) | existence of Set Simulation Distance and Set Camera packets | D | names only |

## conflicts and gaps found

1. darkness sight distance: the fog page says 15 blocks [S1], the darkness page says about 14 [S14]  
2. sprint knockback charge threshold: 84.8% on the wiki [S8], 90% in the NeoForge interaction docs [S13]  
3. the wiki says knockback is negated during invulnerability frames except for a sword with the knockback enchantment [S8]. not checked in code  
4. the wiki marks "environmental fog is overworld only" as needing verification [S1]  
5. Set Entity Velocity is three shorts in one protocol copy and an LpVec3 in the other [S11]  
6. I could not open decompiled Mojang source in this session, so every "how the code works" claim is secondhand. the biggest weak spots are the client chunk cache rules (C grade) and the knockback push vector (excerpt only)  
7. the fog page and chunk page are mirror snapshots from 2025-10-29. the live pages may have newer edits  
8. minecraft versions now go past 1.21.11 (26.1, 26.2, 26.3 appear in sources). FogRenderer was rewritten in 26.1 [S4]. all notes target 1.21 to 1.21.11 only

## open these in decompiled source (Mojang mappings) to close the gaps

- net.minecraft.client.multiplayer.ClientChunkCache and its Storage class
- net.minecraft.client.multiplayer.ClientPacketListener (handleSetChunkCacheCenter, handleSetChunkCacheRadius, explosion and velocity handlers)
- net.minecraft.client.renderer.FogRenderer (1.21 to 1.21.5) and net.minecraft.client.renderer.fog.* (1.21.6 to 1.21.11)
- net.minecraft.world.entity.LivingEntity.knockback and Player.attack
- net.minecraft.server.level.ChunkMap, ServerPlayer, and PlayerList (what tickets a fake player gets)
- net.minecraft.client.sounds.SoundEngine.updateSource and the Listener class
