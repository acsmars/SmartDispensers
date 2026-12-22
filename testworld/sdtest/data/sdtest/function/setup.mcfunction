forceload add -44 -16 84 92
gamerule advance_time false
gamerule advance_weather false
gamerule spawn_mobs false
gamerule spawn_monsters false
gamerule spawn_patrols false
gamerule spawn_phantoms false
gamerule spawn_wandering_traders false
gamerule mob_griefing false
gamerule keep_inventory true
gamerule fire_spread_radius_around_player 0
time set noon
weather clear
tellraw @a {"text":"SmartDispensers test world set up. Now run /function sdtest:build","color":"green"}
