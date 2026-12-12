title @s actionbar {"text":"","color":"red","extra":[{"selector":"@e[tag=rg_target,limit=1]"},{"text":" · "},{"score":{"name":"#blocks","objective":"rg_work"}},{"text":" blocks · "},{"score":{"name":"#cost","objective":"rg_work"}},{"text":" levels"},{"text":" · Insufficient levels (have "},{"score":{"name":"#balance","objective":"rg_work"}},{"text":")"}]}
function rics_rinnegan_swap:hud_lock
execute if score #using rg_work matches 1 run data modify storage rics_rinnegan_swap:cast reason set value "Insufficient levels"
execute if score #using rg_work matches 1 run function rics_rinnegan_swap:fail_chat with storage rics_rinnegan_swap:cast
