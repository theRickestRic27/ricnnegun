<img src="src/main/resources/assets/rics_rinnegan_swap/icon.png" width="128" alt="Ric's Rinnegan Swap icon">

# Ric's Rinnegan Swap

> **Vibe coded.** This mod was written with AI coding assistants under the direction of theRickestRic27. It is tested as described in the test notes of this README and comes with no warranty (MIT License). Read the code before you trust it.

Swap places with the mob you are looking at, for experience levels. Version 0.7.0 (alpha), Fabric, Minecraft Java 26.3, Java 25. Mod id `rics_rinnegan_swap`.

Install: put `rics-rinnegan-swap-0.7.0-fabric-26.3.jar` and Fabric API in the `mods` folder of the client and of the world host (in singleplayer one folder is enough). Mod Menu is optional and gives you the config screen. Old saves from the earlier id `ricnnegun` are not migrated: old eyes become missing items.

## How to use

### Items

There are two items. Both are used with right-click while held in the main hand.

**Rinnegan Swap** stacks to 16 and one is used up by every successful swap. Craft it shapeless from an Eye of Ender, popped chorus fruit and an echo shard. The recipe gives 4.

![Recipe of the Rinnegan Swap](docs/images/eye-recipe.png)

**Rinnesharingan Swap** stacks to 1, has an enchantment glint and is never used up. Craft it shapeless from an Eye of Ender, popped chorus fruit, a recovery compass, two dragon eggs and two nether stars.

![Recipe of the Rinnesharingan Swap](docs/images/overpowered_eye-recipe.png)

### Aiming

Hold an eye and look at a mob. The action bar shows the mob's name, its straight-line distance in blocks (rounded up) and the cost in levels. The ray goes from your eyes. It passes through air, water, lava, plants, flowers, torches, signs, rails, carpets, slabs, stairs, fences, walls, doors, trapdoors, glass panes, bars and beds. Full blocks such as stone, glass and leaves block it. The mob can be hit anywhere on its body, including small mobs such as bats and silverfish.

### Range and cost

The range is a straight line, 100 blocks by default. A target up to 1.5 times the range shows a red "Too far, swap not possible" message and right-click does nothing.

The cost is priced on the whole blocks the action bar shows: `cost = max(min cost, floor(max cost x blocks / max distance))`, never above the max cost. With the defaults (max distance 100, max cost 30, min cost 3), 100 blocks costs 30 levels, 50 blocks costs 15 and close mobs cost 3. A mob at 99.4 blocks is shown as 100 blocks and costs 30, because the action bar and the swap use the same calculation.

### Survival rules

The mob must be at or below half of its health, and you need enough levels. Health is checked first. The Ender Dragon, the Wither and the Warden cannot be swapped in survival. In creative mode the swap costs nothing, works on those bosses and keeps the item.

After a successful survival swap both items share a cooldown (default 5 seconds, 0 turns it off) with the grey overlay like an ender pearl. A failed swap costs nothing and starts no cooldown. Creative mode has no cooldown.

The swap plays enderman teleport sounds and portal particles at both ends, with a line of particles between you and the mob.

### Config screen

Open Mod Menu, pick Ric's Rinnegan Swap and click the config button. Set the maximum distance (1 to 256), the cost at the maximum distance (1 to 1000), the minimum cost (1 up to the max cost) and the cooldown in seconds (0 to 600). The three example lines show the cost at 25, 50 and 100 percent of the distance with your values. Save writes the file, Defaults refills the fields and Cancel closes the screen.

![Config screen](docs/images/config-screen.png)

The picture was taken on a world with a minimum cost of 10.

### Multiplayer

Install the mod on the client and on the host. In singleplayer Save applies at once. On a multiplayer world the screen shows "World settings: only operators can save." Only operators can save, the settings are written to the config file of the world host and sent to every player, and other players get a chat line if they try. Players who join get the current values. Without the mod on the client the items are missing from the game, so every player needs it.

### Controls and commands

No key bindings. There are no player commands. The mod has three internal commands used by its own functions (`/rics_rinnegan_swap cooldown`, `blocks` and `cost`).

## Config file

`config/rics_rinnegan_swap.json`, read at start, written by the config screen.

