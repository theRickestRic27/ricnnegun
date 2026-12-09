# Ricnnegun 1.1.0 developer handoff

Ricnnegun is a Fabric mod for Minecraft Java 26.3. Two registered items let a player exchange positions with a mob under the crosshair. The 1.1.0 JAR is the released baseline. This archive contains its editable resources, the reconstructed Java entry point, and a Gradle project for continued development.

## Release status and provenance

All files under `src/main/resources` were compared byte for byte with the released JAR. The original Java source was unavailable. `Ricnnegun.java` was reconstructed from disassembly of the release’s only class, including registration properties, event callbacks, and legacy migration branches. The build files were assembled for this handoff using the same tool versions as the other 26.3 Fabric project in the workspace. A fresh Java 25 build and a client/server playtest are still pending. The reference JAR’s SHA-256 is `eb1c9df5e5e54bde33bf680824d4b7858ff34098cea06b4aa97d5332c91d3c4e`.

## Build and install

1. Extract the ZIP and open the `ricnnegun` directory containing `settings.gradle`. Install a JDK 25 and point `JAVA_HOME` to it. The first build needs access to Gradle, Fabric and Mojang dependency repositories.
2. From PowerShell run `.\gradlew.bat clean build`. On Linux or macOS run `sh gradlew clean build`. The wrapper selects Gradle 9.8.2. The project pins Fabric Loom 1.19.7, Loader 0.20.1 and Fabric API 0.169.0+26.3.
3. Install `build/libs/ricnnegun-1.1.0-fabric-26.3.jar` on both client and server with Fabric API. Keep one Ricnnegun JAR per installation. Remove the legacy Rinnegun datapack and disable its resource pack. Restart both sides.
4. Search `@ricnnegun` in JEI for both eyes, or open Tools & Utilities in creative. To isolate registration from recipe or JEI issues, use `/give @s ricnnegun:eye 4` and `/give @s ricnnegun:overpowered_eye`.

## Player contract

| Item | Shapeless recipe | Survival behavior |
| --- | --- | --- |
| Standard red eye | Eye of Ender, popped chorus fruit, echo shard → 4 | Stacks to 16. A successful swap consumes one eye and the quoted XP. |
| Overpowered purple eye | Eye of Ender, popped chorus fruit, recovery compass, two dragon eggs, two nether stars → 1 | Stacks to one, has an enchantment glint, and spends only the quoted XP. |

Hold either eye in the main hand and aim at a mob. The action bar refreshes every five ticks with the mob’s name, distance rounded up to whole blocks, and XP price. Both eyes spend XP proportional to distance. Right-click swaps exact XYZ positions and recomputes eligibility. In survival the mob must be at 50% health or below, and the player needs sufficient XP points. Health takes priority when both checks fail. The standard eye also spends one item. The Ender Dragon, Wither and Warden are excluded in survival. In creative both eyes are reusable, cost 0 XP, and can swap with full-health mobs and bosses within range. Both modes use the same configured range and line-of-sight rules. The mob list is explicit, so new or modded types need tag entries. Existing eyes convert when carried in a player inventory. Chest contents convert after they enter a player inventory. Carried amethyst shards marked with legacy custom data convert every 20 ticks.

A successful exchange preserves exact XYZ endpoints. Enderman teleport sounds and portal bursts play at both ends, with a portal-particle line between them. The standard eye also plays its break sound in creative. A failed exchange should spend nothing.

## Design decisions and code locations

Paths below are relative to `src/main`. Game functions are under `resources/data/ricnnegun/function/`.

| Change | Start here | Reason or constraint |
| --- | --- | --- |
| Item identity, stack size, glint, migration | `java/dev/ricnnegun/Ricnnegun.java` | Registry IDs let JEI discover actual items. A long-use consumable component drives the vanilla using-item advancement. Every 20 ticks, carried amethyst shards marked with legacy custom data are converted. The reusable flag selects the purple eye. Counts and unrelated component overrides/custom data survive. Chest contents convert after entering a player inventory. |
| Art, translation, crafting | `resources/assets/ricnnegun/`, `resources/data/ricnnegun/recipe/` | Both textures are transparent 128×128 PNGs. Item definitions, models, translation keys and recipes use the registered item paths. |
| Input and overlay | `tick`, `preview_tick`, `use`, `cast`, `feedback`, `clear` | Preview and click share the same cast. Only an actual use sets the execution flag. A three-tick per-player hold guard suppresses repeats. The HUD tag tracks who needs the overlay cleared. |
| Range and visibility | `scan`, `trace`, `ray`, `resources/data/ricnnegun/tags/` | The ray advances from the eyes in quarter-block steps through the passable-block tag in loaded chunks. The final distance check uses entity positions. Both preview and swap use the same limit. |
| Pricing and XP | `check_target`, `survival_quote`, `quantity`, `price*`, `balance*`, `charge` | Binary search finds the minimum integer price whose radius covers the target. This implements distance-scaled pricing with radius thresholds truncated to 0.001 block. Balance uses levels plus current-level progress. At level 30 or higher, 1,000 available points suffice for every allowed price. |
| Teleport and effects | `swap`, `effects`, `endpoint`, `beam`, `resources/data/ricnnegun/item_modifier/spend.json` | Marker entities retain both starting positions. The mob moves first. If the player teleport fails, the function attempts to return the mob. Successful moves trigger effects and payment. The beam steps every 0.75 block. |

Runtime configuration persists in the world scoreboard. Use `/function ricnnegun:settings` to inspect it. Set range with `/scoreboard players set range rg_config 128` (1–256 blocks) and maximum price with `/scoreboard players set max_xp rg_config 160` (0–1,000 XP points). Those example values are the defaults. At default settings, a target exactly 64 blocks away costs 80 XP. Preserve the `rinnegun:settings` compatibility function and both registry IDs when shipping updates.

The cast shares scratch scores in `rg_work`, the `ricnnegun:cast` storage, and temporary target and marker tags. Keep each individual cast synchronous. If a future change schedules part of a cast for another tick, isolate that state per cast first.

## First verification pass

1. Build with the wrapper, launch a 26.3 dedicated server and client, then check startup and reload logs for registry, tag, recipe or function errors. Confirm both models, recipes and JEI listings. Test legacy conversion with an ordinary shard and both flagged variants.
2. At default settings, aim at a stationary eligible mob at 64 blocks with exactly 50% health. Check the 80-point quote, then try with 79 and 80 points. Compare exact post-swap coordinates, item counts and XP for each variant. Repeat above half health, exactly at maximum range, just outside range, and behind a solid wall. Look away and switch hands to check HUD clearing.
3. In creative, test both eyes against a full-health mob and an excluded survival boss. Verify 0 XP, unchanged stacks, two endpoint effects and the connecting beam. Check the additional break sound only on the standard eye.
4. Test simultaneous use by two players, continuous right-click, and the 256-block setting. Profile tick time with several players holding eyes before increasing the preview frequency. A full-length miss can visit over a thousand ray positions per scan.

Record the tested Loader, Fabric API, client/server logs and any reproduction coordinates before changing targeting math. The outstanding milestone is validating this source build against the released behavior in game.
