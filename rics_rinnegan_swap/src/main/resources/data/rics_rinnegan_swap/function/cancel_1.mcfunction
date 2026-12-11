# As the victim: the other player left or died.
tellraw @s {"text":"Swap cancelled.","color":"gray"}
scoreboard players operation #p rg_work = @s rg_pair
function rics_rinnegan_swap:untag_pair
