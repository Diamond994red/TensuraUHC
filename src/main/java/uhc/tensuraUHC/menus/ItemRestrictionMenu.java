package uhc.tensuraUHC.menus;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class ItemRestrictionMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public ItemRestrictionMenu(TensuraUHC main, Inventory populatedInventory) {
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
        if (current == null || current.getType() == Material.AIR) return;

        if (current.hasItemMeta() && current.getType() == Material.BARRIER
                && current.getItemMeta().getDisplayName().contains("Retour")) {
            main.getGuiManager().openGameConfigMenu(player);
            return;
        }

        Material clickedMat = current.getType();
        if (clickedMat == Material.GOLDEN_APPLE && current.getDurability() == 1) {
            main.toggleNotchAppleDisabled();
        } else {
            main.toggleItemDisabled(clickedMat);
        }
        main.getGuiManager().openItemRestrictionMenu(player);
    }
}
