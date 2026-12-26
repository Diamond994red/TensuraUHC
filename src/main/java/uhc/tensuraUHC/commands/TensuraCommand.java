package uhc.tensuraUHC.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.roles.Role;
import uhc.tensuraUHC.roles.list.SoloCamp.YuukiRole;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TensuraCommand implements CommandExecutor {

    private final TensuraUHC main;

    public TensuraCommand(TensuraUHC main) {
        this.main = main;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Seul un joueur peut exécuter cette commande.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "role":
            case "me":
                handleRoleCommand(player);
                break;
            case "choisir":
            case "choose":
                handleChoisirCommand(player);
                break;
            case "claim":
                handleClaimCommand(player);
                break;
            case "help":
            case "?":
                sendHelp(player);
                break;
            case "color":
                handleColorCommand(player, args);
                break;
            default:
                player.sendMessage(ChatColor.RED + "Sous-commande inconnue. Tapez /tr help pour voir la liste complète.");
                break;
        }

        return true;
    }

    private void handleColorCommand(Player sender, String[] args) {
        if (args.length == 1) {
            main.getGuiManager().openPlayerSelectMenu(sender);
            return;
        }

        List<Player> targets = new ArrayList<>();
        for (int i = 1; i < args.length; i++) {
            Player target = Bukkit.getPlayer(args[i]);
            if (target != null) {
                targets.add(target);
            } else {
                sender.sendMessage(ChatColor.RED + "Joueur introuvable : " + args[i]);
            }
        }

        if (targets.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "Aucun joueur valide spécifié.");
            return;
        }

        main.getGuiManager().openColorPickerMenu(sender, targets);
    }

    private void handleRoleCommand(Player player) {
        if (!main.isGameStarted()) {
            player.sendMessage(ChatColor.RED + "La partie n'a pas encore commencé !");
            return;
        }

        Role role = main.getRoleManager().getPlayerRole(player.getUniqueId());
        if (role == null) {
            player.sendMessage(ChatColor.RED + "Vous n'avez aucun rôle attribué.");
            return;
        }

        role.GetRoleDescription(player);
    }

    private void handleChoisirCommand(Player player) {
        UUID uuid = player.getUniqueId();
        Role playerRole = main.getRoleManager().getPlayerRole(uuid);

        if (!(playerRole instanceof YuukiRole)) {
            player.sendMessage(ChatColor.RED + "Vous ne pouvez pas exécuter cette commande.");
            return;
        }

        YuukiRole yuuki = (YuukiRole) playerRole;
        String fakeRole = yuuki.getFakeRoleName(uuid);

        if (fakeRole != null) {
            player.sendMessage(ChatColor.RED + "Vous avez déjà choisi votre rôle de façade (" + fakeRole + ") !");
            return;
        }

        main.getGuiManager().openYuukiFacadeMenu(player);
    }

    private void handleClaimCommand(Player player) {
        UUID uuid = player.getUniqueId();
        Role playerRole = main.getRoleManager().getPlayerRole(uuid);

        if (!(playerRole instanceof YuukiRole)) {
            player.sendMessage(ChatColor.RED + "Vous ne pouvez pas exécuter cette commande.");
            return;
        }

        YuukiRole yuuki = (YuukiRole) playerRole;
        List<ItemStack> powers = yuuki.getClaimedPowers(uuid);

        if (powers.isEmpty()) {
            player.sendMessage(ChatColor.RED + "Vous n'avez aucun pouvoir ou item à réclamer pour le moment.");
            return;
        }

        List<ItemStack> remaining = new ArrayList<>();
        for (ItemStack item : powers) {
            remaining.addAll(player.getInventory().addItem(item).values());
        }

        int givenCount = powers.size() - remaining.size();
        powers.clear();
        powers.addAll(remaining);

        if (givenCount > 0) {
            player.sendMessage(ChatColor.GOLD + "[Yuuki - Mammon] " + ChatColor.GREEN + "Vous avez récupéré " + givenCount + " item(s)/pouvoir(s) de vos victimes !");
        }
        if (!remaining.isEmpty()) {
            player.sendMessage(ChatColor.RED + "Inventaire plein ! " + remaining.size() + " item(s) restent à récupérer avec /tr claim.");
        }
    }

    private void sendHelp(Player player) {
        player.sendMessage(ChatColor.GOLD + "================= [ Tensura UHC ] =================");
        player.sendMessage(ChatColor.YELLOW + "/tr role " + ChatColor.GRAY + "- Affiche les informations de votre rôle et vos pouvoirs.");
        player.sendMessage(ChatColor.YELLOW + "/tr color [joueur]... " + ChatColor.GRAY + "- Colore le pseudo d'un joueur (visible uniquement par vous).");
        player.sendMessage(ChatColor.YELLOW + "/tr choisir " + ChatColor.GRAY + "- Choisit votre rôle de façade (Yuuki).");
        player.sendMessage(ChatColor.YELLOW + "/tr claim " + ChatColor.GRAY + "- Récupère les pouvoirs/items réclamés (Yuuki).");
        player.sendMessage(ChatColor.YELLOW + "/tr help " + ChatColor.GRAY + "- Affiche ce menu d'aide.");
        player.sendMessage(ChatColor.GOLD + "==================================================");
    }
}
