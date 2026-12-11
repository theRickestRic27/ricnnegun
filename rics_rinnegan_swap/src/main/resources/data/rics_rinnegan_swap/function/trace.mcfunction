$execute unless entity @e[type=#$(types),tag=!rg_self,tag=!rg_pending,predicate=!rics_rinnegan_swap:spectator,distance=..$(scan),limit=1] run return 0
scoreboard players operation #steps rg_work = #scan rg_work
scoreboard players operation #steps rg_work *= #4 rg_work
scoreboard players add #steps rg_work 12
execute anchored eyes positioned ^ ^ ^ anchored feet run function rics_rinnegan_swap:ray with storage rics_rinnegan_swap:cast
$execute if entity @e[tag=rg_target,distance=..$(scan),limit=1] run function rics_rinnegan_swap:check_target with storage rics_rinnegan_swap:cast
tag @e[tag=rg_target] remove rg_target
