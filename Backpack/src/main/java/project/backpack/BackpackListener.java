package project.backpack;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;

public class BackpackListener implements Listener {

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof BackpackHolder)) return;

        if (event.getRawSlot() == 53 || event.getRawSlot() == 45) {
            event.setCancelled(true);
        }

        if (event.getCurrentItem() == null) return;

        Material type = event.getCurrentItem().getType();
        String title = event.getView().getTitle();

        if (type == Material.ARROW || type == Material.FEATHER) {
            Player player = (Player) event.getWhoClicked();
            Inventory[] pages = Backpack.playerBackpacks.get(player.getUniqueId());
            if (pages == null) return;

            if (event.getRawSlot() == 53 && type == Material.ARROW) {
                Backpack.changingPage.add(player.getUniqueId());

                if (title.contains("Page 1")) player.openInventory(pages[1]);
                else if (title.contains("Page 2")) player.openInventory(pages[2]);

                player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.2f);
            }
            else if (event.getRawSlot() == 45 && type == Material.FEATHER) {
                Backpack.changingPage.add(player.getUniqueId());

                if (title.contains("Page 2")) player.openInventory(pages[0]);
                else if (title.contains("Page 3")) player.openInventory(pages[1]);

                player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.2f);
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof BackpackHolder) {
            Player player = (Player) event.getPlayer();
            if (Backpack.changingPage.contains(player.getUniqueId())) {
                Backpack.changingPage.remove(player.getUniqueId());
                return;
            }

            player.playSound(player.getLocation(), Sound.BLOCK_CHEST_CLOSE, 1.0f, 1.0f);
        }
    }
}