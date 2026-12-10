execute at @e[type=minecraft:marker,tag=rg_origin,limit=1] run function rics_rinnegan_swap:endpoint
execute at @e[type=minecraft:marker,tag=rg_destination,limit=1] run function rics_rinnegan_swap:endpoint
execute if items entity @s weapon.mainhand rics_rinnegan_swap:eye at @s run playsound minecraft:entity.ender_eye.death player @a[distance=..32] ~ ~ ~ 1 1
execute at @e[type=minecraft:marker,tag=rg_origin,limit=1] facing entity @e[type=minecraft:marker,tag=rg_destination,limit=1] feet run function rics_rinnegan_swap:beam
