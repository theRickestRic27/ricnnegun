# Ric's Rinnegan Swap 0.5.0 developer handoff

Ric's Rinnegan Swap (mod id `rics_rinnegan_swap`, short name swap mod) is a Fabric mod for Minecraft Java 26.3. Two registered items let a player exchange positions with a mob under the crosshair. 0.5.0 is alpha and renames the mod (folder, mod id, namespace, package, items) to follow the workspace naming convention. Old saves are not migrated: items and command storage under `rics_rinnegan_swap:` no longer exist, so existing eyes become missing items. It sets the straight-line swap range back (cost scales with Manhattan distance and is capped), detects targets up to 1.5 times the maximum distance so the HUD can say a target is too far, and redraws both items as 16x16 rinnegan textures.

## Release status and provenance

All files under `src/main/resources` were compared byte for byte with the released JAR. The original Java source was unavailable. `RinneganSwap.java` was reconstructed from disassembly of the release’s only class, including registration properties, event callbacks, and legacy migration branches. The build files were assembled for this handoff using the same tool versions as the other 26.3 Fabric project in the workspace. A fresh Java 25 build and a client/server playtest are still pending. The reference JAR’s SHA-256 is `eb1c9df5e5e54bde33bf680824d4b7858ff34098cea06b4aa97d5332c91d3c4e`.

## Build and install

1. Extract the ZIP and open the `rics_rinnegan_swap` directory containing `settings.gradle`. Install a JDK 25 and point `JAVA_HOME` to it. The first build needs access to Gradle, Fabric and Mojang dependency repositories.
2. From PowerShell run `.\gradlew.bat clean build`. On Linux or macOS run `sh gradlew clean build`. The wrapper selects Gradle 9.8.2. The project pins Fabric Loom 1.19.7, Loader 0.20.1 and Fabric API 0.169.0+26.3.
3. Install `build/libs/rics-rinnegan-swap-0.5.0-fabric-26.3.jar` on both client and server with Fabric API. Keep one Rinnegan Swap JAR per installation. Remove the legacy Rinnegun datapack and disable its resource pack. Restart both sides.
4. Search JEI for `@rics_rinnegan_swap` or open Tools & Utilities in creative. To isolate registration from recipe or JEI issues, use `/give @s rics_rinnegan_swap:eye 4` and `/give @s rics_rinnegan_swap:overpowered_eye`.

## Player contract

| Item | Shapeless recipe | Survival behavior |
| --- | --- | --- |
| Rinnegan Swap (standard) | Eye of Ender, popped chorus fruit, echo shard → 4 | Purple rinnegan texture. Stacks to 16. A successful swap consumes one eye and the quoted levels. |
| Rinnesharingan Swap (overpowered) | Eye of Ender, popped chorus fruit, recovery compass, two dragon eggs, two nether stars → 1 | Purple rinnegan with a ring of nine tomoe. Stacks to one, has an enchantment glint, and spends only the quoted levels. |

Hold an eye in the main hand and look at any part of a mob's hitbox. The action bar refreshes every five ticks with the mob’s name, its Manhattan distance (|dx|+|dy|+|dz|) rounded up to whole blocks, and the level cost. The swap works up to the maximum distance, measured in a straight line (default 100 blocks). Targets between the maximum distance and 1.5 times that distance still show the name and a red "Too far, swap not possible" message, and nothing happens on right-click. The cost is the Manhattan distance divided by the maximum distance times the maximum cost (default 30 levels), rounded down, never below 3 levels and never above the maximum cost, so every cost lies in (2, max cost]. Right-click recomputes eligibility. Survival requires at most half maximum health and enough experience levels. Health takes priority when both checks fail. The Ender Dragon, Wither and Warden are excluded in survival. Creative allows those bosses, bypasses health and cost, and preserves either item. Both modes use the same range and line-of-sight rules. The mob list is explicit, so new or modded types need tag entries.

A successful exchange preserves exact XYZ endpoints. Enderman teleport sounds and portal bursts play at both ends, with a portal-particle line between them. The standard eye also plays its break sound in creative. A failed exchange should spend nothing.

## Design decisions and code locations

Paths below are relative to `src/main`. Game functions are under `resources/data/rics_rinnegan_swap/function/`.

