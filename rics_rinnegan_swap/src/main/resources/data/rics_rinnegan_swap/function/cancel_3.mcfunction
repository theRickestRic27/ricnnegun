# As the victim: they crouched. Both see the same action bar line.
title @s actionbar [{"translate":"message.rics_rinnegan_swap.cancelled","color":"red","with":[{"translate":"message.rics_rinnegan_swap.cancel.by","color":"gray","with":[{"selector":"@s"}]}]}]
title @a[tag=rg_cur] actionbar [{"translate":"message.rics_rinnegan_swap.cancelled","color":"red","with":[{"translate":"message.rics_rinnegan_swap.cancel.by","color":"gray","with":[{"selector":"@s"}]}]}]
execute as @e[tag=rg_cur,limit=1] unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
scoreboard players operation #p rg_work = @s rg_pair
# Lock both while tags still exist.
function rics_rinnegan_swap:hud_lock
execute as @a[tag=rg_cur] run function rics_rinnegan_swap:hud_lock
function rics_rinnegan_swap:untag_pair
