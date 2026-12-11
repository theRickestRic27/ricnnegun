execute unless loaded ~ ~ ~ run return 0
scoreboard players set #hit rg_work 0
scoreboard players set #near rg_work 0
$execute positioned ~-0.875 ~-0.875 ~-0.875 store success score #near rg_work run tag @e[type=#$(types),tag=!rg_self,tag=!rg_pending,predicate=!rics_rinnegan_swap:spectator,dx=0,dy=0,dz=0] add rg_probe
execute if score #near rg_work matches 1 run function rics_rinnegan_swap:ray_hit
execute if score #hit rg_work matches 1 run return 1
execute unless block ~ ~ ~ #rics_rinnegan_swap:ray_passable run return 0
scoreboard players remove #steps rg_work 1
execute if score #steps rg_work matches 1.. positioned ^ ^ ^0.25 run return run function rics_rinnegan_swap:ray with storage rics_rinnegan_swap:cast
