package uhc.tensuraUHC.menus;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class GiveAllMenu implements MenuHandler {

    private final int amount;
    private final Inventory inventory;

    public GiveAllMenu(int amount) {
        this.amount = Math.max(1, Math.min(64, amount));
        this.inventory = Bukkit.createInventory(this, 27, ChatColor.DARK_GRAY + "GiveAll - Quantité : " + this.amount);
        buildItems();
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void open(Player player) {
        player.openInventory(inventory);
    }

    @Override
    public void onClick(InventoryClickEvent event, Player player) {
        ItemStack current = event.getCurrentItem();
        if (current == null || !current.hasItemMeta()) return;

        int slot = event.getSlot();
        if (slot == 1) { new GiveAllMenu(amount - 16).open(player); return; }
        if (slot == 2) { new GiveAllMenu(amount - 1).open(player); return; }
        if (slot == 6) { new GiveAllMenu(amount + 1).open(player); return; }
        if (slot == 7) { new GiveAllMenu(amount + 16).open(player); return; }

        if (slot == 13) {
            for (Player target : Bukkit.getOnlinePlayers()) {
                if (target.getGameMode() == GameMode.SURVIVAL || target.getGameMode() == GameMode.ADVENTURE) {
                    target.setLevel(target.getLevel() + amount);
                }
            }
            Bukkit.broadcastMessage(ChatColor.GOLD + "[GiveAll] " + ChatColor.GREEN + player.getName()
                    + " a donné " + ChatColor.YELLOW + amount + " Niveau(x) d'XP" + ChatColor.GREEN + " à tous les joueurs !");
            new GiveAllMenu(amount).open(player);
            return;
        }

        if ((slot >= 10 && slot <= 12) || (slot >= 14 && slot <= 16)) {
            ItemStack itemToGive = current.clone();
            itemToGive.setAmount(amount);
            ItemMeta meta = itemToGive.getItemMeta();
            meta.setDisplayName(null);
            itemToGive.setItemMeta(meta);

            for (Player target : Bukkit.getOnlinePlayers()) {
                if (target.getGameMode() == GameMode.SURVIVAL || target.getGameMode() == GameMode.ADVENTURE) {
                    target.getInventory().addItem(itemToGive.clone());
                }
            }
            Bukkit.broadcastMessage(ChatColor.GOLD + "[GiveAll] " + ChatColor.GREEN + player.getName()
                    + " a donné x" + amount + " " + current.getItemMeta().getDisplayName() + ChatColor.GREEN + " à tous les joueurs !");
            new GiveAllMenu(amount).open(player);
        }
    }

    private void buildItems() {
        inventory.setItem(1, item(Material.STAINED_GLASS_PANE, ChatColor.RED + "-16", (byte) 14));
        inventory.setItem(2, item(Material.STAINED_GLASS_PANE, ChatColor.RED + "-1", (byte) 14));
        inventory.setItem(4, item(Material.NETHER_STAR, ChatColor.GOLD + "Quantité : " + ChatColor.GREEN + amount, (byte) 0));
        inventory.setItem(6, item(Material.STAINED_GLASS_PANE, ChatColor.GREEN + "+1", (byte) 5));
        inventory.setItem(7, item(Material.STAINED_GLASS_PANE, ChatColor.GREEN + "+16", (byte) 5));
        inventory.setItem(10, item(Material.GOLDEN_APPLE, ChatColor.GOLD + "Pomme d'Or", (byte) 0));
        inventory.setItem(11, item(Material.LOG_2, ChatColor.DARK_GREEN + "Bûche de Chêne Noir", (byte) 1));
        inventory.setItem(12, item(Material.GOLDEN_CARROT, ChatColor.YELLOW + "Carotte Dorée", (byte) 0));
        inventory.setItem(13, item(Material.EXP_BOTTLE, ChatColor.GREEN + "Niveaux d'XP", (byte) 0));
        inventory.setItem(14, item(Material.ARROW, ChatColor.WHITE + "Flèche", (byte) 0));
        inventory.setItem(15, item(Material.BOOK, ChatColor.AQUA + "Livre", (byte) 0));
        inventory.setItem(16, item(Material.DIAMOND, ChatColor.BLUE + "Diamant", (byte) 0));
    }

    private ItemStack item(Material mat, String name, byte data) {
        ItemStack stack = new ItemStack(mat, 1, data);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
