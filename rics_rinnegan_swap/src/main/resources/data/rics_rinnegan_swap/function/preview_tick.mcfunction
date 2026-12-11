scoreboard players set #clock rg_work 0
scoreboard players set #using rg_work 0
execute as @a[tag=rg_hud] unless items entity @s weapon.mainhand #rics_rinnegan_swap:eyes run function rics_rinnegan_swap:clear
execute as @a[gamemode=!spectator,tag=!rg_attacker] at @s if items entity @s weapon.mainhand #rics_rinnegan_swap:eyes run function rics_rinnegan_swap:cast
