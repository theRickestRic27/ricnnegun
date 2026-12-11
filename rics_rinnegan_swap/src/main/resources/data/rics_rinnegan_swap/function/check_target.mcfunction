scoreboard players set #player rg_work 0
execute as @e[tag=rg_target,type=minecraft:player,limit=1] run scoreboard players set #player rg_work 1
scoreboard players set #near rg_work 0
execute store result score #blocks rg_work run rics_rinnegan_swap blocks @e[tag=rg_target,limit=1]
execute if score #blocks rg_work <= #range rg_work run scoreboard players set #near rg_work 1
tag @s add rg_hud
scoreboard players set #shown rg_work 1
execute if score #near rg_work matches 0 run return run function rics_rinnegan_swap:too_far
execute store result score #levels rg_work run rics_rinnegan_swap cost @e[tag=rg_target,limit=1]
scoreboard players set #cost rg_work 0
execute unless entity @s[gamemode=creative] run function rics_rinnegan_swap:survival_quote
function rics_rinnegan_swap:feedback
