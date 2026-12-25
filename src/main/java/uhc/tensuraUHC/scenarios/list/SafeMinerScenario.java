package uhc.tensuraUHC.scenarios.list;

import org.bukkit.Material;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.scenarios.Scenario;

public class SafeMinerScenario extends Scenario {

    private static final double MAX_Y = 30.0;

    public SafeMinerScenario(TensuraUHC main) {
        super(main, "SafeMiner", Material.IRON_PICKAXE,
                "Annule les dégâts de chute, feu, lave, suffocation et Creepers en dessous de la couche 30.");
    }

    private boolean isBelowMiningLayer(Player player) {
        return player.getLocation().getY() < MAX_Y;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!isEnabled()) return;
        if (!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        if (!isBelowMiningLayer(player)) return;

        EntityDamageEvent.DamageCause cause = event.getCause();

        if (cause == EntityDamageEvent.DamageCause.FALL ||
                cause == EntityDamageEvent.DamageCause.LAVA ||
                cause == EntityDamageEvent.DamageCause.FIRE ||
                cause == EntityDamageEvent.DamageCause.FIRE_TICK ||
                cause == EntityDamageEvent.DamageCause.SUFFOCATION) {

            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!isEnabled()) return;
        if (!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        if (!isBelowMiningLayer(player)) return;

        if (event.getDamager() instanceof Creeper) {
            event.setCancelled(true);
        }
    }
}
