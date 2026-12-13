# As the holder: the target left. No XP taken.
title @s actionbar [{"translate":"message.rics_rinnegan_swap.cancelled","color":"red","with":[{"translate":"message.rics_rinnegan_swap.cancel.other_left","color":"gray"}]}]
execute unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
function rics_rinnegan_swap:hud_lock
function rics_rinnegan_swap:untag_one
