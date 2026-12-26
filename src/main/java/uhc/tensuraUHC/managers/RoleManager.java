package uhc.tensuraUHC.managers;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.roles.Role;
import uhc.tensuraUHC.roles.list.ClownsCamp.ClaymanRole;
import uhc.tensuraUHC.roles.list.HumansCamp.KondouRole;
import uhc.tensuraUHC.roles.list.HumansCamp.RudraRole;
import uhc.tensuraUHC.roles.list.MonstersCamp.*;
import uhc.tensuraUHC.roles.list.OctagramCamp.MilimRole;
import uhc.tensuraUHC.roles.list.SoloCamp.*;

import java.util.*;

public class RoleManager {

    private final TensuraUHC main;
    private final List<Role> roles = new ArrayList<>();
    private final Map<UUID, Role> playerRoles = new HashMap<>();
    private final Map<UUID, Role> currentPlayerRoles = new HashMap<>();

    public RoleManager(TensuraUHC main) {
        this.main = main;
        registerRoles();
    }

    private void registerRoles() {
        // Ces instances servent de "modèles" (pour les menus, le nombre de rôles, etc.)
        // On enregistre les events UNE SEULE FOIS ici pour ne pas dupliquer les listeners
        addRole(new ShizuRole(main));
        addRole(new YuukiRole(main));
        addRole(new LimuleRole(main));
        addRole(new SoeiRole(main));
        addRole(new RudraRole(main));
        addRole(new KondouRole(main));
        addRole(new ClaymanRole(main));
        addRole(new MilimRole(main));
    }

    public void addRole(Role role) {
        roles.add(role);
    }

    /**
     * Crée une nouvelle instance indépendante d'un rôle et enregistre ses événements.
     */
    private Role createRoleInstance(Role template) {
        try {
            Role instance = template.getClass().getConstructor(TensuraUHC.class).newInstance(main);
            Bukkit.getPluginManager().registerEvents(instance, main);
            return instance;
        } catch (Exception e) {
            e.printStackTrace();
            return template; // Fallback si le constructeur n'est pas trouvé
        }
    }

    public void distributeRoles(List<UUID> players) {
        if (players == null || players.isEmpty() || roles.isEmpty()) return;

        List<Role> activePool = new ArrayList<>();
        for (Role role : roles) {
            int count = Math.max(0, role.getCount());
            for (int i = 0; i < count; i++) {
                activePool.add(role);
            }
        }

        if (activePool.isEmpty()) {
            Bukkit.broadcastMessage("§c[TensuraUHC] Aucun rôle n'a été activé dans la composition !");
            return;
        }

        List<UUID> shuffledPlayers = new ArrayList<>(players);
        Collections.shuffle(activePool);
        Collections.shuffle(shuffledPlayers);

        for (int i = 0; i < shuffledPlayers.size(); i++) {
            UUID uuid = shuffledPlayers.get(i);
            Player player = Bukkit.getPlayer(uuid);
            if (player == null || !player.isOnline()) continue;

            Role roleTemplate = activePool.get(i % activePool.size());
            // On crée une instance UNIQUE pour ce joueur
            Role uniqueRoleInstance = createRoleInstance(roleTemplate);
            assignRole(player, uniqueRoleInstance);

            double maxHealth = (uniqueRoleInstance instanceof YuukiRole) ? 26.0 : 20.0;
            player.setMaxHealth(maxHealth);
            if (player.getHealth() > maxHealth) {
                player.setHealth(maxHealth);
            }
        }
    }

    public void assignRole(Player player, Role role) {
        if (player == null || role == null) return;
        UUID uuid = player.getUniqueId();
        playerRoles.put(uuid, role);
        currentPlayerRoles.put(uuid, role);
        role.giveRole(player);
    }

    public Role getRole(UUID pl) {
        return playerRoles.get(pl);
    }

    public void removeRole(UUID player) {
        playerRoles.remove(player);
        currentPlayerRoles.remove(player);
    }

    public Role getPlayerRole(UUID player) {
        return playerRoles.get(player);
    }

    public int getAliveCampsCount(List<UUID> players) {
        if (players == null || players.isEmpty()) return 0;

        Set<Role.Camp> activeCamps = new HashSet<>();
        int solitairesCount = 0;

        for (UUID uuid : players) {
            if (uuid == null) continue;

            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline() && !p.isDead() && p.getGameMode() != GameMode.SPECTATOR) {
                Role role = playerRoles.get(uuid);
                if (role != null && role.getCamp() != null) {
                    if (role.getCamp() == Role.Camp.SOLITAIRE) {
                        solitairesCount++;
                    } else {
                        activeCamps.add(role.getCamp());
                    }
                }
            }
        }

        return activeCamps.size() + solitairesCount;
    }

    public boolean hasRole(UUID player, Role role) {
        Role currentRole = getPlayerRole(player);
        return currentRole != null && currentRole.equals(role);
    }

    public boolean hasRole(UUID player) {
        return getPlayerRole(player) != null;
    }

    public String getCampMessage(Role.Camp camp, Map<Role.Camp, String> messages) {
        if (camp == null || messages == null) return "";
        String msg = messages.get(camp);
        return msg != null ? msg : "";
    }

    public Role getRoleByName(String name) {
        for (Role role : roles) {
            if (role.getName().equalsIgnoreCase(name)) {
                return role;
            }
        }
        return null;
    }

    public List<Role> getRoles() {
        return roles;
    }

    public Map<UUID, Role> getPlayerRoles() {
        return playerRoles;
    }

    public Role.Camp FinalCamp() {
        for (UUID uuid : main.getGameManager().getActivePlayers()) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline() && !p.isDead() && p.getGameMode() != GameMode.SPECTATOR) {
                Role role = playerRoles.get(uuid);
                if (role != null && role.getCamp() != null) {
                    return role.getCamp();
                }
            }
        }
        return null;
    }

    public Map<UUID, Role> getcurrentPlayerRoles() {
        return currentPlayerRoles;
    }
}
