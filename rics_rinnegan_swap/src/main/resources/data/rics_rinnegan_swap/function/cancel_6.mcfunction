# As the victim: the player with the eye has too few levels now.
title @s actionbar [{"text":"Swap cancelled: ","color":"red"},{"text":"the other player stopped.","color":"gray"}]
title @a[tag=rg_cur] actionbar [{"text":"Swap cancelled: ","color":"red"},{"text":"not enough levels.","color":"gray"}]
execute as @e[tag=rg_cur,limit=1] unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
scoreboard players operation #p rg_work = @s rg_pair
function rics_rinnegan_swap:untag_pair

function rics_rinnegan_swap:hud_lock
execute as @a[tag=rg_cur] run function rics_rinnegan_swap:hud_lock
