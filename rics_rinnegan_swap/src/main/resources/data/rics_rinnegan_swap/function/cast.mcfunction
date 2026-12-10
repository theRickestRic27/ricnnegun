scoreboard players set #shown rg_work 0
execute store result score #range rg_work run data get storage rics_rinnegan_swap:config max_distance
execute store result score #scan rg_work run data get storage rics_rinnegan_swap:config scan_distance
execute store result score #max_cost rg_work run data get storage rics_rinnegan_swap:config max_cost
execute if score #range rg_work matches 1..256 if score #scan rg_work matches 1.. if score #max_cost rg_work matches 3.. run function rics_rinnegan_swap:scan
execute if score #shown rg_work matches 0 if entity @s[tag=rg_hud] run function rics_rinnegan_swap:clear
