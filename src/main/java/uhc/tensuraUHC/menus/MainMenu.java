package uhc.tensuraUHC.menus;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class MainMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public MainMenu(TensuraUHC main, Inventory populatedInventory) {
        this.main = main;
        this.inventory = populatedInventory;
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

        String name = current.getItemMeta().getDisplayName();
        if (name.equals(ChatColor.GREEN + "Configuration du Monde")) {
            main.getGuiManager().openWorldConfigMenu(player);
        } else if (name.equals(ChatColor.GOLD + "Paramètres de la Partie")) {
            main.getGuiManager().openGameConfigMenu(player);
        } else if (name.equals(ChatColor.GOLD + "" + ChatColor.BOLD + "Commencer la partie")) {
            player.closeInventory();
            main.startGame();
        }
    }
}
