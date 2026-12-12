# As the victim, at them: the delay is over, do the swap if it is still valid.
# Distance past max_distance does not cancel; only a different dimension does.
title @s actionbar {"text":""}
title @a[tag=rg_cur,limit=1] actionbar {"text":""}
scoreboard players set #fail rg_work 0
execute unless entity @e[type=minecraft:player,tag=rg_cur,distance=0..,limit=1] run scoreboard players set #fail rg_work 4
execute if score #fail rg_work matches 0 as @e[type=minecraft:player,tag=rg_cur,limit=1] run function rics_rinnegan_swap:finish_check
execute if score #fail rg_work matches 4 run return run function rics_rinnegan_swap:cancel_4
execute if score #fail rg_work matches 5 run return run function rics_rinnegan_swap:cancel_5
execute if score #fail rg_work matches 6 run return run function rics_rinnegan_swap:cancel_6
tag @s add rg_target
scoreboard players operation #p rg_work = @s rg_pair
execute as @e[type=minecraft:player,tag=rg_cur,limit=1] at @s run function rics_rinnegan_swap:swap_pending
tag @s remove rg_target
function rics_rinnegan_swap:untag_pair
