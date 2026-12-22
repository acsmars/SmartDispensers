# SmartDispensers bug-fix TODO

Found by a full read of branch `paper-26.2` on 2026-12-21. Work happens on branch `bugfixes`.

**Status:** `[x]` = fixed in code and builds (v1.1.0), **not yet tested in game**. Each fix still gets checked
on the test server (`papermc-test`, port 25566) with the checklist at the bottom. `[?]` = needs a decision.

Sorted by severity. Within a group the order is the planned work order.

## P0: item loss, duplication, crashes
- [x] **Placing destroys item data.** Any block item (not only configured ones) is placed with `setType`, which drops all item data:
  - **shulker boxes lose their contents**
  - banners lose their patterns, heads their skin, beehives their bees
  - TNT is placed unlit instead of being primed
  - carved pumpkins and heads are placed instead of equipped on armor stands
  - chests and carpets are placed instead of equipped on donkeys and llamas
  - saplings are placed floating

  Fix: only place the item the dispenser actually picked; only plain items (no custom data); never items vanilla dispensers already handle; only where the block is supported.
- [x] **Flowing-fluid dupe.** `CollectFluid` accepts any water or lava block, flowing included, so flowing lava next to one source gives infinite lava buckets. Cauldrons at any level give a full bucket. Fix: source blocks and full cauldrons only.
- [x] **Bucket loss.** `CollectFluid` with a full container below consumes the bucket and deletes the fluid, but nothing comes out. Fix: shared output helper; whatever doesn't fit is dropped, never lost.
- [x] **Saddle crash.** `EquipSaddle` casts a skeleton horse to `Horse` → `ClassCastException`.
- [x] **Unbounded list growth.** `getInteractions()` appends `PLACE_BLOCK` to the *config's* list on every dispense of a configured block item (saplings, cactus), so memory and per-dispense work grow forever.
- [x] **Fragile delayed consumption.** Items fired by the dispenser are removed 2 ticks later with `Inventory.remove(clone)`; tool damage is also delayed and hits the first matching stack, not the one used. Fix: handle `BlockPreDispenseEvent` (fires before the item leaves its slot, gives the slot) and change the slot directly.

## P1: features that don't work
- [x] **Carrots and wheat seeds can't be planted.** They appear twice in `config.yml` and the second entry (breedmob) replaces the first. Fix: merge duplicate entries in order.
- [x] **Milk never goes into a container.** `MilkCow` tests `Block instanceof Container`, which is always false.
- [x] **Flint and steel only ignites creepers.** The fallback to other mobs reuses an empty Optional.
- [x] **Vanilla behaviours are blocked.**
  - Flint and steel can't light fires, TNT or portals.
  - Saddles can't go on pigs or striders.
  - The beehive special case shoots pickaxes and axes out of the dispenser.

  Fix: items that vanilla dispenses fall back to vanilla when no smart interaction applies.
- [x] **Reach depends on facing.** Every entity search is centred on the target block's corner, so a dispenser reaches one block further toward −x/−y/−z and can hit things beside or behind the target. Fix: search the target block's own box.
- [x] **Shearing.**
  - Baby sheep get sheared.
  - Recently bred adult mooshrooms are skipped.
  - A sheared mooshroom is replaced by a brand-new cow, losing name, health and leash.

  Fix: Paper's `Shearable` (vanilla readiness + conversion), with the drops captured for the output container.
- [x] **Output locations differ.** Wool and mushrooms go to a chest below the *dispenser*; milk and fluids go below the *target*, and only CHEST counts. Fix: one rule for every interaction (below the dispenser, then below the target, then drop) that accepts any container.

## P2: balance and safety
- [x] **Attacks hit everything in front.**
  - Swords and axes hit players, armor stands, villagers, golems, pets and name-tagged mobs.
  - The damage is credited to an *arbitrary* player within 20 blocks.

  Fix:
  - a configurable never-attack list (players, armor stands, villagers, wandering traders, golems)
  - skip tamed and name-tagged mobs
  - credit the *nearest* player, or no one (configurable)
