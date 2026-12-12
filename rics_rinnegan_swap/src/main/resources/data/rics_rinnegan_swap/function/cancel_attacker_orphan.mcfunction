# As the holder: the target left. No XP taken.
title @s actionbar [{"text":"Swap cancelled: ","color":"red"},{"text":"the other player left.","color":"gray"}]
execute unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
function rics_rinnegan_swap:untag_one

function rics_rinnegan_swap:hud_lock
