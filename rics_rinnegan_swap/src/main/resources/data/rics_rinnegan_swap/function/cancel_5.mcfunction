# As the victim: the player with the eye no longer holds one.
tellraw @s {"text":"Swap cancelled.","color":"gray"}
tellraw @a[tag=rg_cur] {"text":"Swap cancelled: hold an eye when the time runs out.","color":"red"}
execute as @e[tag=rg_cur,limit=1] unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
scoreboard players operation #p rg_work = @s rg_pair
function rics_rinnegan_swap:untag_pair
