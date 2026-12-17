<img src="src/main/resources/assets/rics_rinnegan_swap/icon.png" width="128" alt="Ric's Rinnegan Swap icon">

# Ric's Rinnegan Swap

> **DISCLAIMER!: VIBE-CODED.** This mod was written with AI coding assistants under the direction of theRickestRic27. It is tested as described in the test notes of this README and comes with no warranty (MIT License). Read the code before you trust it.

Swap places with the mob or player you are looking at, for experience levels. Version 1.0.0, Fabric, Minecraft Java 26.3, Java 25. Mod id `rics_rinnegan_swap`.

Install: put `rics-rinnegan-swap-1.0.0-fabric-26.3.jar`, **Ric's Common Lib** (`rics-common-lib-1.1.0-fabric-26.3.jar` or newer; hard depends `>=1.1.0`) and Fabric API in the `mods` folder of the client and of the world host (in singleplayer one folder is enough). Mod Menu is optional and gives you the config screen. Old saves from the earlier id `ricnnegun` are not migrated: old eyes become missing items.

## How to use

### Items

There are two items. Both are used with right-click while held in the main hand.

**Rinnegan Swap** stacks to 16 and one is used up by every successful swap. Craft it shapeless from an Eye of Ender, popped chorus fruit and an echo shard. The recipe gives 4. Lore: use item to swap places with mobs or players; cost XP levels based on distance.

![Recipe of the Rinnegan Swap](docs/images/eye-recipe.png)

**Rinnesharingan Swap** stacks to 1, has **64 durability** (each survival success costs 1; enchant with Unbreaking I/II/III on an anvil at 5/15/30 levels), no enchantment glint, red-to-purple texture with tomoes. It cannot be repaired in an anvil. Craft it shapeless from a Rinnegan Swap, a dragon egg, a nether star, a recovery compass and a lapis lazuli block. Lore: `Apply Unbreaking to Increase Uses`.

![Recipe of the Rinnesharingan Swap](docs/images/overpowered_eye-recipe.png)

### Aiming

Hold an eye and look at a mob or player. For mobs the action bar shows `Name · Nb · -N lv · Healthy|Hurt`. The name is white. Distance, cost and health each use **green** when that field would allow a survival swap and **red** when it would fail (too far, not enough levels, or a mob above half health). Player targets show only `Name · Nb · -N lv` (no health status and no trailing dot). Line of sight is required. The ray goes from your eyes and passes through air, water, lava, plants, flowers, torches, signs, rails, carpets, slabs, stairs, fences, walls, doors, trapdoors, glass panes, bars and beds. Full blocks, solid or transparent (such as stone, glass and leaves), block the swap. The mob can be hit anywhere on its body, including small mobs such as bats and silverfish.

### Range and cost

The range is a straight line, 100 blocks by default. Out of range the distance field is red; right-click fails with red `Too far, swap not possible` on the action bar and the villager no sound.

The cost is priced on the whole blocks the action bar shows: `cost = max(min cost, floor(max cost x blocks / max distance))`, never above the max cost. With the defaults (max distance 100, max cost 30, min cost 3), 100 blocks costs 30 levels, 50 blocks costs 15 and close mobs cost 3. A mob at 99.4 blocks is shown as 100 blocks and costs 30, because the action bar and the swap use the same calculation.

### Survival rules

The mob must be at or below half of its health, and you need enough levels. Health is checked first. The Ender Dragon, the Wither, the Warden and the Elder Guardian cannot be swapped in survival; aiming at one shows its name with a red `Boss` label (`Jefe` in Spanish). In creative mode the swap costs nothing, works on those bosses and keeps the item.

After a successful survival swap both items share a cooldown (default 5 seconds, 0 turns it off) with the grey overlay like an ender pearl. Using an eye during cooldown prints `<item> in cooldown` in chat. A failed swap costs nothing and starts no cooldown. Failed right-clicks play the villager no sound. Creative mode has no cooldown.

The swap plays enderman teleport sounds and portal particles at both ends, with a line of particles between you and the mob.

### Swapping with players

You can aim at another player and swap with them too. The player does not need low health. The boss rule and the half-health rule only apply to mobs. Spectators cannot be targeted, and neither can a player who is already part of a pending swap.

When you right-click on a player in survival mode, nothing happens at once:

