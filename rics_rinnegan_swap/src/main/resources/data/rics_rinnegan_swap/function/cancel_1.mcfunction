# As the victim: the other player left or died.
title @s actionbar [{"text":"Swap cancelled: ","color":"red"},{"text":"the other player left.","color":"gray"}]
scoreboard players operation #p rg_work = @s rg_pair
function rics_rinnegan_swap:hud_lock
execute as @a[tag=rg_cur] run function rics_rinnegan_swap:hud_lock
function rics_rinnegan_swap:untag_pair
