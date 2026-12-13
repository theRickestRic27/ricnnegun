# As the victim: the other player is in another dimension when the swap was due.
title @s actionbar [{"translate":"message.rics_rinnegan_swap.cancelled","color":"red","with":[{"translate":"message.rics_rinnegan_swap.cancel.other_dimension","color":"gray"}]}]
title @a[tag=rg_cur] actionbar [{"translate":"message.rics_rinnegan_swap.cancelled","color":"red","with":[{"translate":"message.rics_rinnegan_swap.cancel.other_dimension","color":"gray"}]}]
execute as @e[tag=rg_cur,limit=1] unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
scoreboard players operation #p rg_work = @s rg_pair
function rics_rinnegan_swap:hud_lock
execute as @a[tag=rg_cur] run function rics_rinnegan_swap:hud_lock
function rics_rinnegan_swap:untag_pair
