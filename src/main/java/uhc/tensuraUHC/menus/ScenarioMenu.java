package uhc.tensuraUHC.menus;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.scenarios.Scenario;

public class ScenarioMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public ScenarioMenu(TensuraUHC main, Inventory populatedInventory) {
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

        if (event.getSlot() == 26) {
            main.getGuiManager().openGameConfigMenu(player);
            return;
        }

        String displayName = ChatColor.stripColor(current.getItemMeta().getDisplayName());
        Scenario scenario = main.getScenarioManager().getScenario(displayName);

        if (scenario != null) {
            if (scenario.getName().equalsIgnoreCase("OreMagnet") && !scenario.isEnabled()) {
                Scenario cutClean = main.getScenarioManager().getScenario("CutClean");
                if (cutClean == null || !cutClean.isEnabled()) {
                    player.sendMessage(ChatColor.RED + " [TensuraUHC] Le scénario OreMagnet nécessite l'activation préalable de CutClean !");
                    return;
                }
            }
            scenario.toggle();
            main.getScenarioManager().openScenarioMenu(player);
        }
    }
}
