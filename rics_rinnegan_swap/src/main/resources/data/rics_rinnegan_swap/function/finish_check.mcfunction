# As the player with the eye: can they still pay?
execute if entity @s[gamemode=creative] run return 0
execute unless items entity @s weapon.mainhand #rics_rinnegan_swap:eyes run return run scoreboard players set #fail rg_work 5
execute store result score #balance rg_work run experience query @s levels
execute if score #balance rg_work < @s rg_cost run scoreboard players set #fail rg_work 6
