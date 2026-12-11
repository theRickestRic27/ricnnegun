# As the victim: the victim died. Tell the holder.
title @a[tag=rg_cur] actionbar [{"text":"Swap cancelled: ","color":"red"},{"text":"the other player died.","color":"gray"}]
execute as @e[tag=rg_cur,limit=1] unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
scoreboard players operation #p rg_work = @s rg_pair
function rics_rinnegan_swap:untag_pair
