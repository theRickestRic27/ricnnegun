# As the player holding the eye, at them. The target player carries rg_target; #cost is the price quoted for this moment.
execute store result score #delay rg_work run data get storage rics_rinnegan_swap:config player_delay
execute if entity @s[gamemode=creative] run return run function rics_rinnegan_swap:swap
execute if score #delay rg_work matches 0 run return run function rics_rinnegan_swap:swap
scoreboard players add #pairs rg_work 1
scoreboard players operation @s rg_pair = #pairs rg_work
scoreboard players operation @s rg_cost = #cost rg_work
scoreboard players operation @s rg_dc = @s rg_death
execute store success score @s rg_sneak if predicate rics_rinnegan_swap:sneaking
tag @s add rg_attacker
tag @s add rg_pending
scoreboard players operation @e[tag=rg_target,limit=1] rg_pair = #pairs rg_work
scoreboard players operation @e[tag=rg_target,limit=1] rg_pend = #delay rg_work
scoreboard players operation @e[tag=rg_target,limit=1] rg_dc = @e[tag=rg_target,limit=1] rg_death
execute as @e[tag=rg_target,limit=1] store success score @s rg_sneak if predicate rics_rinnegan_swap:sneaking
tag @e[tag=rg_target,limit=1] add rg_victim
tag @e[tag=rg_target,limit=1] add rg_pending
rics_rinnegan_swap cooldown hold
scoreboard players operation #sec rg_work = #delay rg_work
scoreboard players operation #sec rg_work /= #20 rg_work
execute store result score #minc rg_work run data get storage rics_rinnegan_swap:config min_cost
title @a[tag=rg_target,limit=1] actionbar [{"selector":"@s","color":"light_purple"},{"text":" will swap places with you in ","color":"white"},{"score":{"name":"#sec","objective":"rg_work"},"color":"yellow"},{"text":" s. Crouch to cancel.","color":"white"}]
title @s actionbar [{"text":"Swapping with ","color":"white"},{"selector":"@e[tag=rg_target,limit=1]","color":"light_purple"},{"text":" in ","color":"white"},{"score":{"name":"#sec","objective":"rg_work"},"color":"yellow"},{"text":" s. Crouch to cancel (-","color":"white"},{"score":{"name":"#minc","objective":"rg_work"},"color":"white"},{"text":" lv)","color":"white"}]
