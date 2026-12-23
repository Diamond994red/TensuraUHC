package uhc.tensuraUHC.listeners.Inventory;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.managers.ScenarioManager;
import uhc.tensuraUHC.roles.Role;
import uhc.tensuraUHC.roles.list.SoloCamp.YuukiRole;
import uhc.tensuraUHC.scenarios.Scenario;
import uhc.tensuraUHC.utils.Misc;
import java.util.Collections;
import java.util.List;

public class enchant implements Listener {

    public enchant(TensuraUHC main) {
    }
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();

        if (title.contains("Enchanter") && title.contains("item en main")) {
            event.setCancelled(true);

            ItemStack current = event.getCurrentItem();
            if (current == null || !current.hasItemMeta()) return;

            ItemStack heldItem = player.getInventory().getItemInHand();
            if (heldItem == null || heldItem.getType() == Material.AIR) {
                player.sendMessage(ChatColor.RED + "Vous ne tenez aucun objet en main !");
                player.closeInventory();
                return;
            }

            String name = current.getItemMeta().getDisplayName();

            if (name.contains("Tranchant")) {
                applyEnchantment(player, heldItem, org.bukkit.enchantments.Enchantment.DAMAGE_ALL, 5, event.isLeftClick());
            } else if (name.contains("Protection")) {
                applyEnchantment(player, heldItem, org.bukkit.enchantments.Enchantment.PROTECTION_ENVIRONMENTAL, 4, event.isLeftClick());
            } else if (name.contains("Puissance")) {
                applyEnchantment(player, heldItem, org.bukkit.enchantments.Enchantment.ARROW_DAMAGE, 5, event.isLeftClick());
            } else if (name.contains("Solidité")) {
                applyEnchantment(player, heldItem, org.bukkit.enchantments.Enchantment.DURABILITY, 3, event.isLeftClick());
            } else if (name.contains("Frappe")) {
                applyEnchantment(player, heldItem, org.bukkit.enchantments.Enchantment.ARROW_KNOCKBACK, 2, event.isLeftClick());
            } else if (name.contains("Recul")) {
                applyEnchantment(player, heldItem, org.bukkit.enchantments.Enchantment.KNOCKBACK, 2, event.isLeftClick());
            } else if (name.contains("Efficacité")) {
                applyEnchantment(player, heldItem, org.bukkit.enchantments.Enchantment.DIG_SPEED, 5, event.isLeftClick());
            } else if (name.contains("Fermer")) {
                player.closeInventory();
            }

            player.updateInventory();
        }

    }
        private void applyEnchantment (Player player, ItemStack item, org.bukkit.enchantments.Enchantment enchant,
        int maxLevel, boolean isLeftClick){
            int currentLevel = item.getEnchantmentLevel(enchant);

            if (isLeftClick) {
                int newLevel = (currentLevel >= maxLevel) ? 1 : currentLevel + 1;
                item.addUnsafeEnchantment(enchant, newLevel);
                player.sendMessage(ChatColor.GOLD + "[TensuraUHC] " + ChatColor.GREEN + enchant.getName() + " défini au niveau " + newLevel);
            } else {
                item.removeEnchantment(enchant);
                player.sendMessage(ChatColor.GOLD + "[TensuraUHC] " + ChatColor.RED + enchant.getName() + " retiré de l'objet.");
            }
        }
}