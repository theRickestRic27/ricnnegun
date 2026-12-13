# As the holder: they crouched to cancel. Costs the minimum levels (or all they have if less).
execute store result score #need rg_work run data get storage rics_rinnegan_swap:config min_cost
execute store result score #balance rg_work run experience query @s levels
execute if score #balance rg_work < #need rg_work run scoreboard players operation #need rg_work = #balance rg_work
execute store result storage rics_rinnegan_swap:cast cost int 1 run scoreboard players get #need rg_work
execute unless entity @s[gamemode=creative] if score #need rg_work matches 1.. run function rics_rinnegan_swap:charge with storage rics_rinnegan_swap:cast
execute unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
scoreboard players operation #p rg_work = @s rg_pair
tag @s add rg_cur
title @s actionbar [{"translate":"message.rics_rinnegan_swap.cancelled","color":"red","with":[{"translate":"message.rics_rinnegan_swap.cancel.by","color":"gray","with":[{"selector":"@s"}]}]}]
execute as @a[tag=rg_victim] if score @s rg_pair = #p rg_work run title @s actionbar [{"translate":"message.rics_rinnegan_swap.cancelled","color":"red","with":[{"translate":"message.rics_rinnegan_swap.cancel.by","color":"gray","with":[{"selector":"@a[tag=rg_cur,limit=1]"}]}]}]
# Lock HUD before clearing pending tags so aim preview cannot wipe the cancel line.
function rics_rinnegan_swap:hud_lock
execute as @a[tag=rg_victim] if score @s rg_pair = #p rg_work run function rics_rinnegan_swap:hud_lock
tag @s remove rg_cur
function rics_rinnegan_swap:untag_pair