| Change | Start here | Reason or constraint |
| --- | --- | --- |
| Item identity, stack size, glint, migration | `java/dev/rics/rinnegan_swap/RinneganSwap.java` | Registry IDs let JEI discover actual items. A long-use consumable component drives the vanilla using-item advancement. Every 20 ticks, carried amethyst shards marked with legacy custom data are converted. The reusable flag selects the purple eye. Counts and unrelated component overrides/custom data survive. Chest contents convert after entering a player inventory. |
| Art, translation, crafting | `resources/assets/rics_rinnegan_swap/`, `resources/data/rics_rinnegan_swap/recipe/`, `tools/make_textures.ps1` | Both textures are 16×16 PNGs generated by `tools/make_textures.ps1`. Item definitions, models, translation keys and recipes use the registered item paths. |
| Input and overlay | `tick`, `preview_tick`, `use`, `cast`, `feedback`, `clear` | Preview and click share the same cast. Only an actual use sets the execution flag. A three-tick per-player hold guard suppresses repeats. The HUD tag tracks who needs the overlay cleared. |
| Range and visibility | `scan`, `trace`, `ray`, `ray_hit`, `resources/data/rics_rinnegan_swap/tags/` | The ray advances from the eyes in quarter-block steps through the passable-block tag in loaded chunks. At each step an entity is hit when its hitbox, inflated by 0.125 block, contains the sample point. That is tested exactly by intersecting two unit probe boxes (one just below and one just above the point) with the hitbox. The inflation equals the worst-case gap between samples, so any hitbox crossed by the ray is detected, including thin or small mobs. The first entity along the ray wins. The final distance check uses entity positions. Both preview and swap use the same limit. |
| Config and pricing | `java/dev/rics/rinnegan_swap/RinneganSwapConfig.java`, `RinneganSwapConfigScreen.java`, `RinneganSwapModMenu.java`, functions `check_target`, `too_far`, `distance`, `survival_quote`, `charge` | The config lives in `config/rics_rinnegan_swap.json` (`max_distance` 1–256, `max_cost` 3–1000). It is read at mod init and at server start, then copied into the command storage `rics_rinnegan_swap:config` together with `scan_distance` (1.5 times the maximum distance, rounded up). `scan` and `trace` look for targets up to `scan_distance`. `check_target` compares the straight-line distance with `max_distance` and calls `too_far` when it is exceeded. `distance` sums the absolute axis differences in thousandths of a block and computes `max_cost * distance / max_distance` rounded down, clamped to 3 through `max_cost`. `charge` removes levels and keeps progress toward the next level. |
| Teleport and effects | `swap`, `effects`, `endpoint`, `beam`, `resources/data/rics_rinnegan_swap/item_modifier/spend.json` | Marker entities retain both starting positions. The mob moves first. If the player teleport fails, the function attempts to return the mob. Successful moves trigger effects and payment. The beam steps every 0.75 block. |

Configuration is no longer stored in scoreboards, and the old `ricnnegun:settings` and `rinnegun:settings` functions are gone. Open the Mod Menu entry for Ric's Rinnegan Swap to change the maximum distance and the cost at that distance. Saving writes the JSON file and, in singleplayer, applies it to the running world immediately. The screen runs on the client, so on a dedicated server edit `config/rics_rinnegan_swap.json` on the server and restart. Mod Menu is optional.

The cast shares scratch scores in `rg_work`, the `rics_rinnegan_swap:cast` storage, and temporary target and marker tags. Keep each individual cast synchronous. If a future change schedules part of a cast for another tick, isolate that state per cast first.

## First verification pass

1. Build with the wrapper, launch a 26.3 dedicated server and client, then check startup and reload logs for registry, tag, recipe or function errors. Confirm both models, recipes and JEI listings. Test legacy conversion with an ordinary shard and both flagged variants.
2. At default settings, aim at a stationary eligible mob at exactly 50% health at Manhattan distances of 5, 50, 70 and 100 blocks. Expect 3, 15, 21 and 30 levels. Aim at a mob 120 blocks away in a straight line and expect the red too-far message and no swap. Try with one level fewer than the quote. Compare exact post-swap coordinates, item counts and levels for each variant. Aim at the head, feet, and edge of small and tall mobs, including bats and silverfish. Repeat above half health and behind a solid wall. Look away and switch hands to check HUD clearing. Open Mod Menu, change both values, save, and confirm the quotes change without restarting.
3. In creative, test both eyes against a full-health mob and an excluded survival boss. Verify 0 levels, unchanged stacks, two endpoint effects and the connecting beam. Check the additional break sound only on the standard eye.
4. Test simultaneous use by two players, continuous right-click, and the 256-block setting. Profile tick time with several players holding eyes before increasing the preview frequency. A full-length miss can visit over a thousand ray positions per scan.

Record the tested Loader, Fabric API, client/server logs and any reproduction coordinates before changing targeting math. 0.5.0 builds with Java 25 and loads on a dedicated 26.3 server. The cost function and the too-far check were exercised there with marker and zombie entities (70 blocks Manhattan = 21 levels, 5 = 3, 100 = 30, a target 60 blocks away is in range and one 120 blocks away is too far). The config screen, the new textures and the targeting ray are not yet playtested on a client.

## Rename and test world

The mod id changed from `ricnnegun` to `rics_rinnegan_swap` in 0.5.0. The mod does not migrate old saves. The `Mod Tests` world `Mod Testing` was checked with the one-off script `test-env/migrate-world.py` (a dry run over every region, entities and poi chunk file, plus player data, advancements and stats). It found no `ricnnegun:` strings, so nothing was rewritten. Only the stale `data/ricnnegun/command_storage.dat`, the Fabric registry map and the mod list in `level.dat` still mention the old id. They are harmless and were left alone. The script is a one-off and is not part of the mod.
