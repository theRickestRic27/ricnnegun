execute summon minecraft:marker run tag @s add rg_origin
execute at @e[tag=rg_target,limit=1] summon minecraft:marker run tag @s add rg_destination
execute store success score #moved_target rg_work as @e[tag=rg_target,limit=1] at @e[type=minecraft:marker,tag=rg_origin,limit=1] run teleport @s ~ ~ ~
scoreboard players set #moved_player rg_work 0
execute if score #moved_target rg_work matches 1 store success score #moved_player rg_work at @e[type=minecraft:marker,tag=rg_destination,limit=1] run teleport @s ~ ~ ~
execute if score #moved_target rg_work matches 1 if score #moved_player rg_work matches 0 as @e[tag=rg_target,limit=1] at @e[type=minecraft:marker,tag=rg_destination,limit=1] run teleport @s ~ ~ ~
execute if score #moved_player rg_work matches 1 run function rics_rinnegan_swap:effects
kill @e[type=minecraft:marker,tag=rg_origin,limit=1]
kill @e[type=minecraft:marker,tag=rg_destination,limit=1]
execute if score #moved_player rg_work matches 0 run playsound minecraft:entity.villager.no player @s ~ ~ ~ 1 1
execute if score #moved_player rg_work matches 0 run return run tellraw @s {"translate":"message.rics_rinnegan_swap.swap_failed","color":"red"}
execute unless entity @s[gamemode=creative] if items entity @s weapon.mainhand rics_rinnegan_swap:eye run item modify entity @s weapon.mainhand rics_rinnegan_swap:spend
execute unless entity @s[gamemode=creative] if items entity @s weapon.mainhand rics_rinnegan_swap:overpowered_eye run rics_rinnegan_swap wear
execute unless entity @s[gamemode=creative] if score #cost rg_work matches 1.. run function rics_rinnegan_swap:charge with storage rics_rinnegan_swap:cast
execute unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
