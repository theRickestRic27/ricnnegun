# Changelog

All notable changes to Ric's Rinnegan Swap are listed here. Versions follow the workspace release history.

## 1.0.0 (2026-12-17)

First stable release, declared by Ric for the Modrinth release. No gameplay change from 0.13.1.

## 0.13.1 (2026-12-17)

- Rinnesharingan Swap is no longer repairable in an anvil (Unbreaking via enchanted book still works at 5 / 15 / 30 levels).
- Credits name Neevan’s datapack “Teleport (Switch Places)” (Minecraft 1.19).
- README clarifies line of sight: full blocks, solid or transparent, block the swap.

## 0.13.0 (2026-12-17)

- Spanish translation covers all Minecraft 26.3 `es_*` locales (21 locale files) in addition to `en_us`; all item, lore, config, action bar and message text uses language keys.
- Aim HUD uses one white ` · ` separator between entity name, distance, cost and health. Player targets show name, distance and cost only (no health status or trailing dot).
- Boss identification: Warden, Wither, Ender Dragon and Elder Guardian show the entity name plus red `Boss` / `Jefe`; survival swap is blocked on bosses.
- Failure feedback: no-target, health, too-far and insufficient-levels reasons use the action bar only (no chat echo); failed eye right-clicks play the villager no sound (`minecraft:entity.villager.no`).
- Rinnesharingan Swap accepts Unbreaking I/II/III on an anvil in every game language; costs are 5 / 15 / 30 levels. Only Unbreaking is accepted.
- Config screen formula wraps inside the panel; config screen is also reachable through Mod Menu.
- Lore wording updated: `Cost XP Levels based on distance.` and `Apply Unbreaking to Increase Uses` (`Aplica Irrompibilidad para incrementar los usos.`).

## 0.12.0 (2026-12-13)

- Colored aim HUD; cancel lines keep HUD lock; player-swap-disabled reason; cooldown label.
- Rinnesharingan durability 64 with Unbreaking, new recipe, Center-red tomoe texture, no glint; lore shortened.

## 0.11.0 (2026-12-12)

- Depends on Ric's Common Lib >=1.1.0; config uses DigitEditBox, ConfigActionRow and JsonConfigFile.

## 0.10.2 (2026-12-12)

- Pending swap timer and fail/cancel action bars take precedence over aim distance; lore via EyeItem tooltip.

## 0.10.1 (2026-12-12)

- Item lore language keys on both eyes; release summary splits singleplayer and multiplayer tests.

## 0.10.0 (2026-12-12)

- First depends on Ric's Common Lib >=0.1.0 for config keybind, Mod Menu factories, ConfigPanelLayout and WorldConfigSync.

## 0.9.6 (2026-12-11)

- Saves a `key.keyboard.321` binding migration to Keypad 1 (SDL 89).

## 0.9.5 (2026-12-11)

- Credits for the Rinnegun datapack inspiration; config key default fixed to SDL KP_1 = 89.

## 0.9.4 (2026-12-11)

- Config screen opens from numpad 1 by default; same screen as Mod Menu.

## 0.9.3 (2026-12-11)

- Multiplayer validation with a Carpet bot; countdown action bar clears when delay reaches 0.

## 0.9.2 (2026-12-11)

- Mod icon restored to the larger pre-margin eye chosen by Ricardo.

## 0.9.1 (2026-12-11)

- Carpet `/player <bot> use` support via `Item.use`; failed uses show the reason in chat for bots.

## 0.9.0 (2026-12-11)

- Cancel lines on the action bar, no distance cancel at end of delay, holder crouch cancel costs min levels, config label and sample units.

## 0.8.0 (2026-12-10)

- Player targeting, countdown, successful swap, target crouch cancel, both players moving during delay, creative instant swap, allow-players config.

## 0.7.0 (2026-12-10)

- Cost formula at 99/50/5 blocks, minimum cost option and limit, config screen at GUI scale 3 and 4, survival swap cooldown overlay, creative swaps.

## 0.6.1 (2026-12-10)

- Reliable targeting ray, dark config panel, cooldown label fix.

## 0.6.0 (2026-12-10)

- Straight-line distance and cost, shared cooldown after a swap.

## 0.5.0 (2026-12-10)

- Renamed to `rics_rinnegan_swap`; items named Rinnegan Swap and Rinnesharingan Swap.

## 0.4.0 and earlier

- Initial Ricnnegun 1.1.0 Fabric mod files: aim at a mob, pay XP levels, swap positions.
