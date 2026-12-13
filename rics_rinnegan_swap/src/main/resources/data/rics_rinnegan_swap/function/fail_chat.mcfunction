# As the holder: mirror a red failure reason to everyone's chat (Carpet bots have no visible action bar).
$tellraw @a [{"selector":"@s","color":"light_purple"},{"text":" · ","color":"gray"},{"translate":"$(reason)","color":"red"}]
