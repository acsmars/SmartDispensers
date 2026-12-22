"""Generates the SmartDispensers test-station function (testworld/sdtest/.../build.mcfunction).

Run: python3 testworld/gen.py   (rewrites build.mcfunction; copy testworld/sdtest into <world>/datapacks/)
"""
import uuid, sys, os

OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), "sdtest/data/sdtest/function/build.mcfunction")
U = uuid.UUID("78bcf20b-ba01-4d1a-9b65-8c361b718157").int
OWNER = "[I;" + ",".join(str(((U >> (96 - 32 * i)) & 0xFFFFFFFF) - (1 << 32) if ((U >> (96 - 32 * i)) & 0xFFFFFFFF) >= 1 << 31 else ((U >> (96 - 32 * i)) & 0xFFFFFFFF)) for i in range(4)) + "]"

F = -60          # floor level (air above the superflat grass)
cmds = []
def c(s): cmds.append(s)

def sign(x, y, z, lines, rot=8):
    lines = (lines + ["", "", "", ""])[:4]
    msgs = ",".join('"%s"' % l.replace('"', "'") for l in lines)
    c(f'setblock {x} {y} {z} oak_sign[rotation={rot}]{{front_text:{{messages:[{msgs}]}}}}')

def item(id_, count=1, comps=None):
    s = f'id:"minecraft:{id_}",count:{count}'
    if comps: s += ",components:{" + comps + "}"
    return s

def station(x, z, items, title, expect, target=None, floor="stone", chest=True, chest_items=None):
    """Dispenser facing south at (x, F+1, z); target block at (x, F+1, z+1) on `floor`."""
    inv = ",".join("{Slot:%db,%s}" % (i, it) for i, it in enumerate(items))
    if chest:
        ci = ""
        if chest_items:
            ci = "{Items:[" + ",".join("{Slot:%db,%s}" % (i, it) for i, it in enumerate(chest_items)) + "]}"
        c(f"setblock {x} {F} {z} barrel[facing=north]{ci}")  # barrels open under solid blocks
    else:
        c(f"setblock {x} {F} {z} stone")
    c(f"setblock {x} {F+1} {z} dispenser[facing=south]{{Items:[{inv}]}}")
    # Button on the dispenser's west face and glass on top: with a button on top, penned
    # animals could jump onto the dispenser and walk off the back.
    c(f"setblock {x-1} {F+1} {z} stone_button[face=wall,facing=west]")
    c(f"setblock {x} {F+2} {z} glass")
    sign(x, F, z - 1, [title] + expect)
    if floor: c(f"setblock {x} {F} {z+1} {floor}")
    if target: c(f"setblock {x} {F+1} {z+1} {target}")

def pen(x, z, roof=False, depth=1, width=0):
    """Glass walls (2 high) around the target space(s) in front of a dispenser at (x, z)."""
    x1, x2, z1, z2 = x - 1 - width, x + 1 + width, z + 1, z + depth + 1
    for y in (F + 1, F + 2):
        c(f"fill {x1} {y} {z1} {x1} {y} {z2} glass")
        c(f"fill {x2} {y} {z1} {x2} {y} {z2} glass")
        c(f"fill {x1} {y} {z2} {x2} {y} {z2} glass")
    c(f"fill {x1+1} {F} {z1} {x2-1} {F} {z2-1} stone")
    if roof: c(f"fill {x1} {F+3} {z1} {x2} {F+3} {z2} stone")

def mob(x, z, kind, nbt="", dz=1):
    base = "PersistenceRequired:1b"
    nbt = base + ("," + nbt if nbt else "")
    c(f"summon {kind} {x+0.5} {F+1} {z+dz+0.5} {{{nbt}}}")

def row_label(z, text):
    sign(-4, F, z - 1, ["== " + text + " =="])

X = lambda i: i * 4
ench = lambda d: '"minecraft:enchantments":{' + ",".join(f'"minecraft:{k}":{v}' for k, v in d.items()) + "}"

# ---- clear the area -------------------------------------------------------------------
c("kill @e[type=!player,x=-140,y=-64,z=-112,dx=320,dy=40,dz=300]")  # wide, to catch escapees
for x0 in range(-40, 80, 20):
    for z0 in range(-12, 88, 20):
        c(f"fill {x0} {F} {z0} {x0+19} {F+6} {z0+19} air")
        c(f"fill {x0} {F-1} {z0} {x0+19} {F-1} {z0+19} grass_block")

# ---- Row A: placing (z = 0) -------------------------------------------------------------
z = 0; row_label(z, "Placing")
station(X(0), z, [item("shulker_box", 1, '"minecraft:container":[{slot:0,item:{id:"minecraft:diamond",count:16}}]')],
        "Shulker+items", ["vanilla places", "box, diamonds", "still inside"])
