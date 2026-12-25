package uhc.tensuraUHC.menus;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

import java.util.Collections;

public class PlayerSelectMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public PlayerSelectMenu(TensuraUHC main, Inventory populatedInventory) {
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
        if (current == null || current.getType() != Material.SKULL_ITEM || !current.hasItemMeta()) return;

        String targetName = ChatColor.stripColor(current.getItemMeta().getDisplayName());
        Player target = Bukkit.getPlayer(targetName);

        if (target != null) {
            player.playSound(player.getLocation(), Sound.CLICK, 1.0f, 1.0f);
            main.getGuiManager().openColorPickerMenu(player, Collections.singletonList(target));
        } else {
            player.sendMessage(ChatColor.RED + "Ce joueur n'est plus en ligne.");
            player.closeInventory();
        }
    }
}
