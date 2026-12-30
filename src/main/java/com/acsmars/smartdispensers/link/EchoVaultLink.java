package com.acsmars.smartdispensers.link;

import com.acsmars.echovault.api.EchoVaultApi;
import com.acsmars.echovault.api.EchoVaultApi.LinkOutcome;
import com.acsmars.smartdispensers.auto.AutoBlocks;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Dispenser;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * The only class that touches EchoVault (loaded only when EchoVault is enabled). Registers the Linker
 * click on dispensers and adapts {@link EchoVaultApi} to {@link NetworkBridge}.
 * Right-click a dispenser with a bound Linker: link it; sneak + right-click: unlink. EchoVault checks
 * trust, range and dimension and tells the player, exactly as for its own devices.
 */
public final class EchoVaultLink implements NetworkBridge {
    private final EchoVaultApi api;

    private EchoVaultLink(EchoVaultApi api) {
        this.api = api;
    }

    /**
     * @param onLinkChange told about each dispenser whose link changed (Automatic Dispensers wake up)
     * @return the bridge, or null if EchoVault doesn't offer its API
     */
    public static NetworkBridge install(Consumer<Block> onLinkChange) {
        EchoVaultApi api = Bukkit.getServicesManager().load(EchoVaultApi.class);
        if (api == null) return null;
        api.onLinkerClick((player, linker, block) -> onLinker(api, player, linker, block, onLinkChange));
        return new EchoVaultLink(api);
    }

    private static boolean onLinker(EchoVaultApi api, Player player, ItemStack linker, Block block, Consumer<Block> onLinkChange) {
        if (block.getType() != Material.DISPENSER || !(block.getState(false) instanceof Dispenser state)) return false;
        UUID current = Links.networkOf(state);
        String what = AutoBlocks.isAutomatic(state) ? "Automatic Dispenser" : "dispenser";
        LinkOutcome outcome = api.linkClick(player, linker, block, current, what);
        switch (outcome.result()) {
            case LINKED -> Links.setNetwork(state, outcome.network());
            case UNLINKED -> Links.setNetwork(state, null);
            case UNCHANGED -> {
                return true;
            }
        }
        onLinkChange.accept(block);
        return true;
    }

    @Override
    public List<ItemStack> store(UUID network, List<ItemStack> items, String source) {
        return api.store(network, items, source);
    }

    @Override
    public ItemStack take(UUID network, ItemStack like, int amount, String source) {
        return api.take(network, like, amount, source);
    }

    @Override
    public boolean pick(Player player, ItemStack wanted, int targetSlot) {
        return api.pickFromNetwork(player, wanted, targetSlot);
    }
}
