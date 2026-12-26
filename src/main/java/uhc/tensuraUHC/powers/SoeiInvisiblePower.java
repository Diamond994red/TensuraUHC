package uhc.tensuraUHC.powers;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.NameTagVisibility;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import uhc.tensuraUHC.TensuraUHC;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SoeiInvisiblePower {

    private static final String FALLBACK_TEAM_NAME = "soei_invis";
    private static final Set<UUID> ACTIVE_PLAYERS = new HashSet<>();
    private static final Set<UUID> CURRENTLY_INVISIBLE = new HashSet<>();

    private final TensuraUHC main;
    private BukkitTask invisibilityTask;
    private UUID currentTargetUUID;

    public SoeiInvisiblePower(TensuraUHC main) {
        this.main = main;
    }

    public static Set<UUID> getActivePlayers() {
        return Collections.unmodifiableSet(ACTIVE_PLAYERS);
    }

    public static boolean isCurrentlyInvisible(UUID uuid) {
        return uuid != null && CURRENTLY_INVISIBLE.contains(uuid);
    }

    public static ItemStack createItem() {
        return null;
    }

    public void activate(Player player) {
        if (player == null) return;

        UUID uuid = player.getUniqueId();
        cancelTaskOnly();

        currentTargetUUID = uuid;
        ACTIVE_PLAYERS.add(uuid);
        startInvisibilityCheck(uuid);
    }

    private void startInvisibilityCheck(UUID targetUUID) {
        invisibilityTask = new BukkitRunnable() {
            boolean added = false;
            boolean removed = true;

            @Override
            public void run() {
                if (!ACTIVE_PLAYERS.contains(targetUUID) || !targetUUID.equals(currentTargetUUID)) {
                    cancel();
                    return;
                }

                Player player = Bukkit.getPlayer(targetUUID);
                if (player == null || !player.isOnline()) {
                    return;
                }

                boolean hasArmor = false;
                if (player.getEquipment() != null) {
                    for (ItemStack armorPiece : player.getEquipment().getArmorContents()) {
                        if (armorPiece != null && armorPiece.getType() != Material.AIR) {
                            hasArmor = true;
                            break;
                        }
                    }
                }

                if (!hasArmor) {
                    if (!added) {
                        added = true;
                        removed = false;

                        CURRENTLY_INVISIBLE.add(targetUUID);
                        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 99999 * 20, 0, false, false));
                        main.getNoFallPlayer().add(targetUUID);
                        hideNametag(player);
                    }
                } else {
                    if (!removed) {
                        added = false;
                        removed = true;

                        CURRENTLY_INVISIBLE.remove(targetUUID);
                        player.removePotionEffect(PotionEffectType.INVISIBILITY);
                        main.getNoFallPlayer().remove(targetUUID);
                        showNametag(player);
                    }
                }
            }
        }.runTaskTimer(main, 0L, 20L);
    }

    // --- GESTION DU NAMETAG SANS CASSER LA COULEUR TAB ---

    private void hideNametag(Player invisiblePlayer) {
        String entry = invisiblePlayer.getName();
        for (Player online : Bukkit.getOnlinePlayers()) {
            Scoreboard board = online.getScoreboard();
            Team existingTeam = board.getEntryTeam(entry);

            if (existingTeam != null) {
                // Conserve la team de couleur (ex: c_Pseudo) pour garder le TAB coloré
                existingTeam.setNameTagVisibility(NameTagVisibility.NEVER);
            } else {
                // Aucune team de couleur sur ce board : on utilise la team de repli
                Team fallback = board.getTeam(FALLBACK_TEAM_NAME);
                if (fallback == null) {
                    fallback = board.registerNewTeam(FALLBACK_TEAM_NAME);
                    fallback.setNameTagVisibility(NameTagVisibility.NEVER);
                }
                fallback.addEntry(entry);
            }
        }
    }

    private void showNametag(Player invisiblePlayer) {
        String entry = invisiblePlayer.getName();
        for (Player online : Bukkit.getOnlinePlayers()) {
            Scoreboard board = online.getScoreboard();
            Team existingTeam = board.getEntryTeam(entry);

            if (existingTeam != null) {
                if (FALLBACK_TEAM_NAME.equals(existingTeam.getName())) {
                    existingTeam.removeEntry(entry);
                } else {
                    // Restaure l'affichage du nametag tout en gardant la couleur TAB
                    existingTeam.setNameTagVisibility(NameTagVisibility.ALWAYS);
                }
            }
        }
    }

    private void cancelTaskOnly() {
        if (invisibilityTask != null) {
            invisibilityTask.cancel();
            invisibilityTask = null;
        }
    }

    public void reset(Player player) {
        cancelTaskOnly();

        UUID uuid = player != null ? player.getUniqueId() : currentTargetUUID;
        if (uuid != null) {
            ACTIVE_PLAYERS.remove(uuid);
            CURRENTLY_INVISIBLE.remove(uuid);
            main.getNoFallPlayer().remove(uuid);
        }

        if (player != null && player.isOnline()) {
            player.removePotionEffect(PotionEffectType.INVISIBILITY);
            showNametag(player);
        }

        currentTargetUUID = null;
    }
}
