advancement revoke @s only rics_rinnegan_swap:right_click
execute unless items entity @s weapon.mainhand #rics_rinnegan_swap:eyes run return fail
execute if score @s rg_held matches 1.. run return run scoreboard players set @s rg_held 3
scoreboard players set @s rg_held 3
scoreboard players set #using rg_work 1
execute at @s run function rics_rinnegan_swap:cast
execute if score #shown rg_work matches 0 run data modify storage rics_rinnegan_swap:cast reason set value "message.rics_rinnegan_swap.reason.no_target"
execute if score #shown rg_work matches 0 run function rics_rinnegan_swap:fail_chat with storage rics_rinnegan_swap:cast
