package uhc.tensuraUHC.menus;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scoreboard.NameTagVisibility;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.powers.SoeiInvisiblePower;

import java.util.List;

public class ColorPickerMenu implements MenuHandler {

    private final TensuraUHC main;
    private final List<Player> targets;
    private final Inventory inventory;

    public ColorPickerMenu(TensuraUHC main, List<Player> targets, Inventory populatedInventory) {
        this.main = main;
        this.targets = targets;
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
        if (current == null || !current.hasItemMeta() || !current.getItemMeta().hasLore()) return;

        if (targets == null || targets.isEmpty()) {
            player.closeInventory();
            return;
        }

        String colorCode = current.getItemMeta().getLore().get(0);
        ChatColor color = ChatColor.getByChar(colorCode.replace("§", ""));

        if (player.getScoreboard() == Bukkit.getScoreboardManager().getMainScoreboard()) {
            player.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
        }
        Scoreboard personalBoard = player.getScoreboard();

        for (Player target : targets) {
            String name = target.getName();
            String safeName = name.length() > 14 ? name.substring(0, 14) : name;
            String teamName = "c_" + safeName;

            Team team = personalBoard.getTeam(teamName);
            if (team == null) {
                team = personalBoard.registerNewTeam(teamName);
            }
            team.setCanSeeFriendlyInvisibles(false);
            team.addEntry(name);
            team.setPrefix(color != null ? color.toString() : "");

            // Si la cible est actuellement invisible (sans armure), on cache son nametag en jeu
            // tout en gardant la couleur dans le TAB via le prefix.
            if (SoeiInvisiblePower.isCurrentlyInvisible(target.getUniqueId())) {
                team.setNameTagVisibility(NameTagVisibility.NEVER);
            } else {
                team.setNameTagVisibility(NameTagVisibility.ALWAYS);
            }
        }

        player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0f, 1.5f);
        player.sendMessage(ChatColor.GOLD + "[TensuraUHC] " + ChatColor.GREEN + "Couleur appliquée à "
                + targets.size() + " joueur(s).");
        player.closeInventory();
    }
}
