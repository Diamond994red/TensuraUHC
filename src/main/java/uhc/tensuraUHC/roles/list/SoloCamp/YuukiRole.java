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
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.powers.IfritPower;
import uhc.tensuraUHC.powers.SoeiInvisiblePower;
import uhc.tensuraUHC.roles.Role;
import uhc.tensuraUHC.roles.list.MonstersCamp.SoeiRole;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class YuukiRole extends Role {

    // État isolé par UUID pour supporter plusieurs Yuuki dans une même partie
    private final Map<UUID, String> fakeRoleNames = new HashMap<>();
    private final Map<UUID, List<ItemStack>> claimedPowersMap = new HashMap<>();
    private final Map<UUID, IfritPower> stolenIfritPowers = new HashMap<>();
    private final Map<UUID, SoeiInvisiblePower> stolenSoeiPowers = new HashMap<>();

    public YuukiRole(TensuraUHC main) {
        super(main, "Yuuki", Camp.SOLITAIRE, "Expert des arts martiaux et grand manipulateur tapi dans l'ombre, vous recevez un livre Sharpness III, " +
                "et pourrez avec /tr choisir, choisir un rôle de façade parmi tous les monstres disponibles du mode de jeu.");

        addPower("Mammon", "À chaque kill que vous faites, vous obtenez les items/pouvoirs non-utilisés de vos victimes (récupérables avec /tr claim). " +
                "S'il n'en avait pas, vous récupérerez 1 demi-coeur permanent.");
    }

    @Override
    public void giveRole(Player player) {
        UUID uuid = player.getUniqueId();
        reset(uuid);

        claimedPowersMap.put(uuid, new ArrayList<>());
        getItemsToGive().clear();

        // --- Livre Sharpness III ---
        ItemStack sharp = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) sharp.getItemMeta();

        if (meta != null) {
            meta.addStoredEnchant(Enchantment.DAMAGE_ALL, 3, true);
            sharp.setItemMeta(meta);
        }

        addEnchantBypass(Enchantment.DAMAGE_ALL, 4);
        addItem(sharp);
        super.giveRole(player);
    }

    @Override
    public void onEpisodeEnd(Player player) {

    }

    // --- POUVOIR MAMMON (Vol de pouvoirs au kill) ---
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        if (killer == null) return;
        UUID killerUUID = killer.getUniqueId();

        // Vérifie si le tueur existe et qu'il s'agit bien de CE Yuuki
        if (!main.getRoleManager().hasRole(killerUUID, this)) return;

        Role victimRole = main.getRoleManager().getPlayerRole(victim.getUniqueId());
        if (victimRole == null) return;

        killer.sendMessage(ChatColor.GOLD + "[Yuuki - Mammon] " + ChatColor.GREEN + "Vous avez volé les capacités/items de " + victim.getName() + " !");

        if (victimRole instanceof ShizuRole) {
            stolenIfritPowers.put(killerUUID, new IfritPower(main));
            claimedPowersMap.computeIfAbsent(killerUUID, k -> new ArrayList<>()).add(IfritPower.createItem());
            killer.sendMessage(ChatColor.GREEN + "Tapez /tr claim pour les récupérer.");
        } else if (victimRole instanceof SoeiRole) {
            SoeiInvisiblePower soeiPower = new SoeiInvisiblePower(main);
            stolenSoeiPowers.put(killerUUID, soeiPower);
            soeiPower.activate(killer);
            killer.sendMessage(ChatColor.GREEN + "Vous pouvez maintenant vous mettre invisible en enlevant votre armure.");
        } else {
            // Gains de santé passifs si aucun pouvoir volé
            killer.setMaxHealth(killer.getMaxHealth() + 1.0);
        }
    }

    // --- GESTION DES INTERACTIONS DU POUVOIR VOLÉ ---
    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        if (!main.getRoleManager().hasRole(uuid, this)) return;
        IfritPower stolenIfritPower = stolenIfritPowers.get(uuid);
        if (stolenIfritPower == null) return;

        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        // Activation de l'Ifrit volé par CE Yuuki
        if (item.getType() == Material.NETHER_STAR && (ChatColor.RED + "Ifrit").equals(item.getItemMeta().getDisplayName())) {
            event.setCancelled(true);
            stolenIfritPower.activate(player);
        }
    }

    // --- GETTERS & SETTERS (strictement par UUID) ---

    public String getFakeRoleName(UUID uuid) {
        return fakeRoleNames.get(uuid);
    }

    public void setFakeRoleName(UUID uuid, String fakeRoleName) {
        if (fakeRoleName == null) {
            fakeRoleNames.remove(uuid);
        } else {
            fakeRoleNames.put(uuid, fakeRoleName);
        }
    }

    public List<ItemStack> getClaimedPowers(UUID uuid) {
        return claimedPowersMap.computeIfAbsent(uuid, k -> new ArrayList<>());
    }

    @Override
    public void reset(UUID pl) {
        Player player = Bukkit.getPlayer(pl);
        super.reset(pl);

        IfritPower stolenIfritPower = stolenIfritPowers.remove(pl);
        if (stolenIfritPower != null && player != null) {
            stolenIfritPower.reset(player);
        }

        SoeiInvisiblePower stolenSoeiPower = stolenSoeiPowers.remove(pl);
        if (stolenSoeiPower != null && player != null) {
            stolenSoeiPower.reset(player);
        }

        fakeRoleNames.remove(pl);
        claimedPowersMap.remove(pl);
    }

    @Override
    public void MessageAfterRole(Player sender) {
        sender.sendMessage("Votre role de façade : " + ChatColor.GOLD + getFakeRoleName(sender.getUniqueId()));
    }
}
