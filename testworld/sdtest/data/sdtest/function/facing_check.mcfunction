setblock -1 -59 76 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if block 0 -59 75 cobblestone run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS north place","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL north place","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation north_place sdr = #ok sd
setblock 4 -59 76 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if block 5 -59 75 air if data block 5 -60 76 Items[{id:"minecraft:cobblestone"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS north mine","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL north mine","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation north_mine sdr = #ok sd
setblock 9 -59 76 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if block 10 -59 75 air if data block 10 -60 76 Items[{id:"minecraft:water_bucket"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS north bucket","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL north bucket","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation north_bucket sdr = #ok sd
setblock 14 -59 76 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if entity @e[type=sheep,x=15,y=-59,z=75,dx=0,dy=1,dz=0,nbt={Sheared:1b}] if data block 15 -60 76 Items[{id:"minecraft:white_wool"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS north shear","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL north shear","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation north_shear sdr = #ok sd
setblock 19 -59 76 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
scoreboard players set #h sd 20
execute store result score #h sd run data get entity @e[type=zombie,x=20,y=-59,z=75,dx=0,dy=1,dz=0,limit=1] Health
execute if score #h sd matches ..19 run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS north attack","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL north attack","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation north_attack sdr = #ok sd
setblock 24 -59 76 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if block 25 -59 75 farmland run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS north till","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL north till","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation north_till sdr = #ok sd
setblock 0 -59 87 stone_button[face=wall,facing=north]
scoreboard players set #ok sd 0
execute if block 1 -59 88 cobblestone run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS east place","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL east place","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation east_place sdr = #ok sd
setblock 5 -59 87 stone_button[face=wall,facing=north]
scoreboard players set #ok sd 0
execute if block 6 -59 88 air if data block 5 -60 88 Items[{id:"minecraft:cobblestone"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS east mine","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL east mine","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation east_mine sdr = #ok sd
setblock 10 -59 87 stone_button[face=wall,facing=north]
scoreboard players set #ok sd 0
execute if block 11 -59 88 air if data block 10 -60 88 Items[{id:"minecraft:water_bucket"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS east bucket","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL east bucket","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation east_bucket sdr = #ok sd
setblock 15 -59 87 stone_button[face=wall,facing=north]
scoreboard players set #ok sd 0
execute if entity @e[type=sheep,x=16,y=-59,z=88,dx=0,dy=1,dz=0,nbt={Sheared:1b}] if data block 15 -60 88 Items[{id:"minecraft:white_wool"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS east shear","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL east shear","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation east_shear sdr = #ok sd
setblock 20 -59 87 stone_button[face=wall,facing=north]
scoreboard players set #ok sd 0
scoreboard players set #h sd 20
execute store result score #h sd run data get entity @e[type=zombie,x=21,y=-59,z=88,dx=0,dy=1,dz=0,limit=1] Health
execute if score #h sd matches ..19 run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS east attack","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL east attack","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation east_attack sdr = #ok sd
setblock 25 -59 87 stone_button[face=wall,facing=north]
scoreboard players set #ok sd 0
execute if block 26 -59 88 farmland run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS east till","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL east till","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation east_till sdr = #ok sd
setblock 0 -59 99 stone_button[face=wall,facing=north]
scoreboard players set #ok sd 0
execute if block -1 -59 100 cobblestone run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS west place","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL west place","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation west_place sdr = #ok sd
setblock 5 -59 99 stone_button[face=wall,facing=north]
scoreboard players set #ok sd 0
execute if block 4 -59 100 air if data block 5 -60 100 Items[{id:"minecraft:cobblestone"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS west mine","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL west mine","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation west_mine sdr = #ok sd
setblock 10 -59 99 stone_button[face=wall,facing=north]
scoreboard players set #ok sd 0
execute if block 9 -59 100 air if data block 10 -60 100 Items[{id:"minecraft:water_bucket"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS west bucket","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL west bucket","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation west_bucket sdr = #ok sd
setblock 15 -59 99 stone_button[face=wall,facing=north]
scoreboard players set #ok sd 0
execute if entity @e[type=sheep,x=14,y=-59,z=100,dx=0,dy=1,dz=0,nbt={Sheared:1b}] if data block 15 -60 100 Items[{id:"minecraft:white_wool"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS west shear","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL west shear","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation west_shear sdr = #ok sd
setblock 20 -59 99 stone_button[face=wall,facing=north]
scoreboard players set #ok sd 0
scoreboard players set #h sd 20
execute store result score #h sd run data get entity @e[type=zombie,x=19,y=-59,z=100,dx=0,dy=1,dz=0,limit=1] Health
execute if score #h sd matches ..19 run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS west attack","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL west attack","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation west_attack sdr = #ok sd
setblock 25 -59 99 stone_button[face=wall,facing=north]
scoreboard players set #ok sd 0
execute if block 24 -59 100 farmland run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS west till","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL west till","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation west_till sdr = #ok sd
setblock -1 -59 112 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if block 0 -58 112 cobblestone run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS up place","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL up place","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation up_place sdr = #ok sd
setblock 4 -59 112 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if block 5 -58 112 air if data block 5 -60 112 Items[{id:"minecraft:cobblestone"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS up mine","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL up mine","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation up_mine sdr = #ok sd
setblock 9 -59 112 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if block 10 -58 112 air if data block 10 -60 112 Items[{id:"minecraft:water_bucket"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS up bucket","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL up bucket","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation up_bucket sdr = #ok sd
setblock 14 -59 112 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if entity @e[type=sheep,x=15,y=-58,z=112,dx=0,dy=1,dz=0,nbt={Sheared:1b}] if data block 15 -60 112 Items[{id:"minecraft:white_wool"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS up shear","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL up shear","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation up_shear sdr = #ok sd
setblock 19 -59 112 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
scoreboard players set #h sd 20
execute store result score #h sd run data get entity @e[type=zombie,x=20,y=-58,z=112,dx=0,dy=1,dz=0,limit=1] Health
execute if score #h sd matches ..19 run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS up attack","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL up attack","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation up_attack sdr = #ok sd
setblock 24 -59 112 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if block 25 -58 112 farmland run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS up till","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL up till","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation up_till sdr = #ok sd
setblock -1 -58 124 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if block 0 -59 124 cobblestone run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS down place","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL down place","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation down_place sdr = #ok sd
setblock 4 -58 124 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if block 5 -59 124 air if data block 5 -60 124 Items[{id:"minecraft:cobblestone"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS down mine","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL down mine","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation down_mine sdr = #ok sd
setblock 9 -58 124 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if block 10 -59 124 air if data block 10 -60 124 Items[{id:"minecraft:water_bucket"}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS down bucket","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL down bucket","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation down_bucket sdr = #ok sd
setblock 14 -58 124 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
execute if entity @e[type=sheep,x=15,y=-60,z=124,dx=0,dy=1,dz=0,nbt={Sheared:1b}] run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS down shear","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL down shear","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation down_shear sdr = #ok sd
setblock 19 -58 124 stone_button[face=wall,facing=west]
scoreboard players set #ok sd 0
scoreboard players set #h sd 20
execute store result score #h sd run data get entity @e[type=zombie,x=20,y=-60,z=124,dx=0,dy=1,dz=0,limit=1] Health
execute if score #h sd matches ..19 run scoreboard players set #ok sd 1
execute if score #ok sd matches 1 run tellraw @a {"text":"PASS down attack","color":"green"}
execute if score #ok sd matches 0 run tellraw @a {"text":"FAIL down attack","color":"red"}
execute if score #ok sd matches 1 run scoreboard players add #pass sd 1
scoreboard players operation down_attack sdr = #ok sd
tellraw @a [{"text":"Facing test: "},{"score":{"name":"#pass","objective":"sd"}},{"text":" of 29 passed. Rebuild with /function sdtest:build before running it again."}]
