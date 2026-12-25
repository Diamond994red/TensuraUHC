package uhc.tensuraUHC.menus;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class BorderConfigMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public BorderConfigMenu(TensuraUHC main, Inventory populatedInventory) {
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
        boolean isLeft = event.isLeftClick();
        boolean isRight = event.isRightClick();

        if (name.startsWith(ChatColor.GOLD + "Taille Max")) {
            if (isLeft) main.setBorderInitialSize(main.getBorderInitialSize() + 100);
            else if (isRight) main.setBorderInitialSize(Math.max(100, main.getBorderInitialSize() - 100));
            main.getGuiManager().openBorderConfigMenu(player);
        } else if (name.startsWith(ChatColor.RED + "Taille Min")) {
            if (isLeft) main.setBorderFinalSize(main.getBorderFinalSize() + 50);
            else if (isRight) main.setBorderFinalSize(Math.max(10, main.getBorderFinalSize() - 50));
            main.getGuiManager().openBorderConfigMenu(player);
        } else if (name.startsWith(ChatColor.YELLOW + "Temps de Réduction")) {
            if (isLeft) main.setBorderShrinkDuration(main.getBorderShrinkDuration() + 60);
            else if (isRight) main.setBorderShrinkDuration(Math.max(60, main.getBorderShrinkDuration() - 60));
            main.getGuiManager().openBorderConfigMenu(player);
        } else if (name.startsWith(ChatColor.AQUA + "Type :")) {
            main.setBorderInstant(!main.isBorderInstant());
            main.getGuiManager().openBorderConfigMenu(player);
        } else if (name.equals(ChatColor.RED + "Retour aux timers")) {
            main.getGuiManager().openTimersConfigMenu(player);
        }
    }
}
