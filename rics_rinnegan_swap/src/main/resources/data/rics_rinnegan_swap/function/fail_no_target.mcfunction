# Failed use with nothing in range: show on the action bar instead of chat.
title @s actionbar [{"translate":"message.rics_rinnegan_swap.reason.no_target","color":"red"}]
function rics_rinnegan_swap:hud_lock
playsound minecraft:entity.villager.no player @s ~ ~ ~ 1 1
