execute store result storage rics_rinnegan_swap:cast range int 1 run scoreboard players get #range rg_work
execute store result storage rics_rinnegan_swap:cast scan int 1 run scoreboard players get #scan rg_work
data modify storage rics_rinnegan_swap:cast types set value "rics_rinnegan_swap:eligible_mobs"
execute if entity @s[gamemode=creative] run data modify storage rics_rinnegan_swap:cast types set value "rics_rinnegan_swap:creative_mobs"
execute if score #players rg_work matches 1 unless entity @s[gamemode=creative] run data modify storage rics_rinnegan_swap:cast types set value "rics_rinnegan_swap:eligible_mobs_players"
execute if score #players rg_work matches 1 if entity @s[gamemode=creative] run data modify storage rics_rinnegan_swap:cast types set value "rics_rinnegan_swap:creative_mobs_players"
function rics_rinnegan_swap:trace with storage rics_rinnegan_swap:cast
