scoreboard players set #player rg_work 0
execute as @e[tag=rg_target,type=minecraft:player,limit=1] run scoreboard players set #player rg_work 1
scoreboard players set #near rg_work 0
execute store result score #blocks rg_work run rics_rinnegan_swap blocks @e[tag=rg_target,limit=1]
execute if score #blocks rg_work <= #range rg_work run scoreboard players set #near rg_work 1
tag @s add rg_hud
scoreboard players set #shown rg_work 1
execute store result score #cost rg_work run rics_rinnegan_swap cost @e[tag=rg_target,limit=1]
execute store result storage rics_rinnegan_swap:cast cost int 1 run scoreboard players get #cost rg_work
execute as @e[tag=rg_target,limit=1] store result score #health rg_work run data get entity @s Health 200000
execute as @e[tag=rg_target,limit=1] store result score #max_health rg_work run attribute @s minecraft:max_health get 100000
execute store result score #balance rg_work run experience query @s levels
execute if entity @s[gamemode=creative] run scoreboard players set #balance rg_work 999999

# Boss check: Warden, Wither, Ender Dragon, Elder Guardian cannot be swapped in survival.
execute unless entity @s[gamemode=creative] if entity @e[tag=rg_target,type=#rics_rinnegan_swap:excluded_bosses,limit=1] run return run function rics_rinnegan_swap:fail_boss

function rics_rinnegan_swap:feedback
