package uhc.tensuraUHC.menus;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.roles.Role;
import uhc.tensuraUHC.roles.list.SoloCamp.YuukiRole;

public class YuukiFacadeMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public YuukiFacadeMenu(TensuraUHC main, Inventory populatedInventory) {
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
        if (current == null || !current.hasItemMeta() || !current.getItemMeta().hasDisplayName()) return;

        Role playerRole = main.getRoleManager().getPlayerRole(player.getUniqueId());
        if (!(playerRole instanceof YuukiRole)) {
            player.closeInventory();
            return;
        }

        YuukiRole yuuki = (YuukiRole) playerRole;
        String chosenRoleName = ChatColor.stripColor(current.getItemMeta().getDisplayName());
        Role targetRole = main.getRoleManager().getRoleByName(chosenRoleName);

        if (targetRole != null) {
            yuuki.setFakeRoleName(player.getUniqueId(), targetRole.getName());
            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0f, 1.2f);
            player.sendMessage(ChatColor.GOLD + "[Yuuki] " + ChatColor.GREEN + "Votre rôle de façade est désormais : "
                    + ChatColor.YELLOW + targetRole.getName() + ChatColor.GREEN + ".");
        }
        player.closeInventory();
    }
}
