package uhc.tensuraUHC.roles.list.ClownsCamp;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.roles.Role;

import java.util.*;

public class ClaymanRole extends Role implements Listener {

    private static ClaymanRole primaryInstance = null;

    // Cible unique partagée entre tous les Clayman
    private static UUID currentTargetUUID = null;

    private final Map<UUID, Long> targetCooldowns = new HashMap<>();
    private final Map<UUID, Integer> clownKillReductions = new HashMap<>();

    public ClaymanRole(TensuraUHC main) {
        super(main, "Clayman", Camp.CLOWNS,
                "Vous êtes le leader des clowns. " +
                        "Vous désignez des cibles à éliminer pour étendre votre influence et renforcer vos sbires.");

        if (primaryInstance == null) {
            primaryInstance = this;
        }

        addPassiveEffect(PotionEffectType.INCREASE_DAMAGE, 0); // Force I
        addPower("Marionnettiste (/tr clown <pseudo>)", "Désigne une cible toutes les 20 minutes. Tous les Clowns infligent +20% de dégâts et subissent -10% de dégâts face à elle.");
        addPower("Chat des Clowns (/tr clownchat <message>)", "Communiquez discrètement avec l'ensemble des membres du camp des Clowns.");
        addPower("Règne de Terreur", "Obtenez un effet de Résistance I dès que vous atteignez 3 éliminations.");
    }

    private boolean isPrimary() {
        return primaryInstance == this;
    }

    public static void clearGlobalTarget() {
        currentTargetUUID = null;
    }

    @Override
    public void MessageAfterRole(Player sender) {
        Bukkit.getScheduler().runTaskLater(main, () -> {
            sender.sendMessage(ChatColor.DARK_BLUE + "[Clowns] " + ChatColor.WHITE + "Liste des clowns :");
            for (Player p : Bukkit.getOnlinePlayers()) {
                Role role = main.getRoleManager().getRole(p.getUniqueId());
                if (role != null && role.getCamp() == Camp.CLOWNS) {
                    sender.sendMessage(ChatColor.DARK_BLUE + "- " + ChatColor.AQUA + p.getName());
                }
            }
        }, 1L);
    }

    @Override
    public void giveRole(Player player) {
        reset(player.getUniqueId());
        getItemsToGive().clear();
        super.giveRole(player);
        checkKillsForEffects(player);
    }

