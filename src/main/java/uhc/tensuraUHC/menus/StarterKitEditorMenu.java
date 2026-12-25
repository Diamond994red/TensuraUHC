package uhc.tensuraUHC.menus;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class StarterKitEditorMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public StarterKitEditorMenu(TensuraUHC main, Inventory populatedInventory) {
        this.main = main;
        this.inventory = populatedInventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    @Override
    public boolean cancelByDefault() {
        return false; // Autorise l'édition libre du kit
    }

    @Override
    public boolean allowBottomClick() {
        return true;
    }

    public void open(Player player) {
        player.openInventory(inventory);
    }

    @Override
    public void onClick(InventoryClickEvent event, Player player) {
        // Édition libre gérée par Bukkit
    }

    @Override
    public void onClose(InventoryCloseEvent event, Player player) {
        ItemStack[] items = event.getInventory().getContents();
        main.setStarterKit(items);
        player.sendMessage(ChatColor.GOLD + "[TensuraUHC] " + ChatColor.GREEN + "L'inventaire de départ a été sauvegardé avec succès !");
    }
}
