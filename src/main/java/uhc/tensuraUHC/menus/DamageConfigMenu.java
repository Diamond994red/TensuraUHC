package uhc.tensuraUHC.menus;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class DamageConfigMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public DamageConfigMenu(TensuraUHC main, Inventory populatedInventory) {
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
        if (name.contains("Retour")) {
            main.getGuiManager().openGameConfigMenu(player);
            return;
        }

        if (name.contains("Dégâts Critiques :")) {
            if (event.isLeftClick()) main.setCritDamageMultiplier(main.getCritDamageMultiplier() + 0.2);
            else if (event.isRightClick()) main.setCritDamageMultiplier(Math.max(1.0, main.getCritDamageMultiplier() - 0.2));
        } else if (name.contains("Force :")) {
            if (event.isLeftClick()) main.setStrengthMultiplier(main.getStrengthMultiplier() + 0.1);
            else if (event.isRightClick()) main.setStrengthMultiplier(Math.max(0.1, main.getStrengthMultiplier() - 0.1));
        } else if (name.contains("Résistance :")) {
            if (event.isLeftClick()) main.setResistanceMultiplier(main.getResistanceMultiplier() + 0.1);
            else if (event.isRightClick()) main.setResistanceMultiplier(Math.max(0.1, main.getResistanceMultiplier() - 0.1));
        } else if (name.contains("Speed :")) {
            if (event.isLeftClick()) main.setSpeedMultiplier(main.getSpeedMultiplier() + 0.1);
            else if (event.isRightClick()) main.setSpeedMultiplier(Math.max(0.1, main.getSpeedMultiplier() - 0.1));
        }
        main.getGuiManager().openDamageMenu(player);
    }
}
