execute store result storage rics_rinnegan_swap:cast range int 1 run scoreboard players get #range rg_work
execute store result storage rics_rinnegan_swap:cast scan int 1 run scoreboard players get #scan rg_work
# Always include players in the ray so a disabled player-swap can show the right reason.
data modify storage rics_rinnegan_swap:cast types set value "rics_rinnegan_swap:eligible_mobs_players"
execute if entity @s[gamemode=creative] run data modify storage rics_rinnegan_swap:cast types set value "rics_rinnegan_swap:creative_mobs_players"
function rics_rinnegan_swap:trace with storage rics_rinnegan_swap:cast
