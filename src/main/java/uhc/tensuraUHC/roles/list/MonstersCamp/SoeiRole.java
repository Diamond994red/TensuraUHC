package uhc.tensuraUHC.roles.list.MonstersCamp;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.powers.SoeiInvisiblePower;
import uhc.tensuraUHC.roles.Role;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class SoeiRole extends Role {

    private final Map<UUID, SoeiInvisiblePower> soeiInvisiblePowers = new HashMap<>();
    private final Map<UUID, Integer> usedThreads = new HashMap<>();
    // Liste des pièges/fils actifs sur la carte par joueur Soei
    private final Map<UUID, List<ThreadTrap>> activeTrapsByPlayer = new HashMap<>();

    public SoeiRole(TensuraUHC main) {
        super(main, "Soei", Camp.MONSTRES,
                "Ninja et espion hors-pair au service de Limule.\n" +
                        "Vous êtes invisible tant que vous ne portez aucune armure.\n" +
                        "Posez votre fil au sol pour analyser les 3 prochains joueurs qui passeront à proximité.");
        addPassiveEffect(PotionEffectType.SPEED, 0);
        addPower("Infiltration", "Vous devenez invisible lorsque vous ne portez aucune pièce d'armure.");
        addPower("Fil d'écoute", "Posez votre fil au sol pour révéler un des effets des 3 prochains joueurs s'en approchant.");
    }

    @Override
    public void MessageAfterRole(Player sender) {

    }

    @Override
    public void giveRole(Player player) {
        UUID uuid = player.getUniqueId();
        reset(uuid);
        // Vider la liste pour éviter les doublons
        getItemsToGive().clear();

        // Création de l'item Fil
        ItemStack fil = new ItemStack(Material.STRING);
        ItemMeta meta = fil.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.RED + "Fil d'écoute");
            List<String> lore = new ArrayList<>();
            meta.setLore(lore);
            fil.setItemMeta(meta);
        }
        addItem(fil);

        // Distribution de l'item et initialisation de l'état isolé
        SoeiInvisiblePower power = new SoeiInvisiblePower(main);
        soeiInvisiblePowers.put(uuid, power);
        usedThreads.put(uuid, 0);
        activeTrapsByPlayer.put(uuid, new ArrayList<>());

        power.activate(player);
        startThreadCheck(player);
        super.giveRole(player);
    }

    @Override
    public void onEpisodeEnd(Player player) {

    }

    // ==========================================
    // POSE ET GESTION DU FIL
    // ==========================================

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        if (!main.getRoleManager().hasRole(uuid, this)) return;

        ItemStack item = event.getItemInHand();
        if (item == null || item.getType() != Material.STRING || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        int used = usedThreads.getOrDefault(uuid, 0);
        if (meta.hasDisplayName() && meta.getDisplayName().equals(ChatColor.RED + "Fil d'écoute") && used <= 2) {
            Location placedLoc = event.getBlockPlaced().getLocation();
            World world = placedLoc.getWorld();
            world.getBlockAt(placedLoc).setType(Material.AIR);

            activeTrapsByPlayer.computeIfAbsent(uuid, k -> new ArrayList<>()).add(new ThreadTrap(placedLoc));
            usedThreads.put(uuid, used + 1);

            player.sendMessage(ChatColor.GREEN + "[Soei] Fil posé en X: " + placedLoc.getBlockX()
                    + " Y: " + placedLoc.getBlockY() + " Z: " + placedLoc.getBlockZ() + " !");
        }
    }

    private void startThreadCheck(Player initialPlayer) {
        UUID pl = initialPlayer.getUniqueId();
        BukkitTask threadCheckTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!main.getRoleManager().hasRole(pl, SoeiRole.this)) {
                    cancel();
                    return;
                }

                Player soeiPlayer = Bukkit.getPlayer(pl);
                if (soeiPlayer == null || !soeiPlayer.isOnline()) return;

                List<ThreadTrap> activeTraps = activeTrapsByPlayer.get(pl);
                if (activeTraps == null || activeTraps.isEmpty()) return;

                Iterator<ThreadTrap> iterator = activeTraps.iterator();
                while (iterator.hasNext()) {
                    ThreadTrap trap = iterator.next();
                    Location trapLoc = trap.location;

                    for (Player target : trapLoc.getWorld().getPlayers()) {
                        // Soei ne se détecte pas lui-même
                        if (target.getUniqueId().equals(pl)) continue;

                        // Vérifie si le joueur est à 3 blocs ou moins du fil
                        if (target.getLocation().distanceSquared(trapLoc) <= 3.0 * 3.0) {
                            if (!trap.detectedPlayers.contains(target.getUniqueId())) {
                                trap.detectedPlayers.add(target.getUniqueId());
                                trap.usesLeft--;

                                // Récupération des informations du joueur
                                Collection<org.bukkit.potion.PotionEffect> activeEffects = target.getActivePotionEffects();
                                String effectStr;

                                if (!activeEffects.isEmpty()) {
                                    List<org.bukkit.potion.PotionEffect> effectsList = new ArrayList<>(activeEffects);
                                    org.bukkit.potion.PotionEffect randomEffect = effectsList.get(
                                            ThreadLocalRandom.current().nextInt(effectsList.size())
                                    );
                                    effectStr = randomEffect.getType().getName();
                                } else {
                                    effectStr = "Aucun effet";
                                }

                                // Envoi des informations à CE Soei
                                soeiPlayer.sendMessage(ChatColor.GOLD + "========== [Soei - Rapport Fil] ==========");
                                soeiPlayer.sendMessage(ChatColor.YELLOW + "Joueur repéré : " + ChatColor.WHITE + target.getName());
                                soeiPlayer.sendMessage(ChatColor.GRAY + "Effets : " + ChatColor.LIGHT_PURPLE + effectStr);
                                soeiPlayer.sendMessage(ChatColor.GOLD + "==========================================");

                                // Si le fil a atteint 3 utilisations, on le détruit
                                if (trap.usesLeft <= 0) {
                                    if (trapLoc.getBlock().getType() == Material.STRING || trapLoc.getBlock().getType() == Material.TRIPWIRE) {
                                        trapLoc.getBlock().setType(Material.AIR);
                                    }
                                    soeiPlayer.sendMessage(ChatColor.RED + "[TensuraUHC] L'un de vos fils d'infiltration a été entièrement consumé.");
                                    iterator.remove();
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }.runTaskTimer(main, 0L, 10L); // Vérification 2 fois par seconde
        addTask(pl, "filsSoei", threadCheckTask);
    }

    // ==========================================
    // CLASSE INTERNE PIÈGE
    // ==========================================

    private static class ThreadTrap {
        private final Location location;
        private int usesLeft = 3;
        private final Set<UUID> detectedPlayers = new HashSet<>();

        public ThreadTrap(Location location) {
            this.location = location;
        }
    }

    @Override
    public void reset(UUID pl) {
        Player player = Bukkit.getPlayer(pl);
        super.reset(pl);

        // Nettoyage uniquement des fils posés par CE Soei
        List<ThreadTrap> activeTraps = activeTrapsByPlayer.remove(pl);
        if (activeTraps != null) {
            for (ThreadTrap trap : activeTraps) {
                if (trap.location.getBlock().getType() == Material.STRING || trap.location.getBlock().getType() == Material.TRIPWIRE) {
                    trap.location.getBlock().setType(Material.AIR);
                }
            }
        }

        SoeiInvisiblePower power = soeiInvisiblePowers.remove(pl);
        if (power != null && player != null) {
            power.reset(player);
        }

        if (player != null && player.isOnline()) {
            player.removePotionEffect(PotionEffectType.INVISIBILITY);
        }

        usedThreads.remove(pl);
    }
}
