# As the victim, at them: the delay is over, do the swap if it is still valid.
scoreboard players set #fail rg_work 0
execute unless entity @e[type=minecraft:player,tag=rg_cur,distance=0..,limit=1] run scoreboard players set #fail rg_work 4
execute if score #fail rg_work matches 0 store result score #b rg_work run rics_rinnegan_swap blocks @e[type=minecraft:player,tag=rg_cur,limit=1]
execute if score #fail rg_work matches 0 store result score #range rg_work run data get storage rics_rinnegan_swap:config max_distance
execute if score #fail rg_work matches 0 if score #b rg_work > #range rg_work run scoreboard players set #fail rg_work 4
execute if score #fail rg_work matches 0 as @e[type=minecraft:player,tag=rg_cur,limit=1] run function rics_rinnegan_swap:finish_check
execute if score #fail rg_work matches 4 run return run function rics_rinnegan_swap:cancel_4
execute if score #fail rg_work matches 5 run return run function rics_rinnegan_swap:cancel_5
execute if score #fail rg_work matches 6 run return run function rics_rinnegan_swap:cancel_6
tag @s add rg_target
scoreboard players operation #p rg_work = @s rg_pair
execute as @e[type=minecraft:player,tag=rg_cur,limit=1] at @s run function rics_rinnegan_swap:swap_pending
tag @s remove rg_target
function rics_rinnegan_swap:untag_pair
