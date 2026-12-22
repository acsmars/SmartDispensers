# SmartDispensers test world

A datapack that builds one test station per behaviour in a superflat world, so every item in
the checklist in `TODO.md` can be tried by pressing a button.

## Setting up a server with it

1. In `server.properties`: `level-name=sdtest`, `level-type=minecraft\:flat`,
   `generate-structures=false`, `spawn-protection=0`.
2. Copy `testworld/sdtest/` to `<server>/sdtest/datapacks/sdtest/` and start the server.
3. Run once: `/function sdtest:setup` (freezes time and weather, turns off mob spawning and
   mob griefing, keeps inventory, force-loads the area; build also force-loads it).
4. Run `/function sdtest:build`. Run it again at any time to reset every station.

## Layout

Each station is a dispenser facing south with a button on its west side and glass on top, a barrel under it (where
outputs go), and a sign saying what should happen. Rows run east from x = 0, spawn is just
north of the first row:

| Row | z | Tests |
|---|---|---|
| Placing | 0 | shulker box contents, plain and named blocks, saplings, beds, doors, pumpkin on a stand, chest on a donkey |
| Fluids, milk | 12 | source vs flowing water and lava, cauldrons, a full output barrel, cows and goats |
| Animals | 24 | shearing, beehive, leaves, saddles (incl. skeleton horse), breeding, flint and steel |
| Weapons | 36 | which mobs are and aren't hit, enchantments, mace, spear, a player in front |
| Tools, wear | 48 | mining with right and wrong tools, protected chests, durability, Mending, Unbreaking, hoes |
| Farming | 60 | crops, saplings, cocoa, harvesting ripe vs unripe wheat, nether wart, berries |
| Blast area | x = -36 | TNT, lighting TNT, charging and lighting creepers |
| Facing | 76-124 | placing, mining, buckets, shearing, swords and hoes with the dispenser facing north, east, west, up and down (hoe skipped facing down). `/function sdtest:facing_test` fires them all and prints PASS/FAIL; rebuild before running it again |

Edit `gen.py` and run `python3 testworld/gen.py` to change the stations.
