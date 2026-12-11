# As the victim: too far apart or in another dimension when the swap was due.
tellraw @s {"text":"Swap cancelled: too far apart.","color":"gray"}
tellraw @a[tag=rg_cur] {"text":"Swap cancelled: too far apart.","color":"red"}
execute as @e[tag=rg_cur,limit=1] unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
scoreboard players operation #p rg_work = @s rg_pair
function rics_rinnegan_swap:untag_pair
