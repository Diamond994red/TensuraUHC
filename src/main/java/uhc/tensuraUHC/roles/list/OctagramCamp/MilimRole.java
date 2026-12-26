package uhc.tensuraUHC.roles.list.OctagramCamp;

import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.roles.Role;

import java.util.*;

public class MilimRole extends Role {

    private final Map<UUID, Double> furyGauge = new HashMap<>();
    private final Map<UUID, Long> bypassResiUntil = new HashMap<>();
    private final Set<UUID> globalMessageTriggered = new HashSet<>();

    public MilimRole(TensuraUHC main) {
        super(main, "Milim Nava", Camp.OCTAGRAMME,
                "Vous êtes l'un des plus anciens et puissants Rois Démons. Votre fureur augmente au combat et débloque des pouvoirs dévastateurs.");

        addPassiveEffect(PotionEffectType.INCREASE_DAMAGE, 0);
        addPassiveEffect(PotionEffectType.SPEED, 0);

        addPower("Jauge de Fureur", "+5% par coup d'épée reçu, +1% par coup d'épée donné, +1% par minute.");
        addPower("Étoile de Fureur", "Cliquez avec votre 'Étoile de Fureur' pour consommer votre jauge :\n" +
                " - 10% : Résistance I (10 sec)\n" +
                " - 25% : Vol (20 sec)\n" +
                " - 50% : Vos coups traversent la Résistance ennemie (30 sec)\n" +
                " - 75% : Résistance II (1 min)\n" +
                " - 100% : Drago-Nova (Rayon dévastateur de 10 cœurs de dégâts bruts en zone + Cécité)");
    }

    @Override
    public void MessageAfterRole(Player sender) {
    }

