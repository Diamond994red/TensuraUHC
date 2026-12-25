package uhc.tensuraUHC.menus;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class TensuraSettingsMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public TensuraSettingsMenu(TensuraUHC main, Inventory populatedInventory) {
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
        if (current == null) return;

        if (current.getType() == Material.BARRIER) {
            main.getGuiManager().openRolesMenu(player);
            player.playSound(player.getLocation(), Sound.CLICK, 1.0f, 0.8f);
        }
    }
}
