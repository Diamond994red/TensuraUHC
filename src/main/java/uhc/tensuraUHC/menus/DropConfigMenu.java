package uhc.tensuraUHC.menus;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class DropConfigMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public DropConfigMenu(TensuraUHC main, Inventory populatedInventory) {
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

        int slot = event.getSlot();
        if (slot == 18) {
            main.getGuiManager().openGameConfigMenu(player);
            return;
        }

        int delta = 0;
        if (event.isLeftClick()) delta = event.isShiftClick() ? 10 : 5;
        else if (event.isRightClick()) delta = event.isShiftClick() ? -10 : -5;
        if (delta == 0) return;

        if (slot == 10) main.setAppleDropPercent(Math.max(0, Math.min(100, main.getAppleDropPercent() + delta)));
        else if (slot == 12) main.setFlintDropPercent(Math.max(0, Math.min(100, main.getFlintDropPercent() + delta)));
        else if (slot == 14) main.setEnderPearlDropPercent(Math.max(0, Math.min(100, main.getEnderPearlDropPercent() + delta)));

        main.getGuiManager().openDropMenu(player);
    }
}
