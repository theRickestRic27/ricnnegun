# Boss detected (Warden, Wither, Ender Dragon, Elder Guardian) — show entity name and red boss label.
title @s actionbar [{"selector":"@e[tag=rg_target,limit=1]","color":"white"},{"text":" · ","color":"white"},{"translate":"message.rics_rinnegan_swap.aim.boss","color":"red"}]
execute if score #using rg_work matches 1 run playsound minecraft:entity.villager.no player @s ~ ~ ~ 1 1
