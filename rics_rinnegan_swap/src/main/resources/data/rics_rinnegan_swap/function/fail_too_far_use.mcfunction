function rics_rinnegan_swap:hud_lock
data modify storage rics_rinnegan_swap:cast reason set value "message.rics_rinnegan_swap.reason.too_far"
function rics_rinnegan_swap:fail_chat with storage rics_rinnegan_swap:cast
