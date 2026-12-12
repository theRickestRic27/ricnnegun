title @s actionbar [{"selector":"@e[tag=rg_target,limit=1]","color":"white"},{"text":" · player swap is disabled","color":"red"}]
function rics_rinnegan_swap:hud_lock
execute if score #using rg_work matches 1 run data modify storage rics_rinnegan_swap:cast reason set value "player swap is disabled"
execute if score #using rg_work matches 1 run function rics_rinnegan_swap:fail_chat with storage rics_rinnegan_swap:cast
