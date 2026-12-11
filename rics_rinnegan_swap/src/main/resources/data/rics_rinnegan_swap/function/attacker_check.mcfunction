# As a player who started a player swap: clean up when the target is no longer online.
scoreboard players operation #p rg_work = @s rg_pair
scoreboard players set #ok rg_work 0
execute as @a[tag=rg_victim] if score @s rg_pair = #p rg_work run scoreboard players set #ok rg_work 1
execute if score #ok rg_work matches 1 run return 0
tellraw @s {"text":"Swap cancelled: the other player left.","color":"red"}
execute unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
function rics_rinnegan_swap:untag_one
