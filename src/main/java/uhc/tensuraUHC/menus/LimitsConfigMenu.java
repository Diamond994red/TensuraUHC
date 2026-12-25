package uhc.tensuraUHC.menus;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class LimitsConfigMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public LimitsConfigMenu(TensuraUHC main, Inventory populatedInventory) {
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

        if (current.getType() == Material.BARRIER) {
            main.getGuiManager().openGameConfigMenu(player);
            return;
        }

        int slot = event.getSlot();
        if (slot == 11) {
            main.setMaxDiamondArmorPieces(main.getMaxDiamondArmorPieces() + (event.isLeftClick() ? 1 : -1));
            main.getGuiManager().openLimitsConfigMenu(player);
        } else if (slot == 22) {
            main.setMaxMinedDiamonds(main.getMaxMinedDiamonds() + (event.isLeftClick() ? 1 : -1));
            main.getGuiManager().openLimitsConfigMenu(player);
        } else if (slot == 15) {
            main.getGuiManager().openIronEnchantMenu(player);
        } else if (slot == 4) {
            main.getGuiManager().openDropMenu(player);
        }
    }
}
