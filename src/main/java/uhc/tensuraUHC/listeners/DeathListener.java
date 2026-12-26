package uhc.tensuraUHC.listeners;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.managers.RoleManager;
import uhc.tensuraUHC.roles.Role;

import java.util.Random;
import java.util.UUID;

public class DeathListener implements Listener {

    private final TensuraUHC main;

    public DeathListener(TensuraUHC main) {
        this.main = main;
    }

    // Execution en priority HIGH pour laisser les Listeners de Rôles traiter les effets/conversions au préalable (NORMAL/LOW)
    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victimPlayer = event.getEntity();
        UUID victim = victimPlayer.getUniqueId();

        if (victimPlayer.getKiller() != null) {
            UUID killer = victimPlayer.getKiller().getUniqueId();
            main.getKills().put(killer, main.getKills().getOrDefault(killer, 0) + 1);
        }

        Location deathLocation = victimPlayer.getLocation();

        boolean rolesRevealed = (main.getGameManager() != null && main.getGameManager().isRolesRevealed())
                || (main.getGameManager() != null && main.getGameManager().getTotalGameSeconds() >= main.GetRoleTime());

        boolean realDeathHandled = false;

        if (rolesRevealed) {
            Role victimRole = main.getRoleManager().getPlayerRole(victim);

            boolean isConvertedToClowns = (victimRole != null && victimRole.getCamp() == Role.Camp.CLOWNS);

            if (isConvertedToClowns) {
                // Masque le message de mort global si le joueur a été converti
                event.setDeathMessage(null);
            } else {
                // Message de mort classique si le joueur n'a pas été converti
                String roleName = (victimRole != null) ? victimRole.getName() : "Inconnu";
                String campColor = (victimRole != null && victimRole.getCamp() != null) ? victimRole.getCamp().getColor().toString() : ChatColor.GRAY.toString();

                event.setDeathMessage("================-================\n    " +
                        victimPlayer.getName() + " est mort. Il était " +
                        campColor + roleName + ChatColor.WHITE +
                        ".\n=================================");

                // Retrait des rôles et des joueurs actifs uniquement en cas de vraie mort
                main.getRoleManager().removeRole(victim);
                main.getGameManager().removeActivePlayer(victim);
                realDeathHandled = true;
            }

            // Le drop de la pomme dorée est maintenu
            if (deathLocation.getWorld() != null) {
                deathLocation.getWorld().dropItemNaturally(deathLocation, new ItemStack(Material.GOLDEN_APPLE, 1));
            }
        }

        final boolean shouldCheckWin = realDeathHandled;

        Bukkit.getScheduler().runTask(main, () -> {
            Player p = Bukkit.getPlayer(victim);
            if (p == null || !p.isOnline()) {
                if (shouldCheckWin) {
                    checkWinCondition();
                }
                return;
            }

            Role currentRole = main.getRoleManager().getPlayerRole(victim);
            boolean isClown = (currentRole != null && currentRole.getCamp() == Role.Camp.CLOWNS);

            // Si le joueur est un Clown (converti), sa réapparition est gérée dans ClaymanRole
            if (isClown && rolesRevealed) {
                return;
            }

            p.spigot().respawn();

            if (!rolesRevealed) {
                World gameWorld = main.getGameWorld();
                if (gameWorld == null) {
                    gameWorld = Bukkit.getWorld("uhc_world") != null ? Bukkit.getWorld("uhc_world") : p.getWorld();
                }

                Location randomLoc = getRandomRespawnLocation(gameWorld, 0, main.getBorderManager().getCurrentBorderRadius(gameWorld));

                p.setGameMode(GameMode.SURVIVAL);
                p.setHealth(p.getMaxHealth());
                p.setFoodLevel(20);
                p.setSaturation(5.0f);
                p.teleport(randomLoc);

                p.sendMessage(ChatColor.GOLD + "[TensuraUHC] " + ChatColor.YELLOW + "Les rôles ne sont pas encore annoncés ! Vous avez réapparu à un endroit distant.");
            } else {
                p.setGameMode(GameMode.SPECTATOR);
                p.teleport(deathLocation);
                p.sendMessage(ChatColor.RED + "[TensuraUHC] Vous êtes mort ! Vous êtes désormais en mode spectateur.");

                if (shouldCheckWin) {
                    checkWinCondition();
                }
            }
        });
    }

    private void checkWinCondition() {
        if (main.getGameManager() == null || !main.isGameStarted()) return;
        if (!main.getGameManager().isRolesRevealed()) return;

        RoleManager roleManager = main.getRoleManager();
        int aliveCamps = roleManager.getAliveCampsCount(main.getGameManager().getActivePlayers());

        if (aliveCamps <= 1) {
            Role.Camp finalCamp = roleManager.FinalCamp();
            if (finalCamp != null) {
                main.getGameManager().winGame(finalCamp);
            }
        }
    }

    private Location getRandomRespawnLocation(World world, int minRadius, int maxRadius) {
        Random random = new Random();
        int distance = minRadius + random.nextInt(Math.max(1, maxRadius - minRadius));
        double angle = random.nextDouble() * 2 * Math.PI;

        int x = (int) (Math.cos(angle) * distance);
        int z = (int) (Math.sin(angle) * distance);
        int y = world.getHighestBlockYAt(x, z) + 1;

        return new Location(world, x + 0.5, y, z + 0.5);
    }
}