1. The other player sees "<your name> will swap places with you in 3 s. Crouch to cancel." in the action bar, counting down every second. You see "Swapping with <name> in 3 s. Crouch to cancel (-N lv)" (N = minimum cost).
2. Both eyes are locked (grey overlay) while the swap is pending.
3. If the other player presses crouch (a new press after the message; holding crouch from before does not count), the swap is cancelled. You keep the item and the levels, both of you see an action bar line "Swap cancelled: <name> cancelled swap" (red label, grey reason) that stays briefly so aim distance cannot wipe it, and the normal cooldown starts.
4. You can also cancel by crouching yourself. That costs the minimum cost in levels (or all levels you have if you have fewer), starts the normal cooldown, and both of you see the same cancel line with your name.
5. If nobody cancels, the swap happens when the time is up. The countdown leaves the action bar as soon as the timer hits 0. Both of you are moved to where the other one is standing at that moment, so you can walk around while you wait. How far apart you are does not cancel the swap. The item and the levels are taken then, at the price quoted when you started, and the normal cooldown starts.

You only need a line of sight when you right-click. The swap also needs: both players still online, in the same dimension, you still holding an eye and still having the levels. If not, it is cancelled and nothing is taken (the normal cooldown still starts). Cancel lines always use the action bar: red "Swap cancelled:" and a grey reason. If either player dies, it is cancelled.

In creative mode the swap with a player is instant, free and without cooldown.

![The notice the other player sees](docs/images/player-swap-notice.png)

### Config screen

Open Mod Menu, pick Ric's Rinnegan Swap and click the config button. Set the maximum distance (1 to 256), the cost at the maximum distance (1 to 1000), the minimum cost (1 up to the max cost), the cooldown in seconds (0 to 600), the swap delay in seconds (0 to 60, 0 swaps players at once) and whether players can be swapped at all (On or Off). Labels use the same unit words (blocks, levels, seconds). The example line shows three samples with units on both sides (`25 bl = 7 lv`). Save writes the file, Defaults refills the fields and Cancel closes the screen.

![Config screen](docs/images/config-screen.png)

### Multiplayer

Install the mod on the client and on the host. In singleplayer Save applies at once. On a multiplayer world the screen shows "World settings: only operators can save." Only operators can save, the settings are written to the config file of the world host and sent to every player, and other players get a chat line if they try. Players who join get the current values. Without the mod on the client the items are missing from the game, so every player needs it. The player who gets swapped only needs the mod installed like everyone else, and needs no setting: the notice is an action bar line from the world. An operator can switch player swapping off in the config screen.

### Controls and commands

