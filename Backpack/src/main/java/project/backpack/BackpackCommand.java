package project.backpack;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class BackpackCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (!player.hasPermission("backpack.use")) {
            player.sendMessage("§cYou don't have permission!");
            return true;
        }

        Inventory[] pages = Backpack.playerBackpacks.computeIfAbsent(player.getUniqueId(), k -> {
            Inventory[] newPages = new Inventory[3];
            for (int i = 0; i < 3; i++) {
                newPages[i] = Bukkit.createInventory(new BackpackHolder(), 54, Backpack.TITLE_PREFIX + (i + 1));
                Backpack.setupNav(newPages[i], i);
            }
            return newPages;
        });

        player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0f, 1.0f);
        player.openInventory(pages[0]);
        return true;
    }
}