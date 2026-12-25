package uhc.tensuraUHC.menus;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;

import java.util.function.Consumer;
import java.util.function.IntSupplier;

public class TimerEditMenu implements MenuHandler {

    private final TensuraUHC main;
    private final IntSupplier getter;
    private final Consumer<Integer> setter;
    private final Consumer<Player> reopen;
    private final Inventory inventory;

    public TimerEditMenu(TensuraUHC main, IntSupplier getter, Consumer<Integer> setter,
                         Consumer<Player> reopen, Inventory populatedInventory) {
        this.main = main;
        this.getter = getter;
        this.setter = setter;
        this.reopen = reopen;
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
        if (name.equals(ChatColor.RED + "Retour aux timers")) {
            main.getGuiManager().openTimersConfigMenu(player);
            return;
        }

        int step = 0;
        if (name.contains("15 Secondes")) step = 15;
        else if (name.contains("1 Minute")) step = 60;
        else if (name.contains("10 Minutes")) step = 600;
        if (step == 0) return;

        int currentVal = getter.getAsInt();
        if (event.isLeftClick()) setter.accept(currentVal + step);
        else if (event.isRightClick()) setter.accept(Math.max(15, currentVal - step));

        reopen.accept(player);
    }
}
