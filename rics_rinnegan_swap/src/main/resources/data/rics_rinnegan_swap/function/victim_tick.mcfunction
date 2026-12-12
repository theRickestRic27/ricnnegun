# As the player who will be swapped, at them.
scoreboard players operation #p rg_work = @s rg_pair
tag @e[type=minecraft:player,tag=rg_cur] remove rg_cur
execute as @e[type=minecraft:player,tag=rg_attacker] if score @s rg_pair = #p rg_work run tag @s add rg_cur
execute unless entity @e[type=minecraft:player,tag=rg_cur,limit=1] run return run function rics_rinnegan_swap:cancel_1
execute unless score @s rg_death = @s rg_dc run return run function rics_rinnegan_swap:cancel_2
execute as @e[type=minecraft:player,tag=rg_cur,limit=1] unless score @s rg_death = @s rg_dc run scoreboard players set #p rg_work -1
execute if score #p rg_work matches -1 run return run function rics_rinnegan_swap:cancel_1
execute if predicate rics_rinnegan_swap:sneaking if score @s rg_sneak matches 0 run return run function rics_rinnegan_swap:cancel_3
execute store success score @s rg_sneak if predicate rics_rinnegan_swap:sneaking
scoreboard players remove @s rg_pend 1
execute if score @s rg_pend matches ..0 run return run function rics_rinnegan_swap:finish
# Refresh the timer every tick so aim preview cannot leave a stale distance line on screen.
scoreboard players operation #sec rg_work = @s rg_pend
scoreboard players operation #sec rg_work /= #20 rg_work
execute store result score #minc rg_work run data get storage rics_rinnegan_swap:config min_cost
title @s actionbar [{"selector":"@e[tag=rg_cur,limit=1]","color":"light_purple"},{"text":" will swap places with you in ","color":"white"},{"score":{"name":"#sec","objective":"rg_work"},"color":"yellow"},{"text":" s. Crouch to cancel.","color":"white"}]
title @a[tag=rg_cur,limit=1] actionbar [{"text":"Swapping with ","color":"white"},{"selector":"@s","color":"light_purple"},{"text":" in ","color":"white"},{"score":{"name":"#sec","objective":"rg_work"},"color":"yellow"},{"text":" s. Crouch to cancel (-","color":"white"},{"score":{"name":"#minc","objective":"rg_work"},"color":"white"},{"text":" lv)","color":"white"}]
