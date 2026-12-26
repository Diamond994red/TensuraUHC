package uhc.tensuraUHC.roles.list.HumansCamp;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.roles.Role;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KondouRole extends Role {

    // Sauvegarde du scoreboard précédent par joueur pour le restaurer au reset
    private final Map<UUID, Scoreboard> previousScoreboards = new HashMap<>();

    public KondouRole(TensuraUHC main) {
        super(main, "Kondou", Camp.HUMAINS, "Froid et calculateur, vous êtes un exécutant hors pair. " +
                "Votre capacité à percevoir l'état de vos ennemis vous permet d'achever instantanément les joueurs déjà affaiblis.");
        addPower("Vision de la vie", "Permet de voir la vie de tous les joueurs");
        addPower("Execution", "Tue les joueurs que vous touchez si ils ont moins de 2,5 coeurs");
    }

    @Override
    public void MessageAfterRole(Player sender) {

    }

    @Override
    public void giveRole(Player player) {
        UUID uuid = player.getUniqueId();
        reset(uuid);

        getItemsToGive().clear();

        previousScoreboards.put(uuid, player.getScoreboard());
        setupHealthDisplay(player);
        super.giveRole(player);
    }

    @Override
    public void onEpisodeEnd(Player player) {

    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!main.getRoleManager().hasRole(player.getUniqueId(), this)) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        if (event.getItem() == null || !event.getItem().hasItemMeta()) return;
    }

    @Override
    public void reset(UUID pl) {
        Player player = Bukkit.getPlayer(pl);
        super.reset(pl);

        Scoreboard prev = previousScoreboards.remove(pl);
        if (player != null && player.isOnline()) {
            if (prev != null) {
                player.setScoreboard(prev);
            } else if (Bukkit.getScoreboardManager() != null) {
                player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
            }
        }
    }

    /**
     * Crée un Scoreboard privé pour Kondou lui permettant d'observer
     * la vie (HP) des autres joueurs sous leur pseudo.
     */
    private void setupHealthDisplay(Player kondou) {
        if (Bukkit.getScoreboardManager() == null) return;

        Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();

        // En 1.8.8, on utilise la chaîne "health"
        Objective nameHealth = scoreboard.registerNewObjective("showHealthName", "health");
        nameHealth.setDisplaySlot(DisplaySlot.BELOW_NAME);
        nameHealth.setDisplayName(ChatColor.RED + "❤");

        kondou.setScoreboard(scoreboard);

        for (Player target : Bukkit.getOnlinePlayers()) {
            if (!target.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                nameHealth.getScore(target.getName()).setScore((int) Math.ceil(target.getHealth()));
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            Player victim = (Player) event.getEntity();
            syncHealthForKondou(victim);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerHeal(EntityRegainHealthEvent event) {
        if (event.getEntity() instanceof Player) {
            Player victim = (Player) event.getEntity();
            syncHealthForKondou(victim);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerDamaged(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        Player victim = (Player) event.getEntity();
        if (victim.isDead()) return;

        if (event instanceof EntityDamageByEntityEvent) {
            EntityDamageByEntityEvent damageByEntityEvent = (EntityDamageByEntityEvent) event;

            if (damageByEntityEvent.getDamager() instanceof Player) {
                Player damager = (Player) damageByEntityEvent.getDamager();

                if (main.getRoleManager().hasRole(damager.getUniqueId(), this)) {
                    double finalDamage = damageByEntityEvent.getFinalDamage();
                    double remainingHealth = victim.getHealth() - finalDamage;

                    if (remainingHealth <= 0) {
                        return;
                    }

                    // Exécution si la cible passe sous 5.0 HP (2.5 cœurs)
                    if (remainingHealth <= 5.0) {
                        damageByEntityEvent.setDamage(1000.0);
                    }
                }
            }
        }
    }

    /**
     * Attend 1 tick pour lire la vie réelle de la victime et met à jour le scoreboard
     * uniquement pour le joueur lié à CETTE instance de KondouRole.
     */
    private void syncHealthForKondou(Player victim) {
        Bukkit.getScheduler().runTask(main, () -> {
            if (!victim.isOnline()) return;

            int healthScore = (int) Math.ceil(victim.getHealth());
            boolean isInvisible = victim.hasPotionEffect(PotionEffectType.INVISIBILITY);

            for (Map.Entry<UUID, Scoreboard> entry : previousScoreboards.entrySet()) {
                UUID uuid = entry.getKey();
                if (!main.getRoleManager().hasRole(uuid, this)) continue;

                Player kondou = Bukkit.getPlayer(uuid);
                if (kondou != null && kondou.isOnline()) {
                    Scoreboard board = kondou.getScoreboard();
                    if (board == null) continue;

                    Objective obj = board.getObjective("showHealthName");
                    if (obj != null) {
                        if (isInvisible) {
                            board.resetScores(victim.getName());
                        } else {
                            obj.getScore(victim.getName()).setScore(healthScore);
                        }
                    }
                }
            }
        });
    }
}
