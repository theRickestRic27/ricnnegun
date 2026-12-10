scoreboard players set #near rg_work 0
$execute if entity @e[tag=rg_target,distance=..$(range),limit=1] run scoreboard players set #near rg_work 1
function rics_rinnegan_swap:distance
tag @s add rg_hud
scoreboard players set #shown rg_work 1
execute if score #near rg_work matches 0 run return run function rics_rinnegan_swap:too_far
scoreboard players set #cost rg_work 0
execute unless entity @s[gamemode=creative] run function rics_rinnegan_swap:survival_quote
function rics_rinnegan_swap:feedback
