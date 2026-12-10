execute store result score #px rg_work run data get entity @s Pos[0] 1000
execute store result score #py rg_work run data get entity @s Pos[1] 1000
execute store result score #pz rg_work run data get entity @s Pos[2] 1000
execute as @e[tag=rg_target,limit=1] store result score #dx rg_work run data get entity @s Pos[0] 1000
execute as @e[tag=rg_target,limit=1] store result score #dy rg_work run data get entity @s Pos[1] 1000
execute as @e[tag=rg_target,limit=1] store result score #dz rg_work run data get entity @s Pos[2] 1000
scoreboard players operation #dx rg_work -= #px rg_work
scoreboard players operation #dy rg_work -= #py rg_work
scoreboard players operation #dz rg_work -= #pz rg_work
execute if score #dx rg_work matches ..-1 run scoreboard players operation #dx rg_work *= #-1 rg_work
execute if score #dy rg_work matches ..-1 run scoreboard players operation #dy rg_work *= #-1 rg_work
execute if score #dz rg_work matches ..-1 run scoreboard players operation #dz rg_work *= #-1 rg_work
scoreboard players operation #dx rg_work /= #100 rg_work
scoreboard players operation #dy rg_work /= #100 rg_work
scoreboard players operation #dz rg_work /= #100 rg_work
scoreboard players operation #x rg_work = #dx rg_work
scoreboard players operation #x rg_work += #dy rg_work
scoreboard players operation #x rg_work += #dz rg_work
scoreboard players operation #dx rg_work *= #dx rg_work
scoreboard players operation #dy rg_work *= #dy rg_work
scoreboard players operation #dz rg_work *= #dz rg_work
scoreboard players operation #n rg_work = #dx rg_work
scoreboard players operation #n rg_work += #dy rg_work
scoreboard players operation #n rg_work += #dz rg_work
execute if score #x rg_work matches 1.. run function rics_rinnegan_swap:sqrt
scoreboard players operation #blocks rg_work = #x rg_work
scoreboard players add #blocks rg_work 9
scoreboard players operation #blocks rg_work /= #10 rg_work
scoreboard players operation #limit rg_work = #range rg_work
scoreboard players operation #limit rg_work *= #10 rg_work
scoreboard players operation #levels rg_work = #max_cost rg_work
scoreboard players operation #levels rg_work *= #x rg_work
scoreboard players operation #levels rg_work /= #limit rg_work
execute if score #levels rg_work matches ..2 run scoreboard players set #levels rg_work 3
execute if score #levels rg_work > #max_cost rg_work run scoreboard players operation #levels rg_work = #max_cost rg_work
