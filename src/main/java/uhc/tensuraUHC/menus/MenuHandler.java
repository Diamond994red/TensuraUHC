package uhc.tensuraUHC.menus;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryHolder;

public interface MenuHandler extends InventoryHolder {
    void onClick(InventoryClickEvent event, Player player);

    default void onClose(InventoryCloseEvent event, Player player) {}

    default boolean allowBottomClick() {
        return false;
    }

    default boolean cancelByDefault() {
        return true;
    }
}
