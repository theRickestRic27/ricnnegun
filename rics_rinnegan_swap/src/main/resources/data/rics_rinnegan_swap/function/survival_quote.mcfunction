scoreboard players operation #cost rg_work = #levels rg_work
execute store result storage rics_rinnegan_swap:cast cost int 1 run scoreboard players get #cost rg_work
execute as @e[tag=rg_target,limit=1] store result score #health rg_work run data get entity @s Health 200000
execute as @e[tag=rg_target,limit=1] store result score #max_health rg_work run attribute @s minecraft:max_health get 100000
execute store result score #balance rg_work run experience query @s levels
