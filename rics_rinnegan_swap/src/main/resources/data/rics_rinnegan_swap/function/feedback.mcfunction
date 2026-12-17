# Aim distance must not cover a recent fail/cancel, or a pending swap timer.
execute if entity @s[tag=rg_pending] run return 0
execute if score @s rg_hudlock matches 1.. run return 0

# Per-field colors: green = OK for a survival swap, red = that field would fail.
data modify storage rics_rinnegan_swap:cast dist_color set value "green"
execute if score #near rg_work matches 0 run data modify storage rics_rinnegan_swap:cast dist_color set value "red"

data modify storage rics_rinnegan_swap:cast cost_color set value "green"
execute if score #balance rg_work < #cost rg_work run data modify storage rics_rinnegan_swap:cast cost_color set value "red"

data modify storage rics_rinnegan_swap:cast health_key set value "hurt"
data modify storage rics_rinnegan_swap:cast health_color set value "green"
execute if score #health rg_work > #max_health rg_work run data modify storage rics_rinnegan_swap:cast health_key set value "healthy"
execute if score #health rg_work > #max_health rg_work run data modify storage rics_rinnegan_swap:cast health_color set value "red"
# Players and creative: health never blocks the swap.
execute if score #player rg_work matches 1 run data modify storage rics_rinnegan_swap:cast health_color set value "green"
execute if entity @s[gamemode=creative] run data modify storage rics_rinnegan_swap:cast cost_color set value "green"
execute if entity @s[gamemode=creative] run data modify storage rics_rinnegan_swap:cast health_color set value "green"

# Player swap disabled: show that instead of the normal aim line.
execute if score #player rg_work matches 1 if score #players rg_work matches 0 run return run function rics_rinnegan_swap:fail_players_disabled

execute if score #player rg_work matches 1 run function rics_rinnegan_swap:aim_line_player with storage rics_rinnegan_swap:cast
execute if score #player rg_work matches 0 run function rics_rinnegan_swap:aim_line with storage rics_rinnegan_swap:cast

execute if score #using rg_work matches 0 run return 0
execute if score #near rg_work matches 0 run return run function rics_rinnegan_swap:fail_too_far_use
execute unless entity @s[gamemode=creative] if score #player rg_work matches 0 if score #health rg_work > #max_health rg_work run return run function rics_rinnegan_swap:fail_health_use
execute unless entity @s[gamemode=creative] if score #balance rg_work < #cost rg_work run return run function rics_rinnegan_swap:fail_levels_use
execute if score #player rg_work matches 0 run return run function rics_rinnegan_swap:swap
function rics_rinnegan_swap:player_start
