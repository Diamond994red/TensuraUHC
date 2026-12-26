package uhc.tensuraUHC.menus;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.roles.Role;

public class RoleCategoryMenu implements MenuHandler {

    private final TensuraUHC main;
    private final String rawTitle;
    private final Role.Camp camp;
    private final Inventory inventory;

    public RoleCategoryMenu(TensuraUHC main, String rawTitle, Role.Camp camp, Inventory populatedInventory) {
        this.main = main;
        this.rawTitle = rawTitle;
        this.camp = camp;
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
        event.setCancelled(true);

        ItemStack current = event.getCurrentItem();
        if (current == null || current.getType() == Material.AIR) return;

        if (current.getType() == Material.BARRIER) {
            main.getGuiManager().openRolesMenu(player);
            player.playSound(player.getLocation(), Sound.CLICK, 1.0f, 0.8f);
            return;
        }

        if (current.hasItemMeta() && current.getItemMeta().hasDisplayName()) {
            String rawName = ChatColor.stripColor(current.getItemMeta().getDisplayName());
            Role role = main.getRoleManager().getRoleByName(rawName);

            if (role != null) {
                int currentCount = Math.max(0, role.getCount());

                if (event.isLeftClick()) {
                    role.incrementCount();
                    player.playSound(player.getLocation(), Sound.CLICK, 1.0f, 1.5f);
                } else if (event.isRightClick()) {
                    if (currentCount > 0) {
                        role.decrementCount();
                        if (role.getCount() < 0) {
                            role.setCount(0); // sécurité si decrementCount() n'a pas de borne basse
                        }
                    }
                    player.playSound(player.getLocation(), Sound.CLICK, 1.0f, 0.7f);
                }

                main.getGuiManager().openRoleCategoryMenu(player, rawTitle, camp);
            }
        }
    }
}
