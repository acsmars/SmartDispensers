package com.acsmars.smartdispensers;

import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The in-game guide: /sdguide opens it, /sdguide give puts a copy in the player's inventory.
 * Pages come from guide.txt (MiniMessage, pages separated by "---"), with the server's settings
 * filled in.
 */
public final class GuideBook implements CommandExecutor {

    private static final Component TITLE = Component.text("Smart Dispensers");
    private static final Component AUTHOR = Component.text("acsmars");

    private final List<Component> pages;

    private GuideBook(List<Component> pages) {
        this.pages = pages;
    }

    public static GuideBook load(InputStream source, Settings settings) throws IOException {
        String text;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(source, StandardCharsets.UTF_8))) {
            text = reader.lines().filter(line -> !line.startsWith("#")).collect(Collectors.joining("\n"));
        }
        String wear = !settings.toolsWearOut()
                ? "Tools in dispensers <b>never wear out</b> on this server."
                : "Tools wear out like a player's, and Unbreaking helps."
                + (settings.mendingNeverWears() ? " Tools with <b>Mending never wear out</b>." : "")
                + " A tool that breaks is gone.";
        TagResolver resolver = TagResolver.resolver(
                Placeholder.unparsed("credit_radius", formatRadius(settings.creditRadius())),
                Placeholder.parsed("wear", wear));

        List<Component> pages = new ArrayList<>();
        for (String page : text.split("(?m)^---$")) {
            pages.add(MiniMessage.miniMessage().deserialize(page.strip(), resolver));
        }
        return new GuideBook(List.copyOf(pages));
    }

    private static String formatRadius(double radius) {
        return radius == Math.rint(radius) ? Long.toString((long) radius) : Double.toString(radius);
    }

    public int pageCount() {
        return pages.size();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("The guide is a book; open it in game with /" + label + ".");
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("give")) {
            ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
            BookMeta meta = (BookMeta) book.getItemMeta();
            meta.title(TITLE);
            meta.author(AUTHOR);
            meta.pages(pages);
            book.setItemMeta(meta);
            player.getInventory().addItem(book).values()
                    .forEach(left -> player.getWorld().dropItem(player.getLocation(), left));
            player.sendMessage(Component.text("Added the Smart Dispensers guide to your inventory."));
            return true;
        }
        player.openBook(Book.book(TITLE, AUTHOR, pages));
        return true;
    }
}