    @Override
    public void giveRole(Player player) {
        UUID uuid = player.getUniqueId();
        reset(uuid);
        getItemsToGive().clear();

        ItemStack furyStar = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = furyStar.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.LIGHT_PURPLE + "Étoile de Fureur");
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Clic droit : Consommer votre Fureur",
                    ChatColor.YELLOW + "Jauge actuelle : 0%"
            ));
            furyStar.setItemMeta(meta);
        }
        addItem(furyStar);

        super.giveRole(player);

        furyGauge.put(uuid, 0.0);

        // Tâche périodique (1 exécution / seconde) : +1% toutes les 60s, particules toutes les 5 min à partir de 50%
        BukkitTask task = new BukkitRunnable() {
            int secondsElapsed = 0;

            @Override
            public void run() {
                Player p = Bukkit.getPlayer(uuid);
                if (!main.getRoleManager().hasRole(uuid, MilimRole.this)) {
                    cancel();
                    return;
                }
                if (p == null || !p.isOnline()) return;

                secondsElapsed++;

                if (secondsElapsed % 60 == 0) {
                    addFury(p, 1.0);
                }

                double currentFury = furyGauge.getOrDefault(uuid, 0.0);

                if (currentFury >= 50.0 && secondsElapsed % 300 == 0) {
                    p.getWorld().spigot().playEffect(
                            p.getLocation().add(0, 1, 0),
                            Effect.WITCH_MAGIC,
                            0, 0,
                            0.5f, 0.5f, 0.5f,
                            0.1f,
                            30,
                            16
                    );
                }
            }
        }.runTaskTimer(main, 20L, 20L);

        addTask(uuid, "milim_fury_loop", task);
    }

    @Override
    public void onEpisodeEnd(Player player) {

    }

    private void addFury(Player player, double amount) {
        UUID uuid = player.getUniqueId();
        double current = furyGauge.getOrDefault(uuid, 0.0);
        double newAmount = Math.min(100.0, current + amount);
        furyGauge.put(uuid, newAmount);

        sendActionBar(player, ChatColor.LIGHT_PURPLE + "Fureur : " + String.format("%.0f", newAmount) + "%");

        if (newAmount >= 100.0 && !globalMessageTriggered.contains(uuid)) {
            globalMessageTriggered.add(uuid);
            Bukkit.broadcastMessage(ChatColor.GOLD + "================-================");
            Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "" + ChatColor.BOLD + "La colère de Milim Nava a atteint son paroxysme !");
            Bukkit.broadcastMessage(ChatColor.GOLD + "=================================");
        }

        updateItemLore(player);
    }

    private void updateItemLore(Player player) {
        UUID uuid = player.getUniqueId();
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == Material.NETHER_STAR && item.hasItemMeta()) {
                ItemMeta meta = item.getItemMeta();
                if (meta != null && meta.hasDisplayName() && meta.getDisplayName().contains("Étoile de Fureur")) {
                    double current = furyGauge.getOrDefault(uuid, 0.0);
                    meta.setLore(Arrays.asList(
                            ChatColor.GRAY + "Clic droit : Consommer votre Fureur",
                            ChatColor.YELLOW + "Jauge actuelle : " + String.format("%.0f", current) + "%"
                    ));
                    item.setItemMeta(meta);
                }
            }
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player) {
            Player victim = (Player) event.getEntity();
            if (main.getRoleManager().hasRole(victim.getUniqueId(), this)) {
                if (event.getDamager() instanceof Player) {
                    Player attacker = (Player) event.getDamager();
                    if (isSword(attacker.getItemInHand())) {
                        addFury(victim, 5.0);
                    }
                }
            }
        }

        if (event.getDamager() instanceof Player) {
            Player attacker = (Player) event.getDamager();
            UUID attackerUUID = attacker.getUniqueId();
            if (main.getRoleManager().hasRole(attackerUUID, this)) {
                if (isSword(attacker.getItemInHand())) {
                    addFury(attacker, 1.0);
                }

                if (bypassResiUntil.getOrDefault(attackerUUID, 0L) > System.currentTimeMillis()) {
                    if (event.getEntity() instanceof Player) {
                        Player victim = (Player) event.getEntity();
                        if (victim.hasPotionEffect(PotionEffectType.DAMAGE_RESISTANCE)) {
                            int amp = getResistanceAmplifier(victim);
                            double multiplier = 1.0 / (1.0 - (0.20 * (amp + 1)));
                            event.setDamage(event.getDamage() * multiplier);
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        if (!main.getRoleManager().hasRole(uuid, this)) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.NETHER_STAR || !item.hasItemMeta()) return;

        if (item.getItemMeta().getDisplayName().contains("Étoile de Fureur")) {
            event.setCancelled(true);

            double current = furyGauge.getOrDefault(uuid, 0.0);

            if (current >= 100.0) {
                furyGauge.put(uuid, 0.0);
                player.sendMessage(ChatColor.LIGHT_PURPLE + "Vous déchaînez le " + ChatColor.BOLD + "DRAGO-NOVA" + ChatColor.LIGHT_PURPLE + " !");

                Location loc = player.getLocation();
                player.getWorld().playSound(loc, Sound.EXPLODE, 2.0f, 0.5f);

                player.getWorld().spigot().playEffect(
                        loc,
                        Effect.EXPLOSION_HUGE,
                        0, 0,
                        0.0f, 0.0f, 0.0f,
                        0.0f,
                        5,
                        32
                );

                for (Entity entity : player.getNearbyEntities(8.0, 8.0, 8.0)) {
                    if (entity instanceof Player && !entity.getUniqueId().equals(uuid)) {
                        Player target = (Player) entity;
                        target.damage(10.0);
                        target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 5 * 20, 0));
                        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 5 * 20, 1));
                        target.sendMessage(ChatColor.RED + "Vous êtes frappé par le Drago-Nova de Milim !");
                    }
                }
            } else if (current >= 75.0) {
                furyGauge.put(uuid, current - 75.0);
                player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 60 * 20, 1, false, false));
                player.sendMessage(ChatColor.GREEN + "Vous utilisez 75% de Fureur : Résistance II activée pendant 1 minute !");

            } else if (current >= 50.0) {
                furyGauge.put(uuid, current - 50.0);
                bypassResiUntil.put(uuid, System.currentTimeMillis() + (30 * 1000L));
                player.sendMessage(ChatColor.GREEN + "Vous utilisez 50% de Fureur : Vos coups pénètrent la Résistance pendant 30 secondes !");

            } else if (current >= 25.0) {
                furyGauge.put(uuid, current - 25.0);

                player.setFlySpeed(0.1f);
                player.setAllowFlight(true);
                player.setFlying(true);
                player.sendMessage(ChatColor.GREEN + "Vous utilisez 25% de Fureur : Vol activé pendant 20 secondes !");

                BukkitTask flyTask = Bukkit.getScheduler().runTaskLater(main, () -> {
                    Player p = Bukkit.getPlayer(uuid);
                    if (p != null && p.isOnline() && main.getRoleManager().hasRole(uuid, MilimRole.this)) {
                        p.setFlying(false);
                        p.setAllowFlight(false);
                        p.setFlySpeed(0.1f);
                        p.sendMessage(ChatColor.RED + "L'effet de vol est terminé.");
                    }
                }, 20 * 20L);
                addTask(uuid, "milim_fly_end", flyTask);
            } else if (current >= 10.0) {
                furyGauge.put(uuid, current - 10.0);
                player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 10 * 20, 0, false, false));
                player.sendMessage(ChatColor.GREEN + "Vous utilisez 10% de Fureur : Résistance I activée pendant 10 secondes !");

            } else {
                player.sendMessage(ChatColor.RED + "Vous n'avez pas assez de Fureur (10% minimum requis).");
            }

            updateItemLore(player);
        }
    }

    private boolean isSword(ItemStack item) {
        if (item == null) return false;
        String type = item.getType().name();
        return type.endsWith("_SWORD");
    }

    private int getResistanceAmplifier(Player player) {
        for (PotionEffect effect : player.getActivePotionEffects()) {
            if (effect.getType().equals(PotionEffectType.DAMAGE_RESISTANCE)) {
                return effect.getAmplifier();
            }
        }
        return 0;
    }

    @Override
    public void reset(UUID pl) {
        Player player = Bukkit.getPlayer(pl);
        super.reset(pl);
        if (player != null && player.isOnline()) {
            player.setAllowFlight(false);
            player.setFlying(false);
            player.setFlySpeed(0.1f);
        }
        furyGauge.remove(pl);
        bypassResiUntil.remove(pl);
        globalMessageTriggered.remove(pl);
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!main.getRoleManager().hasRole(player.getUniqueId(), this)) return;
        if (player.isFlying() && player.getFlySpeed() != 0.1f) {
            player.setFlySpeed(0.1f);
        }
    }
}
