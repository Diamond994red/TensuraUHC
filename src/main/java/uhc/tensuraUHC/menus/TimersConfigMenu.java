package uhc.tensuraUHC.menus;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class TimersConfigMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public TimersConfigMenu(TensuraUHC main, Inventory populatedInventory) {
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
        if (name.startsWith(ChatColor.GOLD + "Durée de l'Épisode")) main.getGuiManager().openEpisodeTimerEditMenu(player);
        else if (name.startsWith(ChatColor.LIGHT_PURPLE + "Annonce des Rôles")) main.getGuiManager().openRoleTimerEditMenu(player);
        else if (name.startsWith(ChatColor.RED + "Activation du PvP")) main.getGuiManager().openPvpTimerEditMenu(player);
        else if (name.startsWith(ChatColor.GOLD + "Timer Meetup")) main.getGuiManager().openMeetupTimerEditMenu(player);
        else if (name.equals(ChatColor.YELLOW + "Cycle Jour / Nuit")) main.getGuiManager().openDayNightConfigMenu(player);
        else if (name.equals(ChatColor.RED + "Gestion de la Bordure")) main.getGuiManager().openBorderConfigMenu(player);
        else if (name.equals(ChatColor.RED + "Retour aux paramètres")) main.getGuiManager().openGameConfigMenu(player);
        else if (name.startsWith(ChatColor.GOLD + "Timer FinalHeal")) main.getGuiManager().openFinalHealTimerEditMenu(player);
    }
}
