package uhc.tensuraUHC.menus;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class OreConfigMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public OreConfigMenu(TensuraUHC main, Inventory populatedInventory) {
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
        if (name.equals(ChatColor.RED + "Retour")) {
            main.getGuiManager().openWorldConfigMenu(player);
            return;
        }

        int delta = event.isLeftClick() ? 50 : (event.isRightClick() ? -50 : 0);
        if (delta == 0) return;

        if (name.contains("Diamant")) main.setDiamondPercent(clamp(main.getDiamondPercent() + delta));
        else if (name.contains("Or")) main.setGoldPercent(clamp(main.getGoldPercent() + delta));
        else if (name.contains("Fer")) main.setIronPercent(clamp(main.getIronPercent() + delta));
        else if (name.contains("Redstone")) main.setRedstonePercent(clamp(main.getRedstonePercent() + delta));
        else if (name.contains("Lapis-Lazuli")) main.setLapisPercent(clamp(main.getLapisPercent() + delta));
        else if (name.contains("Charbon")) main.setCoalPercent(clamp(main.getCoalPercent() + delta));
        else if (name.contains("Émeraude")) main.setEmeraldPercent(clamp(main.getEmeraldPercent() + delta));
        else if (name.contains("XP")) main.setXpPercent(clamp(main.getXpPercent() + delta));

        main.getGuiManager().openOreConfigMenu(player);
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(300, value));
    }
}
