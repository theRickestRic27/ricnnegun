scoreboard players set #clock rg_work 0
scoreboard players set #using rg_work 0
# Never clear or aim-overwrite a pending player-swap timer.
execute as @a[tag=rg_hud,tag=!rg_pending] unless items entity @s weapon.mainhand #rics_rinnegan_swap:eyes run function rics_rinnegan_swap:clear
execute as @a[gamemode=!spectator,tag=!rg_attacker,tag=!rg_pending] at @s if items entity @s weapon.mainhand #rics_rinnegan_swap:eyes run function rics_rinnegan_swap:cast
