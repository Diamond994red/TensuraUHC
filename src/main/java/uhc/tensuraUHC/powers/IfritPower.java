package uhc.tensuraUHC.powers;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import uhc.tensuraUHC.TensuraUHC;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class IfritPower {

    private final TensuraUHC main;
    private int usesLeft = 2;
    private boolean inUse = false;
    private int cycleGeneration = 0;

    private BukkitTask activeTask;
    private BukkitTask auraTask;

    public IfritPower(TensuraUHC main) {
        this.main = main;
    }

    public static ItemStack createItem() {
        ItemStack ifritItem = new ItemStack(Material.NETHER_STAR);
        ItemMeta ifritMeta = ifritItem.getItemMeta();
        if (ifritMeta != null) {
            ifritMeta.setDisplayName(ChatColor.RED + "Ifrit");
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "Clic droit pour déchaîner le pouvoir d'Ifrit.");
            lore.add(ChatColor.DARK_RED + "2x par partie.");
            ifritMeta.setLore(lore);
            ifritItem.setItemMeta(ifritMeta);
        }
        return ifritItem;
    }

    public void activate(Player player) {
        if (player == null || !player.isOnline()) return;

        if (usesLeft <= 0) {
            player.sendMessage(ChatColor.RED + "Vous avez déjà utilisé le pouvoir d'Ifrit 2 fois dans cette partie !");
            return;
        }
        if (inUse) {
            player.sendMessage(ChatColor.RED + "Le pouvoir d'Ifrit est déjà en cours d'utilisation !");
            return;
        }

        usesLeft--;
        startCycle(player);
    }

    private void startCycle(Player player) {
        final int formDurationTicks = 5 * 60 * 20;
        final int gen = ++cycleGeneration;
        final UUID playerUUID = player.getUniqueId();

        cancelTasksOnly();
        inUse = true;

        applyForm1(player);

        activeTask = Bukkit.getScheduler().runTaskLater(main, () -> {
            if (!isCycleValid(gen, playerUUID)) {
                finishCycleIfMatching(gen);
                return;
            }
            Player current = Bukkit.getPlayer(playerUUID);
            if (current == null || !current.isOnline() || current.isDead()) {
                finishCycleIfMatching(gen);
                return;
            }

            clearFormEffects(current);
            applyForm2(current);

            activeTask = Bukkit.getScheduler().runTaskLater(main, () -> {
                if (!isCycleValid(gen, playerUUID)) {
                    finishCycleIfMatching(gen);
                    return;
                }
                Player current2 = Bukkit.getPlayer(playerUUID);
                if (current2 == null || !current2.isOnline() || current2.isDead()) {
                    finishCycleIfMatching(gen);
                    return;
                }

                clearFormEffects(current2);
                applyForm3(current2, gen);

                activeTask = Bukkit.getScheduler().runTaskLater(main, () -> {
                    if (!isCycleValid(gen, playerUUID)) {
                        finishCycleIfMatching(gen);
                        return;
                    }
                    Player current3 = Bukkit.getPlayer(playerUUID);
                    if (current3 != null && current3.isOnline()) {
                        clearFormEffects(current3);
                        current3.sendMessage(ChatColor.GOLD + "[Ifrit] " + ChatColor.RED + "L'esprit d'Ifrit s'apaise. Le pouvoir prend fin.");
                        current3.playSound(current3.getLocation(), Sound.FIZZ, 1.0f, 0.5f);
                    }
                    finishCycleIfMatching(gen);
                }, formDurationTicks);
            }, formDurationTicks);
        }, formDurationTicks);
    }

    private boolean isCycleValid(int gen, UUID playerUUID) {
        return gen == cycleGeneration && inUse && Bukkit.getPlayer(playerUUID) != null;
    }

    private void finishCycleIfMatching(int gen) {
        if (gen != cycleGeneration) return;
        cancelAuraOnly();
        activeTask = null;
        inUse = false;
    }

    private void applyForm1(Player player) {
        player.sendMessage(ChatColor.GOLD + "[Ifrit] " + ChatColor.RED + "Forme 1 active !");
        player.playSound(player.getLocation(), Sound.ENDERDRAGON_GROWL, 1.0f, 1.0f);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 5 * 60 * 20, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 5 * 60 * 20, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 5 * 60 * 20, 1, false, false));
    }

    private void applyForm2(Player player) {
        player.sendMessage(ChatColor.GOLD + "[Ifrit] " + ChatColor.GOLD + "Forme 2 active !");
        player.playSound(player.getLocation(), Sound.WITHER_SHOOT, 1.0f, 0.8f);
        player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 5 * 60 * 20, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 5 * 60 * 20, 1, false, false));
    }

    private void applyForm3(Player player, int gen) {
        player.sendMessage(ChatColor.GOLD + "[Ifrit] " + ChatColor.DARK_RED + "Forme 3 active !");
        player.playSound(player.getLocation(), Sound.GHAST_CHARGE, 1.0f, 1.2f);

        final UUID ownerUUID = player.getUniqueId();
        cancelAuraOnly();

        auraTask = new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (gen != cycleGeneration || !inUse) {
                    cancelAuraOnly();
                    return;
                }

                Player current = Bukkit.getPlayer(ownerUUID);
                if (current == null || !current.isOnline() || current.isDead() || ticks >= 5 * 60 * 20) {
                    finishCycleIfMatching(gen);
                    return;
                }

                for (Entity entity : current.getNearbyEntities(4.0, 4.0, 4.0)) {
                    if (entity instanceof Player) {
                        Player target = (Player) entity;
                        if (target.getUniqueId().equals(ownerUUID)) continue;
                        if (target.getLocation().distanceSquared(current.getLocation()) > 4.0 * 4.0) continue;

                        if (!target.hasPotionEffect(PotionEffectType.FIRE_RESISTANCE)) {
                            target.setFireTicks(40);
                            target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 40, 0, false, false));
                        }
                    }
                }
                ticks += 10;
            }
        }.runTaskTimer(main, 0L, 10L);
    }

    public void clearFormEffects(Player player) {
        if (player == null || !player.isOnline()) return;
        player.removePotionEffect(PotionEffectType.INCREASE_DAMAGE);
        player.removePotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
        player.removePotionEffect(PotionEffectType.SLOW);
        player.removePotionEffect(PotionEffectType.WEAKNESS);
    }

    private void cancelAuraOnly() {
        if (auraTask != null) {
            auraTask.cancel();
            auraTask = null;
        }
    }

    private void cancelTasksOnly() {
        if (activeTask != null) {
            activeTask.cancel();
            activeTask = null;
        }
        cancelAuraOnly();
    }

    public void reset(Player player) {
        cycleGeneration++;
        inUse = false;
        usesLeft = 2;
        cancelTasksOnly();
        clearFormEffects(player);
    }
}