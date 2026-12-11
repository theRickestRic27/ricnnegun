# As the victim: the victim died.
tellraw @a[tag=rg_cur] {"text":"Swap cancelled: the other player died.","color":"red"}
execute as @e[tag=rg_cur,limit=1] unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
scoreboard players operation #p rg_work = @s rg_pair
function rics_rinnegan_swap:untag_pair
