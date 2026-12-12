execute unless entity @s[gamemode=creative] if score #player rg_work matches 0 if score #health rg_work > #max_health rg_work run return run function rics_rinnegan_swap:fail_health
execute unless entity @s[gamemode=creative] if score #balance rg_work < #cost rg_work run return run function rics_rinnegan_swap:fail_levels
# Aim distance must not cover a recent fail/cancel, or a pending swap timer.
execute if entity @s[tag=rg_pending] run return 0
execute if score @s rg_hudlock matches 1.. run return 0
title @s actionbar {"text":"","color":"white","extra":[{"selector":"@e[tag=rg_target,limit=1]"},{"text":" · "},{"score":{"name":"#blocks","objective":"rg_work"}},{"text":" blocks · "},{"score":{"name":"#cost","objective":"rg_work"}},{"text":" levels"}]}
execute if score #using rg_work matches 1 if score #player rg_work matches 0 run return run function rics_rinnegan_swap:swap
execute if score #using rg_work matches 1 run function rics_rinnegan_swap:player_start
