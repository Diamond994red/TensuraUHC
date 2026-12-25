package uhc.tensuraUHC.menus;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class GameConfigMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public GameConfigMenu(TensuraUHC main, Inventory populatedInventory) {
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

        if (name.equals(ChatColor.GOLD + "Timers de la partie")) {
            main.getGuiManager().openTimersConfigMenu(player);
        } else if (name.equals(ChatColor.GREEN + "Inventaire de Départ")) {
            main.getGuiManager().openStarterKitEditor(player);
        } else if (name.startsWith(ChatColor.YELLOW + "Nom de la partie")) {
            player.closeInventory();
            main.setAwaitingGameNameInput(true);
            player.sendMessage(ChatColor.GOLD + "[TensuraUHC] " + ChatColor.YELLOW + "Entrez le nouveau nom de la partie dans le chat :");
        } else if (name.equals(ChatColor.RED + "Retour au menu principal")) {
            main.getGuiManager().openUHCMenu(player);
        } else if (name.startsWith(ChatColor.GOLD + "Dégâts et effets")) {
            main.getGuiManager().openDamageMenu(player);
        } else if (name.equals(ChatColor.RED + "Restriction des Objets")) {
            main.getGuiManager().openItemRestrictionMenu(player);
        } else if (name.contains("Limites de la Partie")) {
            main.getGuiManager().openLimitsConfigMenu(player);
        } else if (name.contains("Scénarios")) {
            main.getScenarioManager().openScenarioMenu(player);
        } else if (name.contains("Rôles UHC")) {
            main.getGuiManager().openRolesMenu(player);
        }
    }
}