`max_distance`: default 100, 1 to 256. Range in blocks, in a straight line.

`max_cost`: default 30, 1 to 1000. Levels at the maximum distance.

`min_cost`: default 3, 1 up to `max_cost`. Lowest price of any swap.

`cooldown_seconds`: default 5, 0 to 600.

## Developer notes

Build with JDK 25: `.\gradlew.bat clean build`. The project pins Fabric Loom 1.19.7, Loader 0.20.1, Fabric API 0.169.0+26.3 and Gradle 9.8.2. The jar is `build/libs/rics-rinnegan-swap-0.7.0-fabric-26.3.jar`. Released jars live in `releases/` and source zips in `releases/sources/` at the workspace root.

The mod is a hybrid. Java registers the items, the config, the commands and the packet. The game logic is datapack functions in `src/main/resources/data/rics_rinnegan_swap/function/`.

Distance and price have one implementation. `RinneganSwapConfig.blocks(distance)` rounds the straight-line distance up to whole blocks and `RinneganSwapConfig.cost(blocks, maxDistance, maxCost, minCost)` is the price. The datapack reads them through the two commands `/rics_rinnegan_swap blocks <entity>` and `/rics_rinnegan_swap cost <entity>` (`check_target`). The action bar, the range check and the swap price all use these values, and so do the examples on the config screen. The range check compares the shown blocks with the range, which is the same as comparing the straight-line distance with it. The old `distance` and `sqrt` functions are gone.

Aiming: `scan`, `trace`, `ray`, `ray_hit` and the tag `tags/block/ray_passable.json`. The ray advances from the eyes in quarter-block steps up to `scan_distance` (1.5 times the maximum distance). In each cell the mob test runs before the block test. The hit test intersects two unit probe boxes with the hitbox inflated by 0.125 block, so no hitbox crossed by the ray is missed.

Cooldown: `swap` runs `/rics_rinnegan_swap cooldown` (permission level 2) after a survival swap. The Java handler adds the vanilla item cooldown for both item ids.

Config sync: `ConfigPacket` (id `rics_rinnegan_swap:config`) is registered both ways. The server accepts it only from operators, validates it, saves the file, applies it to the command storage `rics_rinnegan_swap:config` (`max_distance`, `scan_distance`) and broadcasts it. Joining players receive the current values. The client keeps them in memory only and reloads its own file when it leaves the world.

Legacy: carried amethyst shards marked with the old `rinnegun` custom data are converted into the new items every 20 ticks.

Scratch scores live in the objectives `rg_work` and `rg_held`, the cast in the storage `rics_rinnegan_swap:cast`. A cast must stay synchronous.

## Test notes

0.7.0, headless dedicated server (dev run) on port 25591, one real hidden client:

Formula: the commands `blocks` and `cost` were run on the server with a marker as the source and markers at exact distances, with the defaults (30 / 100 / min 3): 5 blocks gives 5 blocks and 3 levels (the minimum applies), 25 gives 7, 33 gives 9, 50 gives 15, 99.4 gives 100 blocks and 30 levels, 100 gives 30. Earlier in the same release a minimum cost of 10 was also run and raised the low prices to 10. These are the same two commands the datapack uses for the action bar, the range check and the price. The too-far message was not re-run after this change.

Config sync, client and server: the config screen opened on the client and showed the world values after joining. A non-operator clicking Save got the chat line "only operators can change the settings" and the file did not change. After `op` the same Save wrote the file (minimum cost 3) and the command storage kept `max_distance` 100.

Performance (`tick query`, whole server, one player): 4.7 ms average (P99 9.3 ms) with the player standing without the item just after joining, 3.2 to 4.4 ms average (P99 5.1 to 7.0 ms) with the player holding the eye and the ray running every tick. The mod's own cost is below the noise of the measurement, so no separate number exists. Not measured: several players at once and the ray at the maximum distance in a loaded world.

Not tested in game: the action bar and the swap with a real hand, survival rules, the legacy shard conversion, two clients at once.

## License

MIT, see `LICENSE`. Copyright (c) 2026 theRickestRic27. Third-party assets and code: none. The textures and the icon are original. The icon is drawn by the workspace icon script from the item texture. Minecraft's own assets are not included.