    @Override
    public void onEpisodeEnd(Player player) {

    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        String message = event.getMessage();
        String[] args = message.split(" ");

        // Gestion de /tr clown <pseudo> (propre à CETTE instance / CE Clayman)
        if (args[0].equalsIgnoreCase("/tr") && args.length >= 2 && args[1].equalsIgnoreCase("clown")) {
            if (!main.getRoleManager().hasRole(player.getUniqueId(), this)) return;
            event.setCancelled(true);

            // Vérifie si une cible est déjà désignée par n'importe quel Clayman
            if (currentTargetUUID != null) {
                Player existingTarget = Bukkit.getPlayer(currentTargetUUID);
                String targetName = (existingTarget != null) ? existingTarget.getName() : "un joueur";
                player.sendMessage(ChatColor.RED + "Une cible est déjà désignée (" + targetName + ") !");
                return;
            }

            if (args.length < 3) {
                player.sendMessage(ChatColor.RED + "Utilisation : /tr clown <joueur>");
                return;
            }

            long currentTime = System.currentTimeMillis();
            long lastUsed = targetCooldowns.getOrDefault(player.getUniqueId(), 0L);
            long cooldownTime = 20 * 60 * 1000L;

            if (currentTime - lastUsed < cooldownTime) {
                long remainingSeconds = (cooldownTime - (currentTime - lastUsed)) / 1000L;
                player.sendMessage(ChatColor.RED + "Vous devez attendre " + formatTime((int) remainingSeconds) + " avant de re-désigner une cible.");
                return;
            }

            Player target = Bukkit.getPlayer(args[2]);
            if (target == null || !target.isOnline()) {
                player.sendMessage(ChatColor.RED + "Joueur introuvable.");
                return;
            }

            if (target.getUniqueId().equals(player.getUniqueId())) {
                player.sendMessage(ChatColor.RED + "Vous ne pouvez pas vous désigner vous-même.");
                return;
            }

            currentTargetUUID = target.getUniqueId();
            targetCooldowns.put(player.getUniqueId(), currentTime);

            broadcastToClowns(ChatColor.DARK_BLUE + "[Clowns] " + ChatColor.GOLD + player.getName() +
                    " a désigné " + ChatColor.RED + target.getName() + ChatColor.GOLD + " comme cible prioritaire !");
            return;
        }

        // Gestion de /tr clownchat <message> (exécuté une seule fois via l'instance principale)
        if (isPrimary() && args[0].equalsIgnoreCase("/tr") && args.length >= 2 && args[1].equalsIgnoreCase("clownchat")) {
            event.setCancelled(true);

            Role role = main.getRoleManager().getRole(player.getUniqueId());
            if (role == null || role.getCamp() != Camp.CLOWNS) {
                player.sendMessage(ChatColor.RED + "Vous n'êtes pas un Clown pour utiliser ce chat.");
                return;
            }

            if (args.length < 3) {
                player.sendMessage(ChatColor.RED + "Utilisation : /tr clownchat <message>");
                return;
            }

            String clownMsg = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
            broadcastToClowns(ChatColor.DARK_BLUE + "[Chat Clown] " + ChatColor.AQUA + player.getName() + " : " + ChatColor.WHITE + clownMsg);
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!isPrimary() || currentTargetUUID == null) return;

        if (event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
            Player victim = (Player) event.getEntity();
            Player attacker = (Player) event.getDamager();

            if (victim.getUniqueId().equals(currentTargetUUID)) {
                Role attackerRole = main.getRoleManager().getRole(attacker.getUniqueId());
                if (attackerRole != null && attackerRole.getCamp() == Camp.CLOWNS) {
                    event.setDamage(event.getDamage() * 1.20);
                }
            }

            if (attacker.getUniqueId().equals(currentTargetUUID)) {
                Role victimRole = main.getRoleManager().getRole(victim.getUniqueId());
                if (victimRole != null && victimRole.getCamp() == Camp.CLOWNS) {
                    event.setDamage(event.getDamage() * 0.90);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        if (killer == null) return;

        UUID killerUUID = killer.getUniqueId();
        if (main.getRoleManager().hasRole(killerUUID, this)) {
            checkKillsForEffects(killer);
        }

        if (!isPrimary()) return;

        if (currentTargetUUID != null && victim.getUniqueId().equals(currentTargetUUID)) {
            Role killerRole = main.getRoleManager().getRole(killerUUID);
            if (killerRole != null && killerRole.getCamp() == Camp.CLOWNS) {
                boolean isClayman = killerRole instanceof ClaymanRole;
                int baseChance = isClayman ? 100 : 50;

                int currentReduction = clownKillReductions.getOrDefault(killerUUID, 0);
                int finalChance = Math.max(0, baseChance - currentReduction);

                clownKillReductions.put(killerUUID, currentReduction + (isClayman ? 10 : 5));

                if (new Random().nextInt(100) < finalChance) {
                    Role victimRole = main.getRoleManager().getRole(victim.getUniqueId());
                    if (victimRole != null) {
                        victimRole.setCamp(Camp.CLOWNS);

                        if (main.getGameManager() != null) {
                            main.getGameManager().addActivePlayer(victim.getUniqueId());
                        }

                        Bukkit.getScheduler().runTask(main, () -> {
                            victim.spigot().respawn();

                            World gameWorld = main.getGameWorld();
                            if (gameWorld == null) {
                                gameWorld = Bukkit.getWorld("uhc_world") != null ? Bukkit.getWorld("uhc_world") : victim.getWorld();
                            }

                            Location randomLoc = getRandomRespawnLocation(gameWorld, 0, main.getBorderManager().getCurrentBorderRadius(gameWorld));

                            victim.setGameMode(GameMode.SURVIVAL);
                            victim.setHealth(victim.getMaxHealth());
                            victim.setFoodLevel(20);
                            victim.setSaturation(5.0f);
                            victim.teleport(randomLoc);

                            victim.sendMessage(ChatColor.DARK_BLUE + "[Clowns] " + ChatColor.GOLD + "L'emprise des Clowns prend le dessus. Vous rejoignez le camp des CLOWNS et réapparaissez en jeu !");
                        });

                        broadcastToClowns(ChatColor.DARK_BLUE + "[Clowns] " + ChatColor.AQUA + victim.getName() + " a été converti(e) et a rejoint les Clowns !");
                    }
                } else {
                    broadcastToClowns(ChatColor.DARK_BLUE + "[Clowns] " + ChatColor.RED + "La tentative de conversion de " + victim.getName() + " a échoué (" + finalChance + "% de chances).");
                }

                currentTargetUUID = null;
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

    private void checkKillsForEffects(Player player) {
        if (main.getKills().getOrDefault(player.getUniqueId(), 0) >= 3) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 99999 * 20, 0, false, false));
        }
    }

    private void broadcastToClowns(String message) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            Role role = main.getRoleManager().getRole(p.getUniqueId());
            if (role != null && role.getCamp() == Camp.CLOWNS) {
                p.sendMessage(message);
            }
        }
    }

    @Override
    public void reset(UUID pl) {
        Player player = Bukkit.getPlayer(pl);
        super.reset(pl);
        if (player != null) {
            player.removePotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
        }
        targetCooldowns.remove(pl);
        clownKillReductions.remove(pl);
    }
}
