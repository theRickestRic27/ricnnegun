title @s actionbar {"text":"","color":"red","extra":[{"selector":"@e[tag=rg_target,limit=1]"},{"text":" · Too far, swap not possible (max "},{"score":{"name":"#range","objective":"rg_work"}},{"text":" blocks)"}]}
function rics_rinnegan_swap:hud_lock
execute if score #using rg_work matches 1 run data modify storage rics_rinnegan_swap:cast reason set value "Too far, swap not possible"
execute if score #using rg_work matches 1 run function rics_rinnegan_swap:fail_chat with storage rics_rinnegan_swap:cast
