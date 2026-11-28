# how chunks load in minecraft java, server side and client side

research notes for the sidebyside mod, scoped to 1.21 through 1.21.11. every claim carries a source tag like [S5], and sources.md says how much to trust each one. [inference] means my own reasoning, not something a source said. [verify] means open the decompiled code before relying on it.

## 1. server side: tickets decide everything

1.1. loading starts when a chunk receives a ticket, and every loaded chunk originates from a ticket. each ticket has a type, a load level, and ticks remaining [S5]  
1.2. a chunk can get levels from several tickets but only the lowest level matters [S5]  
1.3. levels run 22 to 44 in normal play, only 22 to 33 matter for loading, and levels above 44 unload instantly in vanilla [S5]  
1.4. load types: entity ticking (31 and below), block ticking (32, called lazy chunks), border (33), inaccessible (34 and above, world generation can still happen) [S5]  
1.5. propagation: a level spreads outward from the ticket chunk and goes up by 1 per chunk step until it hits 44 [S5]

## 2. ticket types

2.1. player spawn: made when a player (re)joins, at the spawn location. level 30, radius 3, load only. timeout 1 second but refreshed while the spawn area is prepared [S5]  
2.2. spawn search: made while a (re)spawn location is being decided. level 33, radius 0, load only, 1 tick timeout [S5]  
2.3. player loading: defines the area a player loads around themselves. level 31, no timeout, load only [S5]  
2.4. player simulation: defines where entities and block entities are updated, at a level matching the configured simulation distance. no timeout. it loads, simulates, and keeps the player's dimension active [S5]  
2.5. forced: from /forceload. level 31 per chunk, no timeout, persisted, loads and simulates, keeps the dimension active [S5]  
2.6. portal: made when any entity uses a nether portal, end portal, or end gateway. level 30, radius 3, 15 second timeout, persisted [S5]  
2.7. ender pearl: 2 second timeout, refreshed while the pearl exists. loads and simulates, not persisted but restored when the owner rejoins [S5]  
2.8. dragon: made by the ender dragon fight while any player can see its boss bar. level 24, radius 9, at chunk 0,0 in the end [S5]  
2.9. unknown: made when the game needs a chunk's data right now. 1 tick timeout, load only [S5]

## 3. distances

3.1. entity ticking square side: l = min(2s + 1, 63) where s is the simulation distance. singleplayer uses the options value, multiplayer uses simulation-distance from server.properties [S5]  
3.2. block entities, scheduled ticks, and chunk ticks (without mob spawning) run in a bigger square: l = min(2s + 3, 65) [S5]  
3.3. wiki example: simulation distance 5 with render distance 10 means entities move in an 11x11 chunk area around the player chunk [S5]  
3.4. render distance became a cylinder in 21w37a and simulation distance was added in 21w38a [S5]  
3.5. chunk ticks every game tick only for chunks whose centers are within 128 blocks of a player [S5]  
3.6. hostile mobs despawn instantly if they spawn more than 128 blocks from all players. passive mobs do not spawn naturally outside a 240 by 240 block area around a player [S5]  
3.7. each dimension has an idle timeout that counts up every tick and resets while a ticket keeps the dimension active (any player, forced chunks, active portals, ender pearls). at 300 ticks the dimension stops entity and block entity ticking, the dragon fight, and global entities like lightning [S5]

## 4. version changes inside 1.21 to 1.21.11

4.1. 1.21.6: ChunkMap#getUpdatingChunkIfPresent became public, and TicketStorage purgeStaleTickets now takes the ChunkMap [S2]  
4.2. 1.21.9 (25w31a): spawn chunks and the spawnChunkRadius gamerule were removed. a dimension counts as active with any player activity, forced chunks, active portals, or ender pearls in flight. in singleplayer the game makes sure the small area around the player is fully loaded before the player joins [S5]  
4.3. 1.21.11 (25w44a): chunks fade in instead of popping in, with the fade time set in video settings [S5]

## 5. client side: one cache with one center

5.1. the client's chunks live in net.minecraft.client.multiplayer.ClientChunkCache, one per ClientLevel [S6]  
5.2. its inner class Storage holds an AtomicReferenceArray<LevelChunk> named chunks, plus chunkRadius, viewRange, viewCenterX, viewCenterZ, and chunkCount. methods include getIndex, replace, inRange, getChunk [S6]  
5.3. ClientChunkCache exposes updateViewCenter(x, z), updateViewRadius(r), drop(x, z), and replaceWithPacketData [S6]  
5.4. packets that drive it: Set Center Chunk (set_chunk_cache_center) and Set Render Distance (set_chunk_cache_radius, value 2 to 32). the protocol page notes the render distance packet is sent by the integrated server when render distance changes [S11]. a Set Simulation Distance packet also exists [S19]  
5.5. storage range is max(2, viewRange) + 3, from a method named calculateStorageRange [S7]  
5.6. a chunk packet outside the storage range is ignored with the log line "Ignoring chunk since it's not in the view range", and chunks are dropped when the storage moves or shrinks [S7]  
5.7. getChunk has an inRange guard. outside the range it returns null, which callers turn into an empty air chunk [S7]  
5.8. proof the range can be widened: the mod ISeeYourChunks hooks the ClientChunkCache constructor and updateViewRadius so streamed far chunks are accepted instead of rejected. it needs both hooks because the radius normally arrives in the login packet before updateViewRadius would run [S7]

## 6. what this means for a second view [inference]

6.1. the server side is probably fine. a second ServerPlayer that is registered like a normal player should get its own player loading and simulation tickets, so chunks around it load and tick [verify: nobody in my sources tested a fake player]  
6.2. the client side is the bottleneck. both views read one ClientChunkCache with one center, so chunks near player B that sit outside player A's window are not stored or not readable (from 5.5 to 5.7)  
6.3. possible approaches, none tested:  
   - widen the storage radius to cover both players. cheap when the players are close, costs memory when they are far apart. this is what ISeeYourChunks does for a different goal  
   - move the center between views each frame. likely thrashes because chunks outside the range get dropped on every move  
   - give player B its own ClientChunkCache or ClientLevel fed by its own packets. most isolated, most work  
6.4. chunk packets reach a client through that player's own connection. a fake player needs those packets routed to whichever cache its view reads [verify]  
6.5. one shared render distance for both views keeps fog distance and storage range consistent  
6.6. server simulation distance is per player ticket, so two players far apart means two ticking areas, which costs more server time than one [inference from 2.4 and 3.1]

## 7. open in source before building on this

- ClientChunkCache.getChunk, replaceWithPacketData, and Storage.inRange (confirm 5.5 to 5.7 against Mojang code)  
- ClientPacketListener.handleSetChunkCacheCenter and handleSetChunkCacheRadius  
- ChunkMap and the player chunk tracking and sending classes (names from memory: ChunkTrackingView, PlayerChunkSender, search for them)  
- PlayerList and what it does when a ServerPlayer is added, to see which tickets a fake player gets

---

this is a research checklist, not a decompiled source dump. the wiki page was read from a mirror snapshot dated 2025-10-29. section 5 relies mostly on third party reimplementations and javadocs that show class structure only, so confirm it in Mojang code for each target version.