**Open config:** Keypad 1 by default (SDL scancode 89; Controls category Ric's Rinnegan Swap). Same screen as Mod Menu; the world does not pause. Rebind under Controls. An old GLFW binding (`key.keyboard.321`) is rewritten to Keypad 1 on first tick. The keybind comes from Ric's Common Lib; the mod also registers its own Mod Menu entry.

There are no player commands. The mod has internal commands used by its own functions (`/rics_rinnegan_swap cooldown`, `cooldown hold`, `blocks` and `cost`).

Carpet fake players: `/player <name> use` works for the eye (0.9.1). Aim the bot at the target first (`/player <name> look` / `turn`). Failed uses show on the action bar and play the villager no sound; health, too-far, levels, boss and no-target reasons no longer echo on chat.

## Config file

`config/rics_rinnegan_swap.json`, read at start, written by the config screen.

`max_distance`: default 100, 1 to 256. Range in blocks, in a straight line.

`max_cost`: default 30, 1 to 1000. Levels at the maximum distance.

`min_cost`: default 3, 1 up to `max_cost`. Lowest price of any swap.

`cooldown_seconds`: default 5, 0 to 600.

`player_swap_delay_seconds`: default 3, 0 to 60. How long the other player has to cancel a player swap. 0 swaps players at once.

`allow_player_swap`: default `true`. `false` still lets you look at players, but the action bar and chat say `player swap is disabled` instead of treating them as in range.

## Developer notes

Build with JDK 25: `.\gradlew.bat clean build`. The project pins Fabric Loom 1.19.7, Loader 0.20.1, Fabric API 0.169.0+26.3 and Gradle 9.8.2. It compiles against `releases/rics-common-lib-1.1.0-fabric-26.3.jar`. The jar is `build/libs/rics-rinnegan-swap-1.0.0-fabric-26.3.jar`. Released jars live in `releases/` and source zips in `releases/sources/` at the workspace root.

The mod is a hybrid. Java registers the items, the config, the commands and the packet. The game logic is datapack functions in `src/main/resources/data/rics_rinnegan_swap/function/`.

Distance and price have one implementation. `RinneganSwapConfig.blocks(distance)` rounds the straight-line distance up to whole blocks and `RinneganSwapConfig.cost(blocks, maxDistance, maxCost, minCost)` is the price. The datapack reads them through the two commands `/rics_rinnegan_swap blocks <entity>` and `/rics_rinnegan_swap cost <entity>` (`check_target`). The action bar, the range check and the swap price all use these values, and so do the examples on the config screen. The range check compares the shown blocks with the range, which is the same as comparing the straight-line distance with it. The old `distance` and `sqrt` functions are gone.

Aiming: `scan`, `trace`, `ray`, `ray_hit` and the tag `tags/block/ray_passable.json`. The ray advances from the eyes in quarter-block steps up to `scan_distance` (1.5 times the maximum distance). In each cell the mob test runs before the block test. The hit test intersects two unit probe boxes with the hitbox inflated by 0.125 block, so no hitbox crossed by the ray is missed.

Player swap: a player target is found by the same ray (the tags `eligible_mobs_players` and `creative_mobs_players` add `minecraft:player`; the holder is tagged `rg_self` so the ray ignores them, and players tagged `rg_pending` or matching `predicate/spectator` are skipped). `feedback` calls `player_start` instead of `swap` for a player target. `player_start` pairs the two players with an id (`rg_pair`), tags the holder `rg_attacker` and the target `rg_victim` (both `rg_pending`), stores the quoted price (`rg_cost`), the death counts (`rg_dc` against the `rg_death` deathCount objective) and the crouch state of both (`rg_sneak`), sets the countdown (`rg_pend`, ticks) and locks the eyes with `/rics_rinnegan_swap cooldown hold`. `tick` runs `pending_tick` only while somebody is tagged `rg_pending`. `victim_tick` cancels on a death, on a new crouch press (`predicate/sneaking`) or when the holder is gone, counts down, refreshes the action bar once per second and calls `finish` at 0. `finish` checks the same dimension, an eye in the main hand and enough levels (distance past the maximum does not cancel), then runs the normal `swap` as the holder with the stored price. Cancel paths (`cancel_1` to `cancel_6`, `cancel_attacker`, `cancel_attacker_orphan`) write every cancel line to the action bar as red "Swap cancelled:" plus a grey reason. `attacker_check` frees a holder whose target logged out, and cancels on a new crouch by the holder while charging `min_cost` from storage. Players keep tags and scores when they log out, so all of this cleans up on the next tick it can.

Cooldown: `swap` runs `/rics_rinnegan_swap cooldown` (permission level 2) after a survival swap. The Java handler adds the vanilla item cooldown for both item ids.

Config sync: `ConfigPacket` (id `rics_rinnegan_swap:config`) is registered through Ric's Common Lib `WorldConfigSync`. Operators Save, the world validates and saves, command storage `rics_rinnegan_swap:config` is updated (`max_distance`, `scan_distance`, `min_cost`, `player_delay` in ticks, `allow_players`), then every client is pushed. Joining players on a multiplayer world receive the current values. The client keeps them in memory only and reloads its own file when it leaves the world.

Legacy: carried amethyst shards marked with the old `rinnegun` custom data are converted into the new items every 20 ticks.

Scratch scores live in the objectives `rg_work` and `rg_held`, the pending swap in `rg_pair`, `rg_pend`, `rg_sneak`, `rg_cost`, `rg_dc` and `rg_death`, the cast in the storage `rics_rinnegan_swap:cast`. A cast must stay synchronous.

## Test notes

1.0.0: Ric declared 1.0.0 for the Modrinth release. No gameplay change from 0.13.1.

0.13.1: Rinnesharingan no longer repairable in an anvil; credits name Neevan’s datapack; line-of-sight note.

0.13.0: Spanish pilot (all es_* locales). Items, config screen, aim HUD and messages now use lang keys. Boss identification (Warden, Wither, Ender Dragon, Elder Guardian) with red `Boss` / `Jefe`; single white HUD dots; player targets hide health and trailing dot; health/too-far/levels failures are action-bar only; failed eye right-clicks play villager no sound; no-target on action bar; wrapped config formula; Mod Menu entrypoint; Unbreaking I/II/III anvil costs 5/15/30; lore wording. The Common Lib denied/saved chat lines stay English (lib sends them as literals).

0.12.0: colored aim HUD; cancel lines keep HUD lock; player-swap-disabled reason; `<item> in cooldown`; Rinnesharingan durability 64 + Unbreaking, new recipe, Center-red tomoe texture, no glint; lore shortened.

0.11.0: depends on Ric's Common Lib ≥1.1.0. Config uses DigitEditBox, ConfigActionRow and JsonConfigFile; first Common Lib floor for this code line is 1.1.0 (earlier 0.10.x worked from 0.1.0). Ricardo: singleplayer release tests 1–5 passed before this migrate.

0.10.2: pending swap timer and fail/cancel action bars take precedence over aim distance; lore via EyeItem tooltip.

0.10.1: item lore lang keys on both eyes. Summary splits singleplayer and multiplayer tests. Compiles against Common Lib 1.0.0.

0.10.0: first depended on Ric's Common Lib ≥0.1.0 for config keybind, Mod Menu factories, ConfigPanelLayout (autosize) and WorldConfigSync. Local Mod Menu class removed.

0.9.6: migrates a saved `key.keyboard.321` binding to Keypad 1 (SDL 89) so Controls shows Keypad 1, not the raw key name.

0.9.5: Credits for the Rinnegun datapack inspiration (author not found on public listings). Config key default fixed to SDL KP_1 = 89 (was wrong GLFW 321).

0.9.4: config screen opens from numpad 1 by default; same screen as Mod Menu; category Ric's Rinnegan Swap.

0.9.3: countdown action bar clears for both players as soon as the delay hits 0. Ricardo validated multiplayer with a Carpet bot (everything else worked).

0.9.2: mod icon restored to the larger pre-margin eye (Ricardo chose Restored).

0.9.1: Carpet `/player <bot> use` (once) used to start and stop item use in the same tick, so the `using_item` advancement never ran and bots could not cast. Eyes now trigger the cast from `Item.use` as well. Failed uses also print `<name> · <reason>` in chat for everyone (no target, too far, low health, not enough levels, cooldown), so a bot's failure is visible without its action bar.

0.9.0: Ricardo ticked every 0.8.0 Notebook step Complete (world was open when the status file was read, so trust Ricardo's word). Changes in that release: cancel lines on the action bar, no distance cancel at the end of the delay, holder crouch cancel costs min levels, config label and sample units.

0.8.0, earlier scripted run on port 25591 with two real hidden clients (some of that behaviour is superseded by 0.9.0): player targeting, countdown, successful swap, target crouch cancel, both moving during the delay, creative instant swap, `allow_players` 0. The old "too far cancels" and chat cancel lines are no longer the intended behaviour.

Config screen: opened with the five rows and the toggle, saved as an operator from the client with the toggle switched off: the world file got `allow_player_swap: false` and `player_swap_delay_seconds: 3`, the storage showed `allow_players` 0 and `player_delay` 60; saved again with the toggle On. Screenshot checked at 1920 x 1080 with GUI scale 4 (the whole panel fits) and cropped at GUI scale 2 for the picture above.

Performance (`tick query`, whole server, two players both holding an eye and the ray running every tick): 3.5 to 3.8 ms average (P50 2.7 to 3.3 ms, P99 8.3 to 9.5 ms). The mod's own cost is below the noise of this measurement. The pending swap work runs only while a swap is pending. Not measured: more than two players, the ray at the maximum distance in a busy world.

0.7.0 steps ticked Complete by Ricardo in the Mod Tests notebook: the cost formula at 99, 50 and 5 blocks, the minimum cost option and its limit, the config screen at GUI scale 3 and 4, a survival swap of 15 levels with the cooldown overlay, creative swaps. Earlier headless checks of the formula: the commands `blocks` and `cost` on the server with a marker as the source (defaults 30 / 100 / min 3): 5 blocks gives 3 levels, 25 gives 7, 33 gives 9, 50 gives 15, 99.4 gives 100 blocks and 30 levels, 100 gives 30.

Not tested in game by a person: swapping with a player (only by the scripted clients above), the legacy shard conversion.

## Credits

Inspired by Neevan’s datapack “Teleport (Switch Places)” (Minecraft 1.19), Planet Minecraft: https://www.planetminecraft.com/data-pack/teleport-switch-places/

This mod is not a copy of that pack: the registered items, recipes, textures and code here are original.

## License

MIT, see `LICENSE`. Copyright (c) 2026 theRickestRic27. Third-party assets and code: none. The textures and the icon are original. The icon is drawn by the workspace icon script from the item texture. Minecraft's own assets are not included. Inspiration credit: see Credits.
