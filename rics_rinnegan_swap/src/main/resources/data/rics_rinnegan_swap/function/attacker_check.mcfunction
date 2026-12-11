# As a player who started a player swap: orphan cleanup, then crouch-to-cancel (costs min levels).
scoreboard players operation #p rg_work = @s rg_pair
scoreboard players set #ok rg_work 0
execute as @a[tag=rg_victim] if score @s rg_pair = #p rg_work run scoreboard players set #ok rg_work 1
execute if score #ok rg_work matches 0 run return run function rics_rinnegan_swap:cancel_attacker_orphan
execute if predicate rics_rinnegan_swap:sneaking if score @s rg_sneak matches 0 run return run function rics_rinnegan_swap:cancel_attacker
execute store success score @s rg_sneak if predicate rics_rinnegan_swap:sneaking
