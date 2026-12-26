package uhc.tensuraUHC.roles.list.SoloCamp;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.powers.IfritPower;
import uhc.tensuraUHC.roles.Role;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ShizuRole extends Role {
    // Chaque joueur Shizue a désormais son propre état isolé par son UUID
    private final Map<UUID, IfritPower> ifritPowers = new HashMap<>();
    private final Map<UUID, Integer> currentLimuleTimes = new HashMap<>();
    private final Map<UUID, Integer> totalLimuleTimes = new HashMap<>();
    private final Map<UUID, Boolean> campChangedMap = new HashMap<>();
    private final Map<UUID, Role> linkedLimuleRoles = new HashMap<>();
    private final Map<UUID, Camp> linkedLimulePreviousCamps = new HashMap<>();

    public ShizuRole(TensuraUHC main) {
        super(main, "Shizue", Camp.SOLITAIRE, "Maîtresse des flammes, vous recevez un livre Flame et Fire Aspect.\n" +
                "Ancienne héroïne légendaire, vous portez en vous le fardeau d'" + ChatColor.GOLD + "Ifrit.\n" + ChatColor.GRAY +
                "Vous possédez un lien d'âme unique avec " + ChatColor.GREEN + "Limule.\n" + ChatColor.GRAY +
                "Si vous restez 15 minutes (cumulées) à côté de lui, vous devrez alors gagner avec lui et ses alliés.");

        addPassiveEffect(PotionEffectType.FIRE_RESISTANCE, 0);
        addPassiveEffect(PotionEffectType.SPEED, 0);

        addPower("Ifrit", "Permet d'alterner entre trois états toutes les 5 minutes (2x par partie) :\n" +
                "   - Forme 1 : Force II, Résistance II, Lenteur II\n" +
                "   - Forme 2 : Faiblesse I, Speed II\n" +
                "   - Forme 3 : Brûle et donne Faiblesse aux joueurs à - de 4 blocs (sauf si Fire Resistance)");

        addEnchantBypass(Enchantment.ARROW_FIRE, 1);
        addEnchantBypass(Enchantment.FIRE_ASPECT, 1);
        addEnchantBypass(Enchantment.DAMAGE_ALL, 4);
    }

    @Override
    public void MessageAfterRole(Player sender) {

    }

    @Override
    public void giveRole(Player player) {
        UUID uuid = player.getUniqueId();

        // Nettoie uniquement les données de CE joueur
        reset(uuid);

        // Initialise son propre pouvoir Ifrit et ses compteurs
        ifritPowers.put(uuid, new IfritPower(main));
        currentLimuleTimes.put(uuid, 0);
        totalLimuleTimes.put(uuid, 0);
        campChangedMap.put(uuid, false);

        getItemsToGive().clear();

        ItemStack fAspect = new ItemStack(Material.ENCHANTED_BOOK);
        ItemStack flame = new ItemStack(Material.ENCHANTED_BOOK);

        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) fAspect.getItemMeta();
        EnchantmentStorageMeta meta2 = (EnchantmentStorageMeta) flame.getItemMeta();

        if (meta != null) {
            meta.addStoredEnchant(Enchantment.FIRE_ASPECT, 1, true);
            fAspect.setItemMeta(meta);
        }
        if (meta2 != null) {
            meta2.addStoredEnchant(Enchantment.ARROW_FIRE, 1, true);
            flame.setItemMeta(meta2);
        }

        addItem(fAspect);
        addItem(flame);
        addItem(IfritPower.createItem());

        startProximityCheck(player);
        super.giveRole(player);
    }

    @Override
    public void onEpisodeEnd(Player player) {
        if (player != null && player.isOnline()) {
            UUID uuid = player.getUniqueId();
            int time = currentLimuleTimes.getOrDefault(uuid, 0);
            player.sendMessage(ChatColor.GREEN + "Vous êtes restée " + formatTime(time) + " avec Limule cet épisode.");
            currentLimuleTimes.put(uuid, 0);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        if (!main.getRoleManager().hasRole(uuid, this)) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        if (item.getType() == Material.NETHER_STAR && (ChatColor.RED + "Ifrit").equals(item.getItemMeta().getDisplayName())) {
            event.setCancelled(true);
            IfritPower power = ifritPowers.get(uuid);
            if (power != null) {
                power.activate(player);
            }
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        UUID uuid = victim.getUniqueId();
        if (!main.getRoleManager().hasRole(uuid, this)) return;

        IfritPower power = ifritPowers.get(uuid);
        if (power != null) {
            power.reset(victim);
        }
    }

    @Override
    public void reset(UUID pl) {
        Player player = Bukkit.getPlayer(pl);

        // Restaure le camp de Limule si CE joueur Shizue l'avait basculé vers Camp.SHIZUE
        Role linkedRole = linkedLimuleRoles.remove(pl);
        Camp prevCamp = linkedLimulePreviousCamps.remove(pl);
        if (linkedRole != null && prevCamp != null) {
            linkedRole.setCamp(prevCamp);
        }

        currentLimuleTimes.remove(pl);
        totalLimuleTimes.remove(pl);
        campChangedMap.remove(pl);

        // Annule la tâche Bukkit enregistrée dans Role via cancelAllTasks(UUID)
        super.reset(pl);

        IfritPower power = ifritPowers.remove(pl);
        if (player != null && power != null) {
            power.reset(player);
        }
    }

    private void startProximityCheck(Player initialPlayer) {
        UUID playerUUID = initialPlayer.getUniqueId();

        BukkitTask proximityTask = new BukkitRunnable() {
            @Override
            public void run() {
                Player player = Bukkit.getPlayer(playerUUID);
                if (main.getRoleManager().getPlayerRole(playerUUID) != ShizuRole.this) {
                    cancel();
                    return;
                }
                if (player == null || !player.isOnline()) return;

                if (!campChangedMap.getOrDefault(playerUUID, false)) {
                    Player matchedLimule = null;
                    Role matchedLimuleRole = null;

                    for (Player nearby : player.getWorld().getPlayers()) {
                        if (nearby.equals(player)) continue;
                        if (nearby.getLocation().distanceSquared(player.getLocation()) > 15 * 15) continue;

                        Role nearbyRole = main.getRoleManager().getPlayerRole(nearby.getUniqueId());
                        if (nearbyRole != null && "Limule".equals(nearbyRole.getName())) {
                            matchedLimule = nearby;
                            matchedLimuleRole = nearbyRole;
                            break;
                        }
                    }

                    if (matchedLimule != null) {
                        int total = totalLimuleTimes.getOrDefault(playerUUID, 0) + 1;
                        int episode = currentLimuleTimes.getOrDefault(playerUUID, 0) + 1;

                        totalLimuleTimes.put(playerUUID, total);
                        currentLimuleTimes.put(playerUUID, episode);

                        if (total >= 15 * 60) {
                            campChangedMap.put(playerUUID, true);

                            if (matchedLimuleRole.getCamp() == Camp.LIMULE) {
                                setCamp(Camp.LIMULE);
                                for (Player pl : Bukkit.getOnlinePlayers()) {
                                    Role plRole = main.getRoleManager().getPlayerRole(pl.getUniqueId());
                                    if (plRole != null && plRole.getCamp() == Camp.LIMULE) {
                                        pl.sendMessage(ChatColor.GOLD + player.getName() + " (Shizue)" + ChatColor.GREEN + " est devenue votre coéquipière !");
                                    }
                                }
                                player.sendMessage(ChatColor.GREEN + "Vous n'êtes plus seule...");
                            } else if (matchedLimuleRole.getCamp() == Camp.MONSTRES) {
                                linkedLimuleRoles.put(playerUUID, matchedLimuleRole);
                                linkedLimulePreviousCamps.put(playerUUID, matchedLimuleRole.getCamp());

                                setCamp(Camp.SHIZUE);
                                matchedLimuleRole.setCamp(Camp.SHIZUE);
                                matchedLimule.sendMessage(ChatColor.GOLD + player.getName() + " (Shizue)" + ChatColor.GREEN + " est devenue votre seule coéquipière !");
                                player.sendMessage(ChatColor.GREEN + "Vous n'êtes plus seule...");
                            }
                        }
                    }
                }
            }
        }.runTaskTimer(main, 0L, 20L);

        addTask(playerUUID, "ShizueLimule", proximityTask);
    }
}
