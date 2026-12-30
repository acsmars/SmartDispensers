package com.acsmars.smartdispensers.auto;

import com.acsmars.smartdispensers.DispenseContext;
import com.acsmars.smartdispensers.DispenserListener;
import com.acsmars.smartdispensers.Settings;
import com.acsmars.smartdispensers.link.Links;
import io.papermc.paper.event.block.BlockPreDispenseEvent;
import io.papermc.paper.event.player.PlayerPickBlockEvent;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.Dispenser;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Automatic Dispensers: dispensers that act on their own, without a redstone clock. Each one runs the
 * same smart interactions a redstone pulse would ({@link DispenserListener#run}), on its own adaptive
 * schedule ({@link AutoScheduler}); a crop ripening in front of one, or items arriving in it, wakes it
 * at once. A redstone signal pauses it, so a lever switches a farm off. They never shoot items or place
 * blocks, and redstone pulses don't fire them.
 * <p>
 * Only dispensers in loaded, ticking chunks run (like redstone, which stops outside simulation
 * distance). Known dispensers are found when their chunk loads (block-entity scan), so nothing extra
 * is stored besides the marker on the block itself.
 */
public final class AutoDispensers implements Listener {
    private static final BlockFace[] FACES = {BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH,
            BlockFace.EAST, BlockFace.WEST};

    /** A block position; the scheduler's key. */
    record Pos(UUID world, int x, int y, int z) {
        static Pos of(Block b) {
            return new Pos(b.getWorld().getUID(), b.getX(), b.getY(), b.getZ());
        }
    }

    private final Settings settings;
    private final Logger log;
    private final AutoScheduler<Pos> scheduler;
    private final Set<Pos> failed = new HashSet<>();

    public AutoDispensers(Settings settings, Logger log) {
        this.settings = settings;
        this.log = log;
        this.scheduler = new AutoScheduler<>(settings.autoMinTicks(), settings.autoMaxTicks(), settings.autoMaxRuns(),
                settings.autoBudgetMicros() * 1000L, System::nanoTime);
    }

    public AutoScheduler<Pos> scheduler() {
        return scheduler;
    }

    private long acted;
    private long busyNanos;
    private final long startTick = Bukkit.getCurrentTick();

    /** Every tick. */
    public void tick() {
        if (scheduler.isEmpty()) return;
        long t = System.nanoTime();
        scheduler.tick(Bukkit.getCurrentTick(), this::run);
        busyNanos += System.nanoTime() - t;
    }

    /** For /sdstatus. */
    public List<String> status() {
        long ticks = Math.max(1, Bukkit.getCurrentTick() - startTick);
        return List.of(
                "Automatic Dispensers: " + scheduler.size() + " known; " + scheduler.runsTotal() + " runs ("
                        + acted + " did something) in " + ticks + " ticks = "
                        + String.format("%.2f", scheduler.runsTotal() / (double) ticks) + " runs/tick",
                "Main thread: " + String.format("%.1f", busyNanos / 1000.0 / ticks) + " us/tick on average, "
                        + String.format("%.1f", scheduler.runsTotal() == 0 ? 0 : busyNanos / 1000.0 / scheduler.runsTotal())
                        + " us/run",
                "Intervals (ticks: dispensers): " + scheduler.intervalCounts());
    }

    /** Finds Automatic Dispensers in chunks that are already loaded (plugin start). */
    public void scanLoaded() {
        for (World w : Bukkit.getWorlds()) {
            for (Chunk c : w.getLoadedChunks()) scan(c);
        }
    }

    /** Wakes the dispenser at this block if it's automatic (link changed, items arrived). */
    public void wake(Block block) {
        Pos p = Pos.of(block);
        if (scheduler.contains(p)) scheduler.wake(p, Bukkit.getCurrentTick());
        else if (AutoBlocks.isAutomatic(block)) scheduler.add(p, Bukkit.getCurrentTick());
    }

    private AutoScheduler.Result run(Pos p) {
        World w = Bukkit.getWorld(p.world());
        if (w == null || !w.isChunkLoaded(p.x() >> 4, p.z() >> 4)) return AutoScheduler.Result.REMOVE;
        Chunk.LoadLevel level = w.getChunkAt(p.x() >> 4, p.z() >> 4).getLoadLevel();
        if (level != Chunk.LoadLevel.TICKING && level != Chunk.LoadLevel.ENTITY_TICKING) return AutoScheduler.Result.IDLE;
        Block b = w.getBlockAt(p.x(), p.y(), p.z());
        DispenseContext ctx = DispenseContext.of(settings, b);
        if (ctx == null || !AutoBlocks.isAutomatic(ctx.state)) return AutoScheduler.Result.REMOVE;
        if (b.isBlockIndirectlyPowered()) return AutoScheduler.Result.IDLE; // includes direct power
        try {
            if (!DispenserListener.run(ctx)) return AutoScheduler.Result.IDLE;
            acted++;
            return AutoScheduler.Result.ACTED;
        } catch (RuntimeException e) {
            if (failed.add(p)) log.log(java.util.logging.Level.WARNING, "Automatic Dispenser at " + p + " failed", e);
            return AutoScheduler.Result.IDLE;
        }
    }

    private void scan(Chunk chunk) {
        long now = Bukkit.getCurrentTick();
        for (BlockState st : chunk.getTileEntities(b -> b.getType() == Material.DISPENSER, false)) {
            if (st instanceof Dispenser d && AutoBlocks.isAutomatic(d)) scheduler.add(Pos.of(st.getBlock()), now);
        }
    }

    // --- lifecycle of the block ---

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkLoad(ChunkLoadEvent e) {
        if (!e.isNewChunk()) scan(e.getChunk());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        if (!AutomaticItem.is(e.getItemInHand())) return;
        Block b = e.getBlockPlaced();
        if (!(b.getState(false) instanceof Dispenser d)) return;
        AutoBlocks.mark(d);
        scheduler.add(Pos.of(b), Bukkit.getCurrentTick());
    }

    /**
     * Right-clicking a plain dispenser with a clock makes it automatic in place (same items, same
     * link), using up the clock outside creative. Protection plugins that deny the click win.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onClockClick(org.bukkit.event.player.PlayerInteractEvent e) {
        if (!settings.autoRecipe()) return;
        if (e.getAction() != org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = e.getItem();
        Block b = e.getClickedBlock();
        if (item == null || item.getType() != Material.CLOCK || b == null || b.getType() != Material.DISPENSER) return;
        if (e.useInteractedBlock() == org.bukkit.event.Event.Result.DENY) return;
        if (!(b.getState(false) instanceof Dispenser d) || AutoBlocks.isAutomatic(d)) return;
        e.setCancelled(true); // don't open the window
        Player p = e.getPlayer();
        AutoBlocks.mark(d);
        scheduler.add(Pos.of(b), Bukkit.getCurrentTick());
        if (p.getGameMode() != GameMode.CREATIVE && e.getHand() != null) {
            ItemStack left = item.getAmount() > 1 ? item.asQuantity(item.getAmount() - 1) : null;
            p.getInventory().setItem(e.getHand(), left);
        }
        p.swingHand(e.getHand() == null ? org.bukkit.inventory.EquipmentSlot.HAND : e.getHand());
        Location c = b.getLocation().add(0.5, 0.5, 0.5);
        b.getWorld().playSound(c, org.bukkit.Sound.BLOCK_SMITHING_TABLE_USE, org.bukkit.SoundCategory.BLOCKS, 0.8f, 1.2f);
        b.getWorld().spawnParticle(org.bukkit.Particle.WAX_ON, c, 12, 0.4, 0.4, 0.4, 0);
        p.sendActionBar(net.kyori.adventure.text.Component.text("Now an Automatic Dispenser",
                net.kyori.adventure.text.format.NamedTextColor.GOLD));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(org.bukkit.event.block.BlockBreakEvent e) {
        if (e.getBlock().getType() == Material.DISPENSER) scheduler.remove(Pos.of(e.getBlock()));
    }

    /** Breaking one drops an Automatic Dispenser, not a plain dispenser. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrop(BlockDropItemEvent e) {
        if (!(e.getBlockState() instanceof Dispenser d) || !AutoBlocks.isAutomatic(d)) return;
        for (Item item : e.getItems()) {
            ItemStack stack = item.getItemStack();
            if (stack.getType() == Material.DISPENSER && !AutomaticItem.is(stack)) {
                item.setItemStack(AutomaticItem.create(stack.getAmount()));
                break;
            }
        }
        scheduler.remove(Pos.of(e.getBlock()));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent e) {
        explode(e.blockList());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent e) {
        explode(e.blockList());
    }

    /** Explosion drops can't be swapped, so blown-up Automatic Dispensers are broken by hand. */
    private void explode(List<Block> blocks) {
        for (Iterator<Block> it = blocks.iterator(); it.hasNext(); ) {
            Block b = it.next();
            if (!AutoBlocks.isAutomatic(b) || !(b.getState(false) instanceof Dispenser d)) continue;
            it.remove();
            Location at = b.getLocation().add(0.5, 0.5, 0.5);
            Inventory inv = d.getInventory();
            for (ItemStack stack : inv.getContents()) {
                if (stack != null && !stack.isEmpty()) b.getWorld().dropItemNaturally(at, stack);
            }
            inv.clear();
            b.setType(Material.AIR);
            b.getWorld().dropItemNaturally(at, AutomaticItem.create());
            scheduler.remove(Pos.of(b));
        }
    }

    // --- redstone, waking ---

    /** Redstone only pauses an Automatic Dispenser; a pulse never fires it (no shooting items out). */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPreDispense(BlockPreDispenseEvent e) {
        Block b = e.getBlock();
        if (scheduler.contains(Pos.of(b)) || AutoBlocks.isAutomatic(b)) e.setCancelled(true);
    }

    /** A crop that just ripened in front of an Automatic Dispenser: harvest it now. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGrow(BlockGrowEvent e) {
        if (scheduler.isEmpty()) return;
        BlockData data = e.getNewState().getBlockData();
        if (!(data instanceof Ageable age) || age.getAge() < age.getMaximumAge()) return;
        Block crop = e.getBlock();
        long now = Bukkit.getCurrentTick();
        for (BlockFace face : FACES) {
            Block d = crop.getRelative(face);
            Pos p = Pos.of(d);
            if (!scheduler.contains(p)) continue;
            if (d.getBlockData() instanceof Directional dir && dir.getFacing() == face.getOppositeFace()) scheduler.wake(p, now);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemsArrive(InventoryMoveItemEvent e) {
        if (scheduler.isEmpty() || e.getDestination().getType() != InventoryType.DISPENSER) return;
        wakeAt(e.getDestination().getLocation());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClose(InventoryCloseEvent e) {
        if (scheduler.isEmpty() || e.getInventory().getType() != InventoryType.DISPENSER) return;
        wakeAt(e.getInventory().getLocation());
    }

    private void wakeAt(Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        Pos p = new Pos(loc.getWorld().getUID(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
        if (scheduler.contains(p)) scheduler.wake(p, Bukkit.getCurrentTick());
    }

    // --- pick block, recipe ---

    /**
     * Middle-click on an Automatic Dispenser picks an Automatic Dispenser: one from the inventory if
     * there is one; else in creative a new one, in survival one from an EchoVault network (through a
     * Wireless Terminal), never a plain dispenser.
     */
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onPick(PlayerPickBlockEvent e) {
        Block b = e.getBlock();
        if (!AutoBlocks.isAutomatic(b)) return;
        Player p = e.getPlayer();
        PlayerInventory inv = p.getInventory();
        ItemStack[] slots = inv.getStorageContents(); // 0-8 hotbar, 9-35 main
        for (int i = 0; i < slots.length; i++) {
            if (AutomaticItem.is(slots[i])) {
                // Paper selects the *target* slot when the source is in the hotbar (vanilla sets both
                // to the same slot), so a hotbar find must move the target too.
                if (i < 9) e.setTargetSlot(i);
                e.setSourceSlot(i);
                return;
            }
        }
        e.setCancelled(true);
        if (p.getGameMode() == GameMode.CREATIVE) {
            int target = e.getTargetSlot();
            if (target < 0 || target > 8) target = inv.getHeldItemSlot();
            inv.setItem(target, AutomaticItem.create());
            inv.setHeldItemSlot(target);
        } else if (p.getGameMode() == GameMode.SURVIVAL && Links.active()) {
            Links.bridge().pick(p, AutomaticItem.create(), e.getTargetSlot());
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (settings.autoRecipe()) e.getPlayer().discoverRecipe(com.acsmars.smartdispensers.Keys.RECIPE);
    }
}