station(X(1), z, [item("cobblestone", 16)], "Cobblestone", ["placed in", "front"])
station(X(2), z, [item("cobblestone", 16, '"minecraft:custom_name":"Named"')], "Named cobble", ["NOT placed,", "shot out"])
station(X(3), z, [item("oak_sapling", 4)], "Sapling/stone", ["stays inside", "(no dirt)"])
station(X(4), z, [item("red_bed", 1)], "Bed", ["NOT placed,", "shot out"])
station(X(5), z, [item("carved_pumpkin", 1)], "Pumpkin", ["on armor", "stand's head"])
c(f"summon armor_stand {X(5)+0.5} {F+1} {z+1.5} {{Rotation:[180f,0f]}}")
station(X(6), z, [item("chest", 1)], "Chest", ["goes on the", "tame donkey"])
pen(X(6), z); mob(X(6), z, "donkey", "Tame:1b," + f"Owner:{OWNER}")
station(X(7), z, [item("oak_door", 1)], "Door", ["NOT placed,", "shot out"])

# ---- Row B: fluids and milk (z = 12) ------------------------------------------------------
z = 12; row_label(z, "Fluids, milk")
def cup(x, z, depth=1):
    for y in (F + 1,):
        c(f"fill {x-1} {y} {z+1} {x-1} {y} {z+depth} glass")
        c(f"fill {x+1} {y} {z+1} {x+1} {y} {z+depth} glass")
        c(f"setblock {x} {y} {z+depth+1} glass")
    c(f"fill {x} {F} {z+1} {x} {F} {z+depth} stone")
station(X(0), z, [item("bucket", 4)], "Water source", ["water bucket", "into barrel"]); cup(X(0), z)
c(f"setblock {X(0)} {F+1} {z+1} water")
station(X(1), z, [item("bucket", 4)], "Flowing water", ["nothing,", "bucket stays"]); cup(X(1), z, 2)
c(f"setblock {X(1)} {F+1} {z+2} water")
station(X(2), z, [item("bucket", 4)], "Lava source", ["lava bucket", "into barrel"]); cup(X(2), z)
c(f"setblock {X(2)} {F+1} {z+1} lava")
station(X(3), z, [item("bucket", 4)], "Flowing lava", ["nothing", "(dupe fixed)"]); cup(X(3), z, 2)
c(f"setblock {X(3)} {F+1} {z+2} lava")
station(X(4), z, [item("bucket", 4)], "Cauldron 1/3", ["nothing"], target="water_cauldron[level=1]")
station(X(5), z, [item("bucket", 4)], "Cauldron full", ["water bucket", "into barrel"], target="water_cauldron[level=3]")
station(X(6), z, [item("bucket", 4)], "Powder snow", ["powder snow", "bucket"], target="powder_snow_cauldron[level=3]")
station(X(7), z, [item("bucket", 4)], "Full barrel", ["bucket drops", "in front,", "none lost"],
        chest_items=[item("dirt", 64)] * 27); cup(X(7), z)
c(f"setblock {X(7)} {F+1} {z+1} water")
station(X(8), z, [item("bucket", 4)], "Cow", ["milk into", "chest"]); pen(X(8), z); mob(X(8), z, "cow")
station(X(9), z, [item("bucket", 4)], "Baby cow", ["nothing"]); pen(X(9), z); mob(X(9), z, "cow", "Age:-24000")
station(X(10), z, [item("bucket", 4)], "Goat", ["milk into", "chest"]); pen(X(10), z); mob(X(10), z, "goat")

