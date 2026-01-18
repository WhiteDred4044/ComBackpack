package project.backpack;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.HashMap;
import java.util.Objects;
import java.util.UUID;

public final class Backpack extends JavaPlugin {

    public static final String TITLE_PREFIX = "§6§lBackpack §8- Page ";
    public static HashMap<UUID, Inventory[]> playerBackpacks = new HashMap<>();
    public static java.util.Set<java.util.UUID> changingPage = new java.util.HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadBackpacks();
        Objects.requireNonNull(getCommand("backpack")).setExecutor(new BackpackCommand());
        getServer().getPluginManager().registerEvents(new BackpackListener(), this);
    }

    @Override
    public void onDisable() {
        saveBackpacks();
    }

    public void saveBackpacks() {
        for (UUID uuid : playerBackpacks.keySet()) {
            Inventory[] pages = playerBackpacks.get(uuid);
            for (int i = 0; i < pages.length; i++) {
                for (int slot = 0; slot < 54; slot++) {
                    if (slot == 53 || slot == 45) continue;
                    ItemStack item = pages[i].getItem(slot);
                    String path = "data." + uuid + "." + i + "." + slot;
                    if (item != null && item.getType() != Material.AIR) {
                        getConfig().set(path, item);
                    } else {
                        getConfig().set(path, null);
                    }
                }
            }
        }
        saveConfig();
    }

    private void loadBackpacks() {
        if (!getConfig().contains("data")) return;
        for (String uuidStr : getConfig().getConfigurationSection("data").getKeys(false)) {
            UUID uuid = UUID.fromString(uuidStr);
            Inventory[] pages = new Inventory[3];
            for (int i = 0; i < 3; i++) {
                pages[i] = Bukkit.createInventory(new BackpackHolder(), 54, TITLE_PREFIX + (i + 1));
                setupNav(pages[i], i);
                if (getConfig().contains("data." + uuidStr + "." + i)) {
                    for (String slotStr : getConfig().getConfigurationSection("data." + uuidStr + "." + i).getKeys(false)) {
                        int slot = Integer.parseInt(slotStr);
                        pages[i].setItem(slot, getConfig().getItemStack("data." + uuidStr + "." + i + "." + slot));
                    }
                }
            }
            playerBackpacks.put(uuid, pages);
        }
    }

    public static void setupNav(Inventory inv, int pageIndex) {
        if (pageIndex < 2) {
            ItemStack next = new ItemStack(Material.ARROW);
            ItemMeta m = next.getItemMeta();
            if (m != null) {
                m.setDisplayName("§a§lNext Page §7(Click)");
                next.setItemMeta(m);
            }
            inv.setItem(53, next);
        }
        if (pageIndex > 0) {
            ItemStack prev = new ItemStack(Material.FEATHER);
            ItemMeta m = prev.getItemMeta();
            if (m != null) {
                m.setDisplayName("§e§lPrevious Page §7(Click)");
                prev.setItemMeta(m);
            }
            inv.setItem(45, prev);
        }
    }
}