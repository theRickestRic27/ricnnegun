scoreboard players remove @a[scores={rg_held=1..}] rg_held 1

scoreboard players add #clock rg_work 1
execute if score #clock rg_work matches 5.. run function rics_rinnegan_swap:preview_tick
execute if entity @a[tag=rg_pending] run function rics_rinnegan_swap:pending_tick
