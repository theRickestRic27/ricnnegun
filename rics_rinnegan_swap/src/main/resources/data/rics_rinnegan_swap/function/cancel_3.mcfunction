# As the victim: they crouched.
tellraw @s {"text":"You cancelled the swap.","color":"gray"}
tellraw @a[tag=rg_cur] [{"selector":"@s","color":"light_purple"},{"text":" cancelled the swap by crouching.","color":"red"}]
execute as @e[tag=rg_cur,limit=1] unless entity @s[gamemode=creative] run rics_rinnegan_swap cooldown
scoreboard players operation #p rg_work = @s rg_pair
function rics_rinnegan_swap:untag_pair
