# Runs every tick while any player is part of a pending player swap.
execute as @a[tag=rg_victim] at @s run function rics_rinnegan_swap:victim_tick
execute as @a[tag=rg_attacker] run function rics_rinnegan_swap:attacker_check
