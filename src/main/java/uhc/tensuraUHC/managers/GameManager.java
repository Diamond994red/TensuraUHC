package uhc.tensuraUHC.managers;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.roles.Role;
import uhc.tensuraUHC.roles.list.ClownsCamp.ClaymanRole;
import uhc.tensuraUHC.roles.list.MonstersCamp.LimuleRole;
import uhc.tensuraUHC.scenarios.Scenario;
import uhc.tensuraUHC.scenarios.list.MasterLevelScenario;

import java.util.*;

public class GameManager {

    private final TensuraUHC main;
    private BukkitRunnable gameTask;

    private int currentEpisode = 1;
    private int secondsInEpisode = 0;
    private int totalGameSeconds = 0;

    private boolean noDamageCleared = false;
    private boolean pvpActive = false;
    private boolean finalHealDone = false;
    private boolean rolesDistributed = false;
    private boolean roleRevealed = false;

    private final List<UUID> activePlayers = new ArrayList<>();

    public GameManager(TensuraUHC main) {
        this.main = main;
    }

    public void setRolesRevealed(boolean revealed) {
        this.roleRevealed = revealed;
    }

    public boolean isRolesRevealed() {
        return roleRevealed;
    }

    public int getTotalAlivePlayers() {
        if (!roleRevealed) {
            return Bukkit.getOnlinePlayers().size();
        }
        int alive = 0;
        for (UUID uuid : activePlayers) {
            if (main.getRoleManager().hasRole(uuid)) {
                alive++;
            }
        }
        return alive;
    }

    public void addActivePlayer(UUID player) {
        if (!activePlayers.contains(player)) {
            activePlayers.add(player);
        }
    }

    public List<UUID> getActivePlayers() {
        return activePlayers;
    }

    public void removeActivePlayer(UUID player) {
        activePlayers.remove(player);
    }

    public void startGame() {
        if (main.getGameWorld() == null) {
            main.createGameWorld();
        }

        // 1. Arrêt du timer précédent
        cancelTask();

        // 2. Réinitialisation globale de l'état du jeu
        main.resetMinedDiamonds();
        main.getKills().clear();
        main.getNoDamagePlayers().clear();
        main.getNoFallPlayer().clear();

        main.setGameStarted(true);
        main.setMeetupActive(false);

        this.currentEpisode = 1;
        this.secondsInEpisode = 0;
        this.totalGameSeconds = 0;
        this.noDamageCleared = false;
        this.pvpActive = false;
        this.finalHealDone = false;
        this.rolesDistributed = false;
        this.roleRevealed = false;

        // 3. Réinitialisation des rôles
        for (Role role : main.getRoleManager().getRoles()) {
            role.reset(null);
        }
        main.getRoleManager().getPlayerRoles().clear();
        main.getRoleManager().getcurrentPlayerRoles().clear();

        World world = main.getGameWorld();
        main.getBorderManager().setupInitialBorder(world);

        Location spawn = new Location(world, 0.5, world.getHighestBlockYAt(0, 0) + 2, 0.5);

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.getInventory().clear();
            p.getInventory().setArmorContents(null);
            p.setGameMode(GameMode.SURVIVAL);
            p.setMaxHealth(20.0);
            p.setHealth(20.0);
            p.setFoodLevel(20);

            for (PotionEffect effect : p.getActivePotionEffects()) {
                p.removePotionEffect(effect.getType());
            }

            p.teleport(spawn);
            main.getNoDamagePlayers().add(p.getUniqueId());

            if (main.getStarterKit() != null) {
                p.getInventory().setContents(main.getStarterKit());
            }
            if (main.getStarterArmor() != null) {
                p.getInventory().setArmorContents(main.getStarterArmor());
            }

            p.updateInventory();
        }

        // Scénarios au démarrage (hors boucle joueur pour éviter les appels répétés)
        Scenario masterLevel = main.getScenarioManager().getScenario("MasterLevel");
        if (masterLevel != null && masterLevel.isEnabled() && masterLevel instanceof MasterLevelScenario) {
            ((MasterLevelScenario) masterLevel).applyToAll();
        }

        Scenario catEyes = main.getScenarioManager().getScenario("CatEyes");
        if (catEyes != null && catEyes.isEnabled()) {
            catEyes.setEnabled(true);
        }

        Bukkit.broadcastMessage(ChatColor.GOLD + "=================================");
        Bukkit.broadcastMessage(ChatColor.GREEN + "   La partie " + main.getGameName() + " commence !");
        Bukkit.broadcastMessage(ChatColor.YELLOW + "   Épisode 1 - Début du minage");
        Bukkit.broadcastMessage(ChatColor.GOLD + "=================================");

