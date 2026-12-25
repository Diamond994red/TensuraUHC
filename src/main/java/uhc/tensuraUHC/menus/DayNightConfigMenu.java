package uhc.tensuraUHC.menus;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class DayNightConfigMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public DayNightConfigMenu(TensuraUHC main, Inventory populatedInventory) {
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
        if (name.contains("Durée du cycle")) {
            if (event.isLeftClick()) main.setDayNightCycleSeconds(main.getDayNightCycleSeconds() + 60);
            else if (event.isRightClick()) main.setDayNightCycleSeconds(Math.max(60, main.getDayNightCycleSeconds() - 60));
            main.getGuiManager().openDayNightConfigMenu(player);
        } else if (name.contains("% Jour")) {
            if (event.isLeftClick()) main.setDayPercent(Math.min(95, main.getDayPercent() + 5));
            else if (event.isRightClick()) main.setDayPercent(Math.max(5, main.getDayPercent() - 5));
            main.getGuiManager().openDayNightConfigMenu(player);
        } else if (name.equals(ChatColor.RED + "Retour aux timers")) {
            main.getGuiManager().openTimersConfigMenu(player);
        }
    }
}
