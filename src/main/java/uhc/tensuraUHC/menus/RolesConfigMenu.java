package uhc.tensuraUHC.menus;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.roles.Role;

public class RolesConfigMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public RolesConfigMenu(TensuraUHC main, Inventory populatedInventory) {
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
        if (slot == 18) main.getGuiManager().openGameConfigMenu(player);
        else if (slot == 9) main.getGuiManager().openTensuraSettingsMenu(player);
        else if (slot == 17) main.getGuiManager().openRandomEventsMenu(player);
        else if (slot == 4) main.getGuiManager().openRoleCategoryMenu(player, "Camp : Solos", Role.Camp.SOLITAIRE);
        else if (slot == 12) main.getGuiManager().openRoleCategoryMenu(player, "Camp : Monstres", Role.Camp.MONSTRES);
        else if (slot == 13) main.getGuiManager().openRoleCategoryMenu(player, "Camp : Clowns", Role.Camp.CLOWNS);
        else if (slot == 14) main.getGuiManager().openRoleCategoryMenu(player, "Camp : Humains", Role.Camp.HUMAINS);
        else if (slot == 22) main.getGuiManager().openRoleCategoryMenu(player, "Camp : Octagramme", Role.Camp.OCTAGRAMME);
    }
}
