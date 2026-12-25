package uhc.tensuraUHC.managers;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import uhc.tensuraUHC.TensuraUHC;

public class SpeedManager {

    private final TensuraUHC main;

    public SpeedManager(TensuraUHC main) {
        this.main = main;
    }

    /**
     * Applique le multiplicateur uniquement si le joueur a déjà SPEED.
     */
    public void applyToActiveSpeed(Player player) {
        if (player == null || !player.isOnline()) return;

        PotionEffect active = getActiveSpeedEffect(player);
        if (active == null) return;

        PotionEffect scaled = scaleSpeedEffect(active);
        if (!sameEffect(active, scaled)) {
            player.removePotionEffect(PotionEffectType.SPEED);
            player.addPotionEffect(scaled, true);
        }
    }

    /**
     * À appeler quand un rôle/pouvoir/commande veut donner SPEED à un joueur.
     */
    public void grantSpeed(Player player, PotionEffect baseEffect) {
        if (player == null || !player.isOnline() || baseEffect == null) return;
        if (!baseEffect.getType().equals(PotionEffectType.SPEED)) {
            player.addPotionEffect(baseEffect, true);
            return;
        }
        player.addPotionEffect(scaleSpeedEffect(baseEffect), true);
    }

    public PotionEffect getActiveSpeedEffect(Player player) {
        for (PotionEffect effect : player.getActivePotionEffects()) {
            if (effect.getType().equals(PotionEffectType.SPEED)) {
                return effect;
            }
        }
        return null;
    }

    public PotionEffect scaleSpeedEffect(PotionEffect effect) {
        double mult = main.getSpeedMultiplier();
        int baseAmp = effect.getAmplifier();

        // Exemple : 1.0x = normal, < 1.0x réduit d'un palier si possible, > 1.2x augmente le palier
        int newAmp = baseAmp;
        if (mult < 0.8) {
            newAmp = Math.max(0, baseAmp - 1);
        } else if (mult >= 1.5) {
            newAmp = baseAmp + 1;
        }

        int duration = effect.getDuration();
        return new PotionEffect(
                PotionEffectType.SPEED,
                duration,
                newAmp,
                effect.isAmbient(),
                effect.hasParticles()
        );
    }

    private boolean sameEffect(PotionEffect a, PotionEffect b) {
        return a.getAmplifier() == b.getAmplifier()
                && a.isAmbient() == b.isAmbient()
                && a.hasParticles() == b.hasParticles();
    }

}
