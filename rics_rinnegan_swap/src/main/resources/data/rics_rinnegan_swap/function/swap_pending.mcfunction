# As the player with the eye, at them; the swapped player carries rg_target. Price was quoted when the swap began.
scoreboard players operation #cost rg_work = @s rg_cost
execute store result storage rics_rinnegan_swap:cast cost int 1 run scoreboard players get #cost rg_work
function rics_rinnegan_swap:swap
