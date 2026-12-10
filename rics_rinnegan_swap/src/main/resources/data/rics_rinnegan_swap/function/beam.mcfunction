particle minecraft:portal ~ ~0.8 ~ 0.035 0.035 0.035 0.02 3 force @a[distance=..96]
execute unless entity @e[type=minecraft:marker,tag=rg_destination,distance=..0.75,limit=1] positioned ^ ^ ^0.75 run return run function rics_rinnegan_swap:beam
