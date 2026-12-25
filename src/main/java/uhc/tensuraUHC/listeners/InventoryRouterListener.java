package uhc.tensuraUHC.listeners;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.menus.MenuHandler;

public class InventoryRouterListener implements Listener {

    private final TensuraUHC main;

    public InventoryRouterListener(TensuraUHC main) {
        this.main = main;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getWhoClicked();

        Inventory top = event.getView().getTopInventory();
        InventoryHolder holder = (top != null) ? top.getHolder() : null;

        if (!(holder instanceof MenuHandler)) {
            // Inventaire non géré par le plugin (coffres vanilla, etc.)
            if (!main.isGameStarted() && player.getGameMode() != GameMode.CREATIVE) {
                event.setCancelled(true);
            }
            return;
        }

        MenuHandler handler = (MenuHandler) holder;

        // Annulation par défaut pour tout menu custom
        event.setCancelled(true);

        // Gardes anti-duplication
        if (event.getClickedInventory() == null) {
            return;
        }
        if (event.getAction() == InventoryAction.COLLECT_TO_CURSOR || event.getClick() == ClickType.NUMBER_KEY) {
            return;
        }
        if (event.isShiftClick() && event.getClickedInventory().equals(event.getView().getBottomInventory())) {
            return;
        }

        // Ne déléguer que si le clic vise le menu (ou si le handler gère explicitement le bas)
        if (!event.getClickedInventory().equals(top)) {
            return;
        }

        handler.onClick(event, player);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onInventoryDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (top != null && top.getHolder() instanceof MenuHandler) {
            int topSize = top.getSize();
            for (int rawSlot : event.getRawSlots()) {
                if (rawSlot < topSize) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) {
            return;
        }
        Inventory top = event.getView().getTopInventory();
        if (top != null && top.getHolder() instanceof MenuHandler) {
            ((MenuHandler) top.getHolder()).onClose(event, (Player) event.getPlayer());
        }
    }
}
