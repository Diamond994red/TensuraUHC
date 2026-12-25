package uhc.tensuraUHC.menus;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

public class WorldConfigMenu implements MenuHandler {

    private final TensuraUHC main;
    private final Inventory inventory;

    public WorldConfigMenu(TensuraUHC main, Inventory populatedInventory) {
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
        if (name.startsWith(ChatColor.GOLD + "Taille des Grottes")) {
            if (event.isLeftClick()) main.setCaveSizePercent(Math.min(300, main.getCaveSizePercent() + 50));
            else if (event.isRightClick()) main.setCaveSizePercent(Math.max(50, main.getCaveSizePercent() - 50));
            main.getGuiManager().openWorldConfigMenu(player);
        } else if (name.equals(ChatColor.AQUA + "Réglage des Minerais")) {
            main.getGuiManager().openOreConfigMenu(player);
        } else if (name.startsWith(ChatColor.GREEN + "Biome Centre")) {
            main.getGuiManager().openWorldConfigMenu(player);
        } else if (name.equals(ChatColor.YELLOW + "Générer & Téléporter au Monde")) {
            player.closeInventory();
            main.createGameWorld();
            World world = main.getGameWorld();
            main.getBorderManager().setupInitialBorder(world);
            int borderRadius = main.getBorderInitialSize() / 2;
            main.pregenerateWorld(world, borderRadius, () -> {
                int y = world.getHighestBlockYAt(0, 0) + 10;
                player.teleport(new Location(world, 0, y, 0));
                player.setGameMode(GameMode.SPECTATOR);
                player.sendMessage(ChatColor.GREEN + "[TensuraUHC] Le monde est entièrement prêt !");
                player.sendMessage(ChatColor.GRAY + "Pour revenir au lobby, écrivez /lobby");
            });
        } else if (name.equals(ChatColor.RED + "Retour au menu principal")) {
            main.getGuiManager().openUHCMenu(player);
        }
    }
}