- [x] **Attacks ignore the weapon.** Damage comes from a hard-coded table: no Sharpness, Smite, Bane of Arthropods, Impaling or Fire Aspect, and no copper weapons, spears or mace. Baby hostile mobs (baby zombies) are immune. Fix: damage from the item's attribute modifiers plus enchantments. Skip only baby *animals*.
- [x] **Looting:** the dispenser's weapon now supplies Looting (`attack.looting-from-dispenser: true`, Austin's choice 2026-12-21). Vanilla reads Looting from the killer's main hand when it rolls drops, so the credited player holds a copy of the weapon during the hits and gets their own item back in the same tick. Needs a credited player.
- [x] **Tools mine almost anything.** `isPreferredTool` is true for any item on blocks that need no tool.
  - Pickaxes, axes, shovels and shears break dirt, logs and chests (contents spill), DeadChest graves and EchoVault devices.
  - Unripe crops get broken.

  Fix:
  - require the correct tool (the item's `tool` component), or an instant-break block
  - only fully grown crops
  - never containers (configurable)
  - never EchoVault devices (read from EchoVault's chunk data)
  - configurable never-break list
- [x] **Durability.**
  - Breaking, attacking, tilling and charging creepers never wear the tool.
  - Shears and flint only wear 25 % of the time.
  - Tools break one use late (`>` instead of `>=`).
  - Unbreaking is ignored.

  Fix: vanilla wear (per-attack and per-block amounts from the item's components, Unbreaking, the unbreakable flag), plus **an option for tools that never wear out** (global, with per-interaction overrides).
  - Mending can't apply (no XP involved): document it.
- [x] **Acts on events other plugins cancelled.** `ignoreCancelled = true`.

## P3: small issues
- [x] `AIR` checks miss `CAVE_AIR` / `VOID_AIR`: planting and placing fail in natural caves.
- [x] `TillSoil`:
  - ignores coarse dirt (→ dirt) and rooted dirt (→ dirt + hanging roots)
  - tills even when a block sits on top
- [x] **Planting.**
  - Cocoa on jungle *wood* is placed on top instead of on the side, and stripped jungle logs and wood are refused.
  - Missing items: cherry, mangrove, pale oak and poplar saplings, torchflower seeds, pitcher pods, sweet berries.
  - Copper tools and spears are missing from the config.
- [x] `BreedMob` breeds untamed wolves and cats. `MilkCow` milks baby cows; mooshrooms and goats can't be milked.
- [x] `ChargeCreeper` would keep "charging" already powered creepers (relevant once tridents wear).
- [x] `getInteractionType()` is copy-pasted wrong in `BreedMob` and `ShearMooshroom` (unused: remove it).
- [x] Unknown materials and interactions in `config.yml` are silently ignored: log a warning.
- [x] `target/` is committed: remove it and add a `.gitignore`.
- [x] `plugin.yml` says version `1.0` and `api-version: 1.21`: take the version from the pom; bump the API to Paper 26.3.

## Also fixed (found while rewriting)
- [x] The place-block fallback placed one half of beds, doors and tall plants. A half bed breaks without dropping anything, so the bed was lost.

## Behaviour changes to know about
- **Tools wear out by default now** (`durability.tools-wear-out: true`). Set it to false, or override per interaction, for tools that never wear out.
- **Mending tools never wear out** in dispensers (`durability.mending-never-wears: true`, Austin's choice 2026-12-21), since Mending can't repair there. Unbreaking still only slows wear.
- Unlisted block items are only placed when they are the item the dispenser picked, not from any slot.
- Listed items stay in the dispenser when nothing applies; shears, flint and steel and tridents fall back to vanilla instead.
- Output always tries the container below the dispenser first, then below the target, then drops.
- Breaking needs the right tool (or an instant-break block). Crops are only harvested when ripe; stems never.
- Item drops of mobs killed by a dispenser weapon go into the output container too (XP still drops as orbs). Austin's choice 2026-12-21.
- Mined blocks and harvested crops now go into the output container like other outputs (the old plugin always dropped them). Found in testing 2026-12-21.
- Hoes till from the side: the block in front, or the block one down in front (farm layout). As in vanilla, farmland and coarse dirt need air directly above, so facing straight down onto dirt does nothing (farmland under the dispenser would revert). Rooted dirt still works with a block above.
- Swords and axes no longer hit players, armor stands, villagers, golems, pets or name-tagged mobs, and credit the nearest player.
- Breeding reaches animals around the space in front (not just the one block) and feeds up to two of the same kind per press, so one press breeds a pair. Found in testing 2026-12-21: the second animal of a pair was out of reach.
- Milking also works on mooshrooms and goats; saddles also go on pigs, striders, donkeys, mules and camels.
- The dispenser's milking cooldown is stored on the mob, so it survives restarts.

## Test checklist (test server)
Test world: `testworld/` (see its README). `[x]` = confirmed in game, with the date.

- [x] Facing north, east, west, up and down: placing, mining, bucket, shearing, sword, hoe (not down, by design): 29/29 with `/function sdtest:facing_test`, and 0/29 when not fired (2026-12-21). South is covered by the main rows.
- [ ] Other actions (milking, saddles, breeding, planting, cocoa, creepers) in other directions: same entity and block search code, not tested separately.
- [x] Shulker box with contents, TNT, carved pumpkin at an armor stand, chest at a donkey (2026-12-21).
- [x] Plain cobblestone placed, named cobblestone shot out (2026-12-21).
- [x] Flowing lava, flowing water, partly filled cauldrons (2026-12-21).
- [x] Full output barrel: nothing lost (2026-12-21).
- [x] Skeleton horse and pig with a saddle (2026-12-21).
- [ ] Strider and camel with a saddle (no station yet).
- [x] Baby sheep not sheared, baby cow not milked (2026-12-21).
- [ ] Baby mooshroom (no station).
- [x] Named mooshroom sheared; mushrooms collected (2026-12-21).
- [x] Sword in front of: player, armor stand, villager, tamed wolf, name-tagged zombie, baby zombie (2026-12-21).
- [x] Looting from the dispenser's weapon: 30 cows each, 5.4 vs 2.8 drops per kill (2026-12-21, console run).
- [x] Pickaxe in front of: dirt, chest with items, ripe and unripe wheat (2026-12-21).
- [ ] Pickaxe in front of a DeadChest grave (no station).
- [x] EchoVault drive not mined (2026-12-21).
- [x] Mined blocks and harvested crops go into the barrel (2026-12-21).
- [x] Mob kill drops go into the barrel (2026-12-21, console check).
- [x] Hoe: dirt in front, dirt one down in front (farm layout), coarse and rooted dirt (2026-12-21).
- [x] Wear on: Unbreaking III tool, Mending tool, tool reaching 0 durability (2026-12-21).
- [ ] Wear off (`durability.tools-wear-out: false`) and per-interaction overrides (needs a config change).
- [x] Breeding cows, chickens and pigs: one press breeds a pair (2026-12-21).
- [x] Carrots and wheat seeds: planting (2026-12-21).

## Later
- Guide book images (shelved 2026-12-21): renders of setups on the /sdguide pages via a resource-pack font (bitmap glyphs), either merged into the EchoVault pack or sent as a second pack. Images from screenshots of the test world, or generated from block textures.