# ---- Row C: animals (z = 24) -----------------------------------------------------------------
z = 24; row_label(z, "Animals")
station(X(0), z, [item("shears")], "Sheep", ["wool into", "chest"]); pen(X(0), z); mob(X(0), z, "sheep")
station(X(1), z, [item("shears")], "Baby sheep", ["nothing"]); pen(X(1), z); mob(X(1), z, "sheep", "Age:-24000")
station(X(2), z, [item("shears")], "Mooshroom Moo", ["mushrooms in", "barrel, cow", "keeps name"]); pen(X(2), z)
mob(X(2), z, "mooshroom", 'CustomName:"Moo"')
station(X(3), z, [item("shears")], "Beehive", ["honeycomb", "(vanilla)"], target="beehive[facing=north,honey_level=5]")
station(X(4), z, [item("shears")], "Leaves", ["leaves mined"], target="oak_leaves[persistent=true]")
station(X(5), z, [item("saddle")], "Skeleton horse", ["saddled", "(no crash)"]); pen(X(5), z); mob(X(5), z, "skeleton_horse")
station(X(6), z, [item("saddle")], "Pig", ["saddled"]); pen(X(6), z); mob(X(6), z, "pig")
station(X(7), z, [item("saddle")], "Baby pig", ["nothing"]); pen(X(7), z); mob(X(7), z, "pig", "Age:-24000")
station(X(8), z, [item("wheat", 8)], "2 cows+wheat", ["one press:", "both in love,", "a calf"]); pen(X(8), z, depth=2)
mob(X(8), z, "cow"); mob(X(8), z, "cow", dz=2)
station(X(9), z, [item("wheat_seeds", 8)], "2 chickens", ["one press:", "a chick"]); pen(X(9), z, depth=2)
mob(X(9), z, "chicken"); mob(X(9), z, "chicken", dz=2)
station(X(10), z, [item("carrot", 8)], "2 pigs+carrot", ["one press:", "a piglet"]); pen(X(10), z, depth=2)
mob(X(10), z, "pig"); mob(X(10), z, "pig", dz=2)
station(X(11), z, [item("flint_and_steel")], "Pig + flint", ["pig set on", "fire"]); pen(X(11), z); mob(X(11), z, "pig", "NoAI:1b")
station(X(12), z, [item("flint_and_steel")], "Flint, no mob", ["fire lit on", "netherrack", "(vanilla)"], floor="netherrack")

# ---- Row D: weapons (z = 36) -----------------------------------------------------------------
z = 36; row_label(z, "Weapons")
sw = item("iron_sword")
def wstation(i, items, title, expect, kind, nbt=""):
    station(X(i), z, items, title, expect); pen(X(i), z, roof=True)
    if kind: mob(X(i), z, kind, nbt)
wstation(0, [sw], "Zombie", ["hit (dies", "after a few)"], "zombie", "NoAI:1b")
wstation(1, [sw], "Baby zombie", ["hit"], "zombie", "NoAI:1b,IsBaby:1b")
wstation(2, [sw], "Zombie 'Bob'", ["NOT hit", "(name tag)"], "zombie", 'NoAI:1b,CustomName:"Bob"')
wstation(3, [sw], "Villager", ["NOT hit"], "villager", "NoAI:1b")
wstation(4, [sw], "Armor stand", ["NOT hit"], "armor_stand", "")
wstation(5, [sw], "Tame wolf", ["NOT hit"], "wolf", f"NoAI:1b,Owner:{OWNER}")
wstation(6, [sw], "Baby pig", ["NOT hit"], "pig", "NoAI:1b,Age:-24000")
wstation(7, [sw], "Adult pig", ["hit"], "pig", "NoAI:1b")
wstation(8, [item("iron_sword", 1, ench({"smite": 5}))], "Smite V", ["zombie dies", "in 1-2 hits"], "zombie", "NoAI:1b")
wstation(9, [item("iron_sword", 1, ench({"fire_aspect": 2}))], "Fire Aspect", ["zombie burns"], "zombie", "NoAI:1b")
wstation(10, [item("mace")], "Mace", ["hit"], "zombie", "NoAI:1b")
wstation(11, [item("copper_spear")], "Copper spear", ["hit"], "zombie", "NoAI:1b")
station(X(12), z, [sw], "Stand in front", ["you are", "NOT hit"])
wstation(13, [item("iron_sword", 1, ench({"looting": 3}))], "Looting III", ["more beef and", "leather; stay", "in survival"], "cow", "NoAI:1b")
wstation(14, [sw], "No looting", ["compare with", "Looting III"], "cow", "NoAI:1b")

# ---- Row E: tools and durability (z = 48) -----------------------------------------------------
z = 48; row_label(z, "Tools, wear")
pk = item("iron_pickaxe")
station(X(0), z, [pk], "Stone", ["mined, into", "barrel"], target="stone")
station(X(1), z, [pk], "Dirt + pickaxe", ["NOT mined", "(wrong tool)"], target="dirt")
c(f"setblock {X(2)} {F+1} {z+1} chest[facing=north]{{Items:[{{Slot:0b,{item('diamond', 3)}}}]}}")
station(X(2), z, [pk], "Chest w/ items", ["NOT mined"])
station(X(3), z, [item("iron_axe")], "Log + axe", ["log into", "barrel"], target="oak_log")
station(X(4), z, [item("iron_shovel")], "Dirt + shovel", ["dirt into", "barrel"], target="dirt")
station(X(5), z, [item("wooden_pickaxe")], "Iron ore, wood", ["NOT mined"], target="iron_ore")
station(X(6), z, [item("iron_pickaxe", 1, '"minecraft:damage":249')], "1 use left", ["breaks after", "1 use (sound)"], target="stone")
station(X(7), z, [item("iron_pickaxe", 1, '"minecraft:damage":249,' + ench({"mending": 1}))], "Mending, 1 left",
        ["never breaks;", "re-place stone", "and repeat"], target="stone")
