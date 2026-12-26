package uhc.tensuraUHC.roles.list.MonstersCamp;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.roles.Role;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class LimuleRole extends Role {

    // État isolé par joueur pour supporter plusieurs Limule dans une même partie
    private final Map<UUID, Integer> chosenPacts = new HashMap<>();
    private final Map<UUID, Integer> predatorUsesMap = new HashMap<>();
    private final Map<UUID, Long> lastPredatorTimes = new HashMap<>();
    private final Map<UUID, Boolean> absorbingMap = new HashMap<>();

    // Lieux de mort globaux partagés entre tous les Limule
    private static final Map<Location, Long> deathLocations = new ConcurrentHashMap<>();
    private static final Set<Location> claimedDeathLocations = ConcurrentHashMap.newKeySet();

    public LimuleRole(TensuraUHC main) {
        super(main, "Limule", Camp.MONSTRES,
                "Leader charismatique capable de s'adapter et de sceller des pactes puissants.");

        addPower("Prédateur", "Absorbez l'essence d'un joueur mort à proximité pour gagner des effets permanents.");
        addPower("Pactes", "Choisissez votre voie de victoire.");
    }

    @Override
    public void MessageAfterRole(Player sender) {

    }

    @Override
    public void giveRole(Player player) {
        UUID uuid = player.getUniqueId();
        reset(uuid);
        getItemsToGive().clear();

        // 1. Création de l'item Prédateur
        ItemStack predator = new ItemStack(Material.NETHER_STAR);
        ItemMeta predatorMeta = predator.getItemMeta();
        if (predatorMeta != null) {
            predatorMeta.setDisplayName(ChatColor.RED + "Prédateur");
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "Clic droit pour absorber l'essence d'un joueur mort à proximité.");
            predatorMeta.setLore(lore);
            predator.setItemMeta(predatorMeta);
        }
        addItem(predator);

        // 2. Création de l'item Pactes
        ItemStack pact = new ItemStack(Material.CHEST);
        ItemMeta pactMeta = pact.getItemMeta();
        if (pactMeta != null) {
            pactMeta.setDisplayName(ChatColor.RED + "Pactes");
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "Choisissez votre voie de victoire.");
            pactMeta.setLore(lore);
            pact.setItemMeta(pactMeta);
        }
        addItem(pact);

        chosenPacts.put(uuid, -1);
        predatorUsesMap.put(uuid, 0);
        lastPredatorTimes.put(uuid, 0L);
        absorbingMap.put(uuid, false);

        super.giveRole(player);

        // Lancement des boucles de jeu
        startPactChoiceTimer(player);
        startProximityCheck(player);
        startDeathProximityCheck(player);
    }

    @Override
    public void onEpisodeEnd(Player player) {

    }

    // ==========================================
    // SELECTION DES PACTES & GUI
    // ==========================================
    private void startDeathProximityCheck(Player initialPlayer) {
        UUID uuid = initialPlayer.getUniqueId();
        BukkitTask actionbarTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!main.getRoleManager().hasRole(uuid, LimuleRole.this)) {
                    cancel();
                    return;
                }
                Player player = Bukkit.getPlayer(uuid);
                if (player == null || !player.isOnline()) return;

                boolean nearDeathLocation = false;
                for (Location loc : deathLocations.keySet()) {
                    if (claimedDeathLocations.contains(loc)) continue;
                    if (loc.getWorld().equals(player.getWorld()) && loc.distanceSquared(player.getLocation()) <= 10.0 * 10.0) {
                        nearDeathLocation = true;
                        break;
                    }
                }

                if (nearDeathLocation) {
                    sendActionBar(player, ChatColor.GOLD + "§l[Prédateur] " + ChatColor.GREEN + "Corps à proximité !");
                }
            }
        }.runTaskTimer(main, 0L, 10L);
        addTask(uuid, "predator", actionbarTask);
    }

    public void openPactGUI(Player player) {
        int chosenPact = chosenPacts.getOrDefault(player.getUniqueId(), -1);
        if (chosenPact != -1) return;

        Inventory gui = Bukkit.createInventory(null, 9, ChatColor.DARK_PURPLE + "Choix du Pacte");

        gui.setItem(1, createPactItem(Material.DRAGON_EGG, "Pacte 1 : Alliance avec Veldra", "Victoire : Limule & Veldra"));
        gui.setItem(3, createPactItem(Material.FEATHER, "Pacte 2 : Alliance avec Ranga", "Victoire : Limule & Ranga"));
        gui.setItem(5, createPactItem(Material.NETHER_STAR, "Pacte 3 : Alliance Trio", "Victoire : Limule, Veldra & Ranga"));
        gui.setItem(7, createPactItem(Material.SLIME_BALL, "Pacte 4 : Faction Monstres", "Victoire : Monstres de Jura"));

        player.openInventory(gui);
    }

    private ItemStack createPactItem(Material material, String name, String lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GOLD + name);
            meta.setLore(Collections.singletonList(ChatColor.GRAY + lore));
            item.setItemMeta(meta);
        }
        return item;
    }

    private void startPactChoiceTimer(Player initialPlayer) {
        UUID uuid = initialPlayer.getUniqueId();
        BukkitTask pactTimer = new BukkitRunnable() {
            int remaining = 300;

            @Override
            public void run() {
                if (!main.getRoleManager().hasRole(uuid, LimuleRole.this)) {
                    cancel();
                    return;
                }
                Player player = Bukkit.getPlayer(uuid);
                if (player == null || !player.isOnline()) return;

                if (chosenPacts.getOrDefault(uuid, -1) != -1) {
                    cancel();
                    return;
                }
                if (remaining <= 0) {
                    selectPact(player, new Random().nextInt(4) + 1);
                    cancel();
                    return;
                }
                if (remaining == 300 || remaining == 60 || remaining == 10) {
                    player.sendMessage(ChatColor.YELLOW + "[Limule] Il vous reste " + (remaining / 60) + " min "
                            + (remaining % 60) + "s pour choisir votre pacte.");
                }
                remaining--;
            }
        }.runTaskTimer(main, 0L, 20L);
        addTask(uuid, "pact", pactTimer);
    }

    public void selectPact(Player player, int pactNumber) {
        UUID uuid = player.getUniqueId();
        chosenPacts.put(uuid, pactNumber);
        player.sendMessage(ChatColor.GREEN + "Vous avez choisi le Pacte " + pactNumber + " !");

        if (pactNumber != 4) {
            setCamp(Camp.LIMULE);
            startRevealTimer(player);
        }
    }

    private void startRevealTimer(Player initialPlayer) {
        UUID uuid = initialPlayer.getUniqueId();
        BukkitTask revealTimer = new BukkitRunnable() {
            @Override
            public void run() {
                if (!main.getRoleManager().hasRole(uuid, LimuleRole.this)) {
                    cancel();
                    return;
                }
                Player player = Bukkit.getPlayer(uuid);
                if (player == null || !player.isOnline()) return;

                if (new Random().nextInt(100) < 5) {
                    Bukkit.broadcastMessage(ChatColor.RED + "[Alerte] Limule Tempest a été repéré en position X: " + player.getLocation().getBlockX());
                }
            }
        }.runTaskTimer(main, 12000L, 12000L);
        addTask(uuid, "reveal", revealTimer);
    }

    // ==========================================
    // INTERACTIONS ET UTILISATIONS
    // ==========================================

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        deathLocations.put(victim.getLocation(), System.currentTimeMillis());

        for (Player player : Bukkit.getOnlinePlayers()) {
            Role playerRole = main.getRoleManager().getPlayerRole(player.getUniqueId());
            if (playerRole != null && playerRole.getClass().equals(this.getClass())) {
                boolean sendX = new Random().nextBoolean();
                int coordinate = sendX ? victim.getLocation().getBlockX() : victim.getLocation().getBlockZ();
                String axisName = sendX ? "X" : "Z";

                player.sendMessage(ChatColor.GOLD + "[Prédateur] " + ChatColor.AQUA
                        + "Un joueur est mort ! Axe " + axisName + " : " + coordinate);
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        if (!main.getRoleManager().hasRole(uuid, this)) return;

        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        String displayName = item.getItemMeta().getDisplayName();
        if (displayName == null) return;

        if (item.getType() == Material.NETHER_STAR && displayName.equals(ChatColor.RED + "Prédateur")) {
            event.setCancelled(true);

            if (absorbingMap.getOrDefault(uuid, false)) {
                player.sendMessage(ChatColor.RED + "Vous êtes déjà en train d'absorber une cible !");
                return;
            }

            long lastTime = lastPredatorTimes.getOrDefault(uuid, 0L);
            if (System.currentTimeMillis() - lastTime < 60000L) {
                player.sendMessage(ChatColor.RED + "Prédateur est en rechargement.");
                return;
            }

            int chosenPact = chosenPacts.getOrDefault(uuid, -1);
            int maxUses = (chosenPact == 4) ? 3 : (chosenPact == 3) ? 4 : 5;
            int uses = predatorUsesMap.getOrDefault(uuid, 0);
            if (uses >= maxUses) {
                player.sendMessage(ChatColor.RED + "Vous avez atteint la limite d'utilisations de Prédateur.");
                return;
            }

            for (Map.Entry<Location, Long> entry : deathLocations.entrySet()) {
                Location loc = entry.getKey();
                if (claimedDeathLocations.contains(loc)) continue;
                if (loc.getWorld().equals(player.getWorld()) && loc.distanceSquared(player.getLocation()) <= 5.0 * 5.0) {
                    startPredatorAbsorption(player, loc);
                    break;
                }
            }
        }

        if (item.getType() == Material.CHEST && displayName.equals(ChatColor.RED + "Pactes")) {
            event.setCancelled(true);
            openPactGUI(player);
        }
    }

    private void startPredatorAbsorption(Player initialPlayer, Location deathLoc) {
        if (!claimedDeathLocations.add(deathLoc)) {
            initialPlayer.sendMessage(ChatColor.RED + "Un autre Limule est déjà en train d'absorber ce corps !");
            return;
        }

        UUID uuid = initialPlayer.getUniqueId();
        absorbingMap.put(uuid, true);
        initialPlayer.sendMessage(ChatColor.GREEN + "Absorption en cours... Ne bougez pas pendant 20 secondes !");

        BukkitTask absorptionTask = new BukkitRunnable() {
            int timer = 20;
            final Location startLoc = initialPlayer.getLocation().clone();

            @Override
            public void run() {
                Player player = Bukkit.getPlayer(uuid);
                if (player == null || !player.isOnline() || !main.getRoleManager().hasRole(uuid, LimuleRole.this)) {
                    claimedDeathLocations.remove(deathLoc);
                    absorbingMap.put(uuid, false);
                    cancel();
                    return;
                }

                if (player.getLocation().distanceSquared(startLoc) > 0.5 * 0.5) {
                    player.sendMessage(ChatColor.RED + "Absorption annulée : vous avez bougé !");
                    claimedDeathLocations.remove(deathLoc);
                    absorbingMap.put(uuid, false);
                    cancel();
                    return;
                }

                if (timer <= 0) {
                    int uses = predatorUsesMap.getOrDefault(uuid, 0) + 1;
                    predatorUsesMap.put(uuid, uses);
                    deathLocations.remove(deathLoc);
                    claimedDeathLocations.remove(deathLoc);
                    applyPredatorBuffs(player, uses);

                    player.sendMessage(ChatColor.GOLD + "[Prédateur] " + ChatColor.GREEN + "Compétence réussie.");
                    lastPredatorTimes.put(uuid, System.currentTimeMillis());
                    absorbingMap.put(uuid, false);
                    cancel();
                    return;
                }
                timer--;
            }
        }.runTaskTimer(main, 0L, 20L);
        addTask(uuid, "predatorAbso", absorptionTask);
    }

    private void applyPredatorBuffs(Player player, int uses) {
        getPassiveEffects().clear();

        switch (uses) {
            case 1:
                addPassiveEffect(PotionEffectType.SPEED, 0);
                break;
            case 2:
                addPassiveEffect(PotionEffectType.SPEED, 0);
                addPassiveEffect(PotionEffectType.DAMAGE_RESISTANCE, 0);
                break;
            case 3:
                addPassiveEffect(PotionEffectType.SPEED, 0);
                addPassiveEffect(PotionEffectType.DAMAGE_RESISTANCE, 0);
                addPassiveEffect(PotionEffectType.INCREASE_DAMAGE, 0);
                break;
            case 4:
                addPassiveEffect(PotionEffectType.SPEED, 1);
                addPassiveEffect(PotionEffectType.DAMAGE_RESISTANCE, 0);
                addPassiveEffect(PotionEffectType.INCREASE_DAMAGE, 0);
                break;
            case 5:
                addPassiveEffect(PotionEffectType.SPEED, 1);
                addPassiveEffect(PotionEffectType.DAMAGE_RESISTANCE, 1);
                addPassiveEffect(PotionEffectType.INCREASE_DAMAGE, 0);
                break;
        }

        for (PotionEffect effect : getPassiveEffects()) {
            player.addPotionEffect(effect, true);
        }
    }

    // ==========================================
    // BOOSTS DE PROXIMITÉ & GUI LISTENER
    // ==========================================

    private void startProximityCheck(Player initialPlayer) {
        UUID uuid = initialPlayer.getUniqueId();
        BukkitTask proximityTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!main.getRoleManager().hasRole(uuid, LimuleRole.this)) {
                    cancel();
                    return;
                }
                Player player = Bukkit.getPlayer(uuid);
                if (player == null || !player.isOnline()) return;

                int chosenPact = chosenPacts.getOrDefault(uuid, -1);
                boolean boostSpeed = false;
                boolean boostResist = false;
                boolean boostForce = false;

                for (Player nearby : player.getWorld().getPlayers()) {
                    if (nearby.equals(player) || nearby.getLocation().distanceSquared(player.getLocation()) > 15.0 * 15.0) continue;

                    Role nearbyRole = main.getRoleManager().getPlayerRole(nearby.getUniqueId());
                    if (nearbyRole == null) continue;

                    String roleName = nearbyRole.getName();

                    if (roleName.equals("Ranga") && (chosenPact == 2 || chosenPact == 3)) {
                        boostSpeed = true;
                    }
                    if (roleName.equals("Shizu") && chosenPact == 4) {
                        boostResist = true;
                    }
                    if (roleName.equals("Veldra") && (chosenPact == 1 || chosenPact == 3)) {
                        boostForce = true;
                    }
                }

                applyProximityEffect(player, PotionEffectType.SPEED, boostSpeed);
                applyProximityEffect(player, PotionEffectType.DAMAGE_RESISTANCE, boostResist);
                applyProximityEffect(player, PotionEffectType.INCREASE_DAMAGE, boostForce);
            }
        }.runTaskTimer(main, 0L, 40L);
        addTask(uuid, "proxiboost", proximityTask);
    }

    private void applyProximityEffect(Player player, PotionEffectType type, boolean apply) {
        if (apply) {
            player.addPotionEffect(new PotionEffect(type, 60, 0, false, false));
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(ChatColor.DARK_PURPLE + "Choix du Pacte")) return;

        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        UUID uuid = player.getUniqueId();

        if (!main.getRoleManager().hasRole(uuid, this)) return;

        ItemStack currentItem = event.getCurrentItem();
        if (currentItem == null || !currentItem.hasItemMeta()) return;

        switch (event.getSlot()) {
            case 1:
                selectPact(player, 1);
                break;
            case 3:
                selectPact(player, 2);
                break;
            case 5:
                selectPact(player, 3);
                break;
            case 7:
                selectPact(player, 4);
                break;
            default:
                return;
        }

        player.closeInventory();
    }

    @Override
    public void reset(UUID pl) {
        Player player = Bukkit.getPlayer(pl);
        super.reset(pl);

        chosenPacts.remove(pl);
        predatorUsesMap.remove(pl);
        lastPredatorTimes.remove(pl);
        absorbingMap.remove(pl);

        if (player != null && player.isOnline()) {
            for (PotionEffect effect : getPassiveEffects()) {
                player.removePotionEffect(effect.getType());
            }
        }
        getPassiveEffects().clear();
    }

    public static void clearGlobalDeathLocations() {
        deathLocations.clear();
        claimedDeathLocations.clear();
    }

    public void addTestDeathLocation(Location location) {
        deathLocations.put(location, System.currentTimeMillis());
    }
}
