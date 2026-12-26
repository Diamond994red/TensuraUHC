package uhc.tensuraUHC.roles.list.HumansCamp;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.roles.Role;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RudraRole extends Role {

    // État isolé par joueur pour supporter plusieurs Rudra dans une même partie
    private final Map<UUID, Boolean> someoneDeadMap = new HashMap<>();

    public RudraRole(TensuraUHC main) {
        super(main, "Rudra", Camp.HUMAINS, "Empereur suprême de l'Empire d'Orient et Premier Héros, " +
                "vous tirez votre force de la survie de vos sujets.");
    }

    @Override
    public void MessageAfterRole(Player sender) {
        StringBuilder str = new StringBuilder();

        if (main.getGameManager() != null && main.getRoleManager() != null) {
            for (UUID pl : main.getGameManager().getActivePlayers()) {
                Role role = main.getRoleManager().getPlayerRole(pl);

                if (role != null && role.getCamp() == Camp.HUMAINS) {
                    Player target = Bukkit.getPlayer(pl);

                    if (target != null && target.isOnline()) {
                        str.append(" ").append(target.getName());
                    }
                }
            }
        }

        sender.sendMessage(ChatColor.AQUA + "Liste des humains : " + str);
    }

    @Override
    public void giveRole(Player player) {
        UUID uuid = player.getUniqueId();
        reset(uuid);
        getItemsToGive().clear();

        someoneDeadMap.put(uuid, true);
        startHumainLeftCheck(uuid);
        super.giveRole(player);
    }

    @Override
    public void onEpisodeEnd(Player player) {

    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!main.getRoleManager().hasRole(player.getUniqueId(), this)) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();

        if (main.getGameManager() != null && main.getGameManager().getActivePlayers().contains(victim.getUniqueId())) {
            for (UUID uuid : someoneDeadMap.keySet()) {
                if (main.getRoleManager().hasRole(uuid, this)) {
                    someoneDeadMap.put(uuid, true);
                }
            }
        }
    }

    @Override
    public void reset(UUID pl) {
        Player player = Bukkit.getPlayer(pl);
        someoneDeadMap.remove(pl);

        if (player != null && player.isOnline()) {
            player.removePotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
        }

        super.reset(pl);
    }

    void startHumainLeftCheck(UUID pl) {
        BukkitTask humanTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!main.getRoleManager().hasRole(pl, RudraRole.this)) {
                    cancel();
                    return;
                }

                Player player = Bukkit.getPlayer(pl);
                if (player == null || !player.isOnline()) {
                    return;
                }

                if (!someoneDeadMap.getOrDefault(pl, false)) {
                    return;
                }

                int humanCount = 0;

                if (main.getGameManager() != null && main.getRoleManager() != null) {
                    for (UUID pls : main.getGameManager().getActivePlayers()) {
                        Role role = main.getRoleManager().getPlayerRole(pls);
                        if (role != null && role.getCamp() == Camp.HUMAINS) {
                            humanCount++;
                        }
                    }
                }

                // Retire l'ancienne Résistance uniquement pour CE Rudra
                player.removePotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
                getPassiveEffects().clear();

                if (humanCount > 0) {
                    int cappedCount = Math.min(humanCount, 6);
                    int resLvl = cappedCount / 3;

                    addPassiveEffect(PotionEffectType.DAMAGE_RESISTANCE, resLvl);
                    for (PotionEffect effect : getPassiveEffects()) {
                        player.addPotionEffect(effect);
                    }
                }

                someoneDeadMap.put(pl, false);
            }
        }.runTaskTimer(main, 0L, 20L);
        addTask(pl, "humains", humanTask);
    }
}
