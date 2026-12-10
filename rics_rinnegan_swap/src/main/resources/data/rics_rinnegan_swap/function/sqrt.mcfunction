# Integer square root of #n (tenths of a block squared) into #x, in tenths of a block.
# On entry #x holds the Manhattan distance (>= the true distance), a safe Newton start.
scoreboard players operation #t rg_work = #n rg_work
scoreboard players operation #t rg_work /= #x rg_work
scoreboard players operation #x rg_work += #t rg_work
scoreboard players operation #x rg_work /= #2 rg_work
scoreboard players operation #t rg_work = #n rg_work
scoreboard players operation #t rg_work /= #x rg_work
scoreboard players operation #x rg_work += #t rg_work
scoreboard players operation #x rg_work /= #2 rg_work
scoreboard players operation #t rg_work = #n rg_work
scoreboard players operation #t rg_work /= #x rg_work
scoreboard players operation #x rg_work += #t rg_work
scoreboard players operation #x rg_work /= #2 rg_work
scoreboard players operation #t rg_work = #n rg_work
scoreboard players operation #t rg_work /= #x rg_work
scoreboard players operation #x rg_work += #t rg_work
scoreboard players operation #x rg_work /= #2 rg_work
scoreboard players operation #t rg_work = #n rg_work
scoreboard players operation #t rg_work /= #x rg_work
scoreboard players operation #x rg_work += #t rg_work
scoreboard players operation #x rg_work /= #2 rg_work
scoreboard players operation #t rg_work = #x rg_work
scoreboard players operation #t rg_work *= #x rg_work
execute if score #t rg_work > #n rg_work run scoreboard players remove #x rg_work 1
