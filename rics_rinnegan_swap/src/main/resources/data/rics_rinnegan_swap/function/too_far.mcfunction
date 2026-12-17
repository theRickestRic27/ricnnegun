title @s actionbar [{"translate":"message.rics_rinnegan_swap.fail.too_far","color":"red","with":[{"selector":"@e[tag=rg_target,limit=1]"},{"score":{"name":"#range","objective":"rg_work"}}]}]
function rics_rinnegan_swap:hud_lock
execute if score #using rg_work matches 1 run playsound minecraft:entity.villager.no player @s ~ ~ ~ 1 1