        startLoop();
    }

    private void startLoop() {
        cancelTask();

        activePlayers.clear();
        for (Player player : Bukkit.getOnlinePlayers()) {
            GameMode mode = player.getGameMode();
            if (mode == GameMode.SURVIVAL || mode == GameMode.ADVENTURE || mode == GameMode.CREATIVE) {
                activePlayers.add(player.getUniqueId());
            }
        }

        gameTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!main.isGameStarted()) {
                    cancel();
                    return;
                }

                secondsInEpisode++;
                totalGameSeconds++;

                if (!noDamageCleared && totalGameSeconds >= 60) {
                    noDamageCleared = true;
                    main.getNoDamagePlayers().clear();
                    Bukkit.broadcastMessage(ChatColor.RED + "[TensuraUHC] Les dégâts sont désormais ACTIFS !");
                }

                if (!pvpActive && totalGameSeconds >= main.GetPvpTime()) {
                    pvpActive = true;
                    Bukkit.broadcastMessage(ChatColor.RED + "[TensuraUHC] Le PvP est désormais ACTIF !");
                }

                if (!finalHealDone && totalGameSeconds >= main.GetFinalHealTime()) {
                    finalHealDone = true;
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        player.setHealth(player.getMaxHealth());
                    }
                    Bukkit.broadcastMessage(ChatColor.GOLD + "[TensuraUHC] " + ChatColor.GREEN + "Final Heal ! Tous les joueurs ont été soignés !");
                }

                if (!rolesDistributed && totalGameSeconds >= main.GetRoleTime()) {
                    rolesDistributed = true;
                    main.getRoleManager().distributeRoles(activePlayers);
                    setRolesRevealed(true);
                }

                if (!main.isMeetupActive() && totalGameSeconds >= main.getMeetupTime()) {
                    main.setMeetupActive(true);
                    Bukkit.broadcastMessage(ChatColor.GOLD + "[TensuraUHC] " + ChatColor.RED + "Le Meetup est actif !");
                    main.getBorderManager().startBorderShrink(main.getGameWorld());
                }

                if (secondsInEpisode >= main.getEpisodeLengthSeconds()) {
                    secondsInEpisode = 0;
                    currentEpisode++;
                    Bukkit.broadcastMessage(ChatColor.GOLD + "=================================");
                    Bukkit.broadcastMessage(ChatColor.YELLOW + "   Début de l'Épisode " + currentEpisode);
                    Bukkit.broadcastMessage(ChatColor.GOLD + "=================================");
                    for (Map.Entry<UUID, Role> entry : main.getRoleManager().getPlayerRoles().entrySet()) {
                        UUID uuid = entry.getKey();
                        Role role = entry.getValue();
                        if (role == null) continue;

                        Player pl = Bukkit.getPlayer(uuid);
                        if (pl == null || !pl.isOnline() || pl.getGameMode() == GameMode.SPECTATOR) continue;

                        role.onEpisodeEnd(pl);
                    }
                }

                for (Player p : Bukkit.getOnlinePlayers()) {
                    main.getScoreboardManager().updateGameScoreboard(p);
                }
            }
        };
        gameTask.runTaskTimer(main, 20L, 20L);
    }

    public void stopGame(boolean finished) {
        cancelTask();
        ClaymanRole.clearGlobalTarget();
        LimuleRole.clearGlobalDeathLocations();
        for (Role role : main.getRoleManager().getRoles()) {
            Bukkit.getLogger().info(role.getName());
            role.reset(null);
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.setMaxHealth(20.0);
            player.setHealth(20.0);
            for (PotionEffect effect : player.getActivePotionEffects()) {
                player.removePotionEffect(effect.getType());
            }
        }

        main.getRoleManager().getPlayerRoles().clear();
        main.getRoleManager().getcurrentPlayerRoles().clear();
        activePlayers.clear();

        main.setGameStarted(false);
        main.setMeetupActive(false);

        if (!finished) {
            Bukkit.broadcastMessage(ChatColor.RED + "[TensuraUHC] La partie et tous les pouvoirs ont été réinitialisés.");
        }
    }

    public void winGame(Role.Camp finalCamp) {
        cancelTask();

        Role solitaireRole = null;
        if (finalCamp == Role.Camp.SOLITAIRE) {
            for (UUID uuid : activePlayers) {
                Player p = Bukkit.getPlayer(uuid);
                if (p != null && p.isOnline() && p.getGameMode() != GameMode.SPECTATOR) {
                    Role r = main.getRoleManager().getPlayerRole(uuid);
                    if (r != null && r.getCamp() == Role.Camp.SOLITAIRE) {
                        solitaireRole = r;
                        break;
                    }
                }
            }
        }

        Map<Role.Camp, String> messagesVictoire = new EnumMap<>(Role.Camp.class);
        messagesVictoire.put(Role.Camp.LIMULE, "de Limule et ses alliés !");
        messagesVictoire.put(Role.Camp.MONSTRES, "des Monstres !");
        messagesVictoire.put(Role.Camp.HUMAINS, "des Humains !");
        messagesVictoire.put(Role.Camp.SHIZUE, "de Shizue et Limule !");
        messagesVictoire.put(Role.Camp.OCTAGRAMME, "de l'Octagramme !");
        messagesVictoire.put(Role.Camp.CLOWNS, "des Clowns !");
        if (solitaireRole != null) {
            messagesVictoire.put(Role.Camp.SOLITAIRE, "de " + solitaireRole.getName() + " !");
        } else {
            messagesVictoire.put(Role.Camp.SOLITAIRE, "en solitaire !");
        }

        String message = main.getRoleManager().getCampMessage(finalCamp, messagesVictoire);
        Bukkit.broadcastMessage(ChatColor.GOLD + "[TensuraUHC] " + ChatColor.GREEN + "Victoire " + message);
        stopGame(true);
    }

    private void cancelTask() {
        if (gameTask != null) {
            gameTask.cancel();
            gameTask = null;
        }
    }

    public int getCurrentEpisode() { return currentEpisode; }
    public int getSecondsInEpisode() { return secondsInEpisode; }
    public int getTotalGameSeconds() { return totalGameSeconds; }
    public boolean isPvpActive() { return pvpActive; }
}
