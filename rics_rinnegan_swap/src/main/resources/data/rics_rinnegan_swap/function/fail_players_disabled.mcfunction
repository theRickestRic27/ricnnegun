title @s actionbar [{"translate":"message.rics_rinnegan_swap.fail.players_disabled","color":"red","with":[{"selector":"@e[tag=rg_target,limit=1]","color":"white"}]}]
function rics_rinnegan_swap:hud_lock
execute if score #using rg_work matches 1 run data modify storage rics_rinnegan_swap:cast reason set value "message.rics_rinnegan_swap.reason.players_disabled"
execute if score #using rg_work matches 1 run playsound minecraft:entity.villager.no player @s ~ ~ ~ 1 1
execute if score #using rg_work matches 1 run function rics_rinnegan_swap:fail_chat with storage rics_rinnegan_swap:cast