station(X(8), z, [item("iron_pickaxe", 1, '"minecraft:damage":249,' + ench({"unbreaking": 3}))], "Unbreaking III",
        ["breaks after", "~4 uses", "(re-place stone)"], target="stone")
station(X(9), z, [item("iron_hoe")], "Dirt in front", ["farmland"], target="dirt")
station(X(10), z, [item("iron_hoe")], "Coarse dirt", ["becomes dirt"], target="coarse_dirt")
station(X(11), z, [item("iron_hoe")], "Rooted dirt", ["dirt; hanging", "roots in barrel"], target="rooted_dirt")
# Farm layout: the dispenser sits at crop height and tills the dirt one block down in front.
station(X(12), z, [item("iron_hoe")], "Dirt below front", ["farmland one", "block down", "(farm layout)"], floor="dirt")
station(X(13), z, [pk], "EchoVault", ["place a drive", "in front:", "NOT mined"])

# ---- Row F: farming (z = 60) -------------------------------------------------------------------
z = 60; row_label(z, "Farming")
c(f"fill -2 {F} {z+2} {X(12)} {F} {z+2} stone")
c(f"fill -2 {F} {z+4} {X(12)} {F} {z+4} stone")
c(f"setblock -2 {F} {z+3} stone"); c(f"setblock {X(12)} {F} {z+3} stone")
c(f"fill -1 {F} {z+3} {X(12)-1} {F} {z+3} water")
station(X(0), z, [item("wheat_seeds", 8)], "Wheat seeds", ["planted"], floor="farmland[moisture=7]")
station(X(1), z, [item("carrot", 8)], "Carrot", ["planted", "(config fix)"], floor="farmland[moisture=7]")
station(X(2), z, [item("oak_sapling", 4)], "Oak sapling", ["planted"], floor="grass_block")
station(X(3), z, [item("poplar_sapling", 4)], "Poplar sapling", ["planted"], floor="grass_block")
station(X(4), z, [item("cocoa_beans", 4)], "Cocoa", ["on the log's", "side"])
c(f"setblock {X(4)+1} {F+1} {z+1} jungle_log")
station(X(5), z, [item("cocoa_beans", 4)], "Cocoa stripped", ["on the log's", "side"])
c(f"setblock {X(5)+1} {F+1} {z+1} stripped_jungle_log")
station(X(6), z, [pk], "Ripe wheat", ["wheat, seeds", "into barrel"], floor="farmland[moisture=7]", target="wheat[age=7]")
station(X(7), z, [pk], "Unripe wheat", ["NOT harvested"], floor="farmland[moisture=7]", target="wheat[age=2]")
station(X(8), z, [item("nether_wart", 4)], "Nether wart", ["planted"], floor="soul_sand")
station(X(9), z, [item("sweet_berries", 4)], "Sweet berries", ["bush planted"], floor="grass_block")
station(X(10), z, [item("torchflower_seeds", 4)], "Torchflower", ["planted"], floor="farmland[moisture=7]")

# ---- Blast area: TNT and creepers (x = -36, away from the rows) ---------------------------------
bx = -36
def bstation(z, items, title, expect, target=None):
    station(bx, z, items, title, expect, target=target, chest=False)
sign(bx - 4, F, -1, ["== Blast area ==", "stand back"])
bstation(0, [item("tnt", 2)], "TNT", ["primed", "(vanilla)"])
bstation(12, [item("flint_and_steel")], "Flint + TNT", ["TNT lit", "(vanilla)"], target="tnt")
bstation(24, [item("trident", 1, ench({"channeling": 1}))], "Trident+creeper", ["charged", "creeper"])
pen(bx, 24); mob(bx, 24, "creeper", "NoAI:1b")
bstation(36, [item("flint_and_steel")], "Flint+creeper", ["fuse lit,", "explodes"])
pen(bx, 36); mob(bx, 36, "creeper", "NoAI:1b")

# Clearing the old stations pops buttons and signs off as items; remove them.
c("kill @e[type=item,x=-40,y=-64,z=-12,dx=120,dy=24,dz=100]")
c(f"setworldspawn 0 {F} -6")
c('tellraw @a {"text":"SmartDispensers test stations built.","color":"green"}')

os.makedirs(os.path.dirname(OUT), exist_ok=True)
open(OUT, "w").write("\n".join(cmds) + "\n")
print(len(cmds), "commands")
