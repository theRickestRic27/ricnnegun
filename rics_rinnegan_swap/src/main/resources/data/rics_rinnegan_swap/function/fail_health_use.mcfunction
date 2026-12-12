function rics_rinnegan_swap:hud_lock
data modify storage rics_rinnegan_swap:cast reason set value "Health must be 50% or lower"
function rics_rinnegan_swap:fail_chat with storage rics_rinnegan_swap:cast
