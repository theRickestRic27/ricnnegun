title @s actionbar [{"translate":"message.rics_rinnegan_swap.fail.levels","color":"red","with":[{"selector":"@e[tag=rg_target,limit=1]"},{"score":{"name":"#blocks","objective":"rg_work"}},{"score":{"name":"#cost","objective":"rg_work"}},{"score":{"name":"#balance","objective":"rg_work"}}]}]
function rics_rinnegan_swap:hud_lock
execute if score #using rg_work matches 1 run data modify storage rics_rinnegan_swap:cast reason set value "message.rics_rinnegan_swap.reason.levels"
execute if score #using rg_work matches 1 run function rics_rinnegan_swap:fail_chat with storage rics_rinnegan_swap:cast
