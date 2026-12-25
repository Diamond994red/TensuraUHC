package uhc.tensuraUHC.menus;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.utils.Misc;

public class EnchantLimitMenu implements MenuHandler {

    public enum Type { IRON, DIAMOND, BOW }

    private final TensuraUHC main;
    private final Type type;
    private final Inventory inventory;

    public EnchantLimitMenu(TensuraUHC main, Type type, Inventory populatedInventory) {
        this.main = main;
        this.type = type;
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
        int slot = event.getSlot();

        if (slot == 26) {
            main.getGuiManager().openLimitsConfigMenu(player);
            return;
        }

        if (type != Type.IRON && slot == 0) { main.getGuiManager().openIronEnchantMenu(player); return; }
        if (type != Type.BOW && slot == 4) { main.getGuiManager().openBowEnchantMenu(player); return; }
        if (type != Type.DIAMOND && slot == 8) { main.getGuiManager().openDiamondEnchantMenu(player); return; }

        int delta = event.isLeftClick() ? 1 : -1;
        if (type == Type.IRON) {
            if (slot == 10) main.setIronSharpnessMax(Misc.clamp(main.getIronSharpnessMax() + delta, 0, 5));
            else if (slot == 12) main.setIronProtectionMax(Misc.clamp(main.getIronProtectionMax() + delta, 0, 4));
            else if (slot == 14) main.setIronFireMax(Misc.clamp(main.getIronFireMax() + delta, 0, 2));
            else if (slot == 16) main.setIronKnockbackMax(Misc.clamp(main.getIronKnockbackMax() + delta, 0, 2));
            else return;
            main.getGuiManager().openIronEnchantMenu(player);
        } else if (type == Type.DIAMOND) {
            if (slot == 10) main.setDiamondSharpnessMax(Misc.clamp(main.getDiamondSharpnessMax() + delta, 0, 5));
            else if (slot == 12) main.setDiamondProtectionMax(Misc.clamp(main.getDiamondProtectionMax() + delta, 0, 4));
            else if (slot == 14) main.setDiamondFireMax(Misc.clamp(main.getDiamondFireMax() + delta, 0, 2));
            else if (slot == 16) main.setDiamondKnockbackMax(Misc.clamp(main.getDiamondKnockbackMax() + delta, 0, 2));
            else return;
            main.getGuiManager().openDiamondEnchantMenu(player);
        } else {
            if (slot == 11) main.setBowPowerMax(Misc.clamp(main.getBowPowerMax() + delta, 0, 5));
            else if (slot == 13) main.setBowFlameMax(Misc.clamp(main.getBowFlameMax() + delta, 0, 2));
            else if (slot == 15) main.setBowPunchMax(Misc.clamp(main.getBowPunchMax() + delta, 0, 2));
            else return;
            main.getGuiManager().openBowEnchantMenu(player);
        }
    }
}
