# Needs #p. Frees both players of the pair.
execute as @a[tag=rg_attacker] if score @s rg_pair = #p rg_work run function rics_rinnegan_swap:untag_one
execute as @a[tag=rg_victim] if score @s rg_pair = #p rg_work run function rics_rinnegan_swap:untag_one
