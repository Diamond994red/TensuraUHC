package uhc.tensuraUHC.GUIs;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import uhc.tensuraUHC.TensuraUHC;
import uhc.tensuraUHC.menus.*;
import uhc.tensuraUHC.roles.Role;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;

public class GUIManager {

    private final TensuraUHC main;

    // Conservé si d'autres classes appellent encore getPendingColorTargets(...)
    private final Map<UUID, List<Player>> pendingColorTargets = new HashMap<>();

    public GUIManager(TensuraUHC main) {
        this.main = main;
    }

    public List<Player> getPendingColorTargets(Player player) {
        return pendingColorTargets.get(player.getUniqueId());
    }

    /**
     * Crée un inventaire Bukkit lié à un MenuHandler sans recréer d'inventaire derrière.
     */
    private <T extends MenuHandler> T createHeldMenu(int size, String title, Function<Inventory, T> factory) {
        BoundInventoryHolder holderRef = new BoundInventoryHolder();
        Inventory inv = Bukkit.createInventory(holderRef, size, title);
        T menu = factory.apply(inv);
        holderRef.setDelegate(menu);
        return menu;
    }

    // 1. Menu Principal
    public void openUHCMenu(Player player) {
        MainMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Menu Principal", inv -> {
            inv.setItem(11, createItem(Material.GRASS, ChatColor.GREEN + "Configuration du Monde",
                    ChatColor.GRAY + "Gérer la map, les biomes",
                    ChatColor.GRAY + "et le taux des minerais."));

            inv.setItem(13, createItem(Material.REDSTONE_COMPARATOR, ChatColor.GOLD + "Paramètres de la Partie",
                    ChatColor.GRAY + "Configurer les timers, le nom",
                    ChatColor.GRAY + "de la partie et les règles."));

            inv.setItem(15, createItem(Material.EMERALD_BLOCK, ChatColor.GOLD + "" + ChatColor.BOLD + "Commencer la partie",
                    ChatColor.YELLOW + "Cliquez pour lancer le jeu !"));

            return new MainMenu(main, inv);
        });
        menu.open(player);
    }

    public ItemStack createCustomHead(String base64Texture, String name, String... loreLines) {
        ItemStack head = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
        SkullMeta meta = (SkullMeta) head.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));

            if (loreLines != null && loreLines.length > 0) {
                List<String> lore = new ArrayList<>();
                for (String line : loreLines) {
                    lore.add(ChatColor.translateAlternateColorCodes('&', line));
                }
                meta.setLore(lore);
            }

            String cleanBase64 = base64Texture.trim().replaceAll("\\s+", "");
            GameProfile profile = new GameProfile(UUID.randomUUID(), null);
            profile.getProperties().put("textures", new Property("textures", cleanBase64));

            try {
                Field profileField = meta.getClass().getDeclaredField("profile");
                profileField.setAccessible(true);
                profileField.set(meta, profile);
            } catch (Exception e) {
                e.printStackTrace();
            }

            head.setItemMeta(meta);
        }
        return head;
    }

    // 2. Paramètres de la Partie
    public void openGameConfigMenu(Player player) {
        GameConfigMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Paramètres de la Partie", gui -> {
            gui.setItem(4, createItem(Material.BOOK, ChatColor.AQUA + "Scénarios",
                    ChatColor.GRAY + "Configurer les règles de jeu",
                    ChatColor.GRAY + "et options complémentaires."));

            gui.setItem(10, createItem(Material.WATCH, ChatColor.GOLD + "Timers de la partie",
                    ChatColor.GRAY + "Ajuster la durée des épisodes,",
                    ChatColor.GRAY + "des rôles et du PvP."));

            gui.setItem(11, createItem(Material.ANVIL, ChatColor.GOLD + "Limites de la Partie",
                    ChatColor.GRAY + "Définir la limite d'armure en diamant",
                    ChatColor.GRAY + "et le quota de minerais minés."));

            gui.setItem(12, createItem(Material.CHEST, ChatColor.GREEN + "Inventaire de Départ",
                    ChatColor.GRAY + "Définir les objets donnés à",
                    ChatColor.GRAY + "tous les joueurs au lancement."));

            gui.setItem(14, createItem(Material.NAME_TAG, ChatColor.YELLOW + "Nom de la partie : " + ChatColor.WHITE + main.getGameName(),
                    ChatColor.GRAY + "Cliquez pour modifier le nom dans le chat."));

            ItemStack damageItem = new ItemStack(Material.DIAMOND_SWORD);
            ItemMeta critMeta = damageItem.getItemMeta();
            if (critMeta != null) {
                critMeta.setDisplayName(ChatColor.GOLD + "Dégâts et effets");
                critMeta.setLore(Arrays.asList(
                        ChatColor.GRAY + "Modification des critiques,",
                        ChatColor.GRAY + "de la force et d'autres effets"
                ));
                damageItem.setItemMeta(critMeta);
            }
            gui.setItem(15, damageItem);

            ItemStack itemRestriction = new ItemStack(Material.HOPPER);
            ItemMeta restrictionMeta = itemRestriction.getItemMeta();
            if (restrictionMeta != null) {
                restrictionMeta.setDisplayName(ChatColor.RED + "Restriction des Objets");
                restrictionMeta.setLore(Collections.singletonList(
                        ChatColor.GRAY + "Activer ou désactiver certains objets"
                ));
                itemRestriction.setItemMeta(restrictionMeta);
            }
            gui.setItem(16, itemRestriction);

            gui.setItem(18, createItem(Material.BARRIER, ChatColor.RED + "Retour au menu principal"));

            String base64Texture = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2NhNmQ1ZTI1NTc5N2Q1N2UxYTBmY2QxZWQ3ODgxYTFiMjVlYWI5ZTM4OGNjZjdjNjVlOTFkZTBhNGVmNDk1ZiJ9fX0=";
            gui.setItem(22, createCustomHead(
                    base64Texture,
                    ChatColor.AQUA + "Rôles UHC",
                    ChatColor.GRAY + "Configurer le mode de jeu"
            ));

            return new GameConfigMenu(main, gui);
        });
        menu.open(player);
    }

    // 3. Configuration des Timers
    public void openTimersConfigMenu(Player player) {
        TimersConfigMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Configuration des Timers", gui -> {
            gui.setItem(10, createItem(Material.WATCH, ChatColor.GOLD + "Durée de l'Épisode : " + ChatColor.GREEN + formatTime(main.getEpisodeLengthSeconds()),
                    ChatColor.GRAY + "Cliquez pour modifier la durée",
                    ChatColor.GRAY + "des épisodes."));

            gui.setItem(11, createItem(Material.NETHER_STAR, ChatColor.LIGHT_PURPLE + "Annonce des Rôles : " + ChatColor.GREEN + formatTime(main.GetRoleTime()),
                    ChatColor.GRAY + "Cliquez pour modifier le moment",
                    ChatColor.GRAY + "d'attribution des rôles."));

            gui.setItem(12, createItem(Material.REDSTONE, ChatColor.GOLD + "Timer Meetup : " + ChatColor.GREEN + formatTime(main.getMeetupTime()),
                    ChatColor.GRAY + "Cliquez pour modifier le timer Meetup."));

            gui.setItem(13, createItem(Material.WATCH, ChatColor.YELLOW + "Cycle Jour / Nuit",
                    ChatColor.GRAY + "Cliquez pour modifier le cycle."));

            gui.setItem(14, createItem(Material.BARRIER, ChatColor.RED + "Gestion de la Bordure",
                    ChatColor.GRAY + "Taille max, min, vitesse",
                    ChatColor.GRAY + "et type de réduction."));

            gui.setItem(15, createItem(Material.DIAMOND_SWORD, ChatColor.RED + "Activation du PvP : " + ChatColor.GREEN + formatTime(main.GetPvpTime()),
                    ChatColor.GRAY + "Cliquez pour modifier le moment",
                    ChatColor.GRAY + "d'activation du PvP."));

            gui.setItem(16, createItem(Material.GOLDEN_APPLE, ChatColor.GOLD + "Timer FinalHeal : " + ChatColor.GREEN + formatTime(main.GetFinalHealTime()),
                    ChatColor.GRAY + "Cliquez pour modifier le timer FinalHeal."));

            gui.setItem(18, createItem(Material.BARRIER, ChatColor.RED + "Retour aux paramètres"));

            return new TimersConfigMenu(main, gui);
        });
        menu.open(player);
    }

    public void openBorderConfigMenu(Player player) {
        BorderConfigMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Réglage : Bordure", gui -> {
            gui.setItem(10, createButtonItem(Material.GRASS, ChatColor.GOLD + "Taille Max : " + ChatColor.GREEN + main.getBorderInitialSize() + "x" + main.getBorderInitialSize(),
                    ChatColor.GRAY + "Clic gauche: +100 blocs",
                    ChatColor.GRAY + "Clic droit: -100 blocs"));

            gui.setItem(12, createButtonItem(Material.BEDROCK, ChatColor.RED + "Taille Min : " + ChatColor.GREEN + main.getBorderFinalSize() + "x" + main.getBorderFinalSize(),
                    ChatColor.GRAY + "Clic gauche: +50 blocs",
                    ChatColor.GRAY + "Clic droit: -50 blocs"));

            gui.setItem(14, createButtonItem(Material.WATCH, ChatColor.YELLOW + "Temps de Réduction : " + ChatColor.GREEN + formatTime(main.getBorderShrinkDuration()),
                    ChatColor.GRAY + "Clic gauche: +1 min",
                    ChatColor.GRAY + "Clic droit: -1 min",
                    ChatColor.DARK_RED + "Se déclenche au Meetup"));

            String modeName = main.isBorderInstant() ? ChatColor.RED + "Instantannée" : ChatColor.GREEN + "Progressive";
            gui.setItem(16, createButtonItem(Material.COMPASS, ChatColor.AQUA + "Type : " + modeName,
                    ChatColor.GRAY + "Cliquez pour alterner entre",
                    ChatColor.GRAY + "Progressif et Instantané."));

            gui.setItem(18, createButtonItem(Material.BARRIER, ChatColor.RED + "Retour aux timers"));

            return new BorderConfigMenu(main, gui);
        });
        menu.open(player);
    }

    public void openEpisodeTimerEditMenu(Player player) {
        TimerEditMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Réglage : Épisodes", gui -> {
            gui.setItem(4, createItem(Material.WATCH, ChatColor.GOLD + "Durée Actuelle : " + ChatColor.GREEN + formatTime(main.getEpisodeLengthSeconds())));
            setupTimerEditItems(gui);
            return new TimerEditMenu(main, main::getEpisodeLengthSeconds, main::setEpisodeLengthSeconds, this::openEpisodeTimerEditMenu, gui);
        });
        menu.open(player);
    }

    public void openRoleTimerEditMenu(Player player) {
        TimerEditMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Réglage : Rôles", gui -> {
            gui.setItem(4, createItem(Material.NETHER_STAR, ChatColor.LIGHT_PURPLE + "Annonce Actuelle : " + ChatColor.GREEN + formatTime(main.GetRoleTime())));
            setupTimerEditItems(gui);
            return new TimerEditMenu(main, main::GetRoleTime, main::setRoleTime, this::openRoleTimerEditMenu, gui);
        });
        menu.open(player);
    }

    public void openFinalHealTimerEditMenu(Player player) {
        TimerEditMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Réglage : FinalHeal", gui -> {
            gui.setItem(4, createItem(Material.GOLDEN_APPLE, ChatColor.GOLD + "Timer Actuel : " + ChatColor.GREEN + formatTime(main.GetFinalHealTime())));
            setupTimerEditItems(gui);
            return new TimerEditMenu(main, main::GetFinalHealTime, main::setFinalHealTime, this::openFinalHealTimerEditMenu, gui);
        });
        menu.open(player);
    }

    public void openPvpTimerEditMenu(Player player) {
        TimerEditMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Réglage : PvP", gui -> {
            gui.setItem(4, createItem(Material.DIAMOND_SWORD, ChatColor.RED + "Activation Actuelle : " + ChatColor.GREEN + formatTime(main.GetPvpTime())));
            setupTimerEditItems(gui);
            return new TimerEditMenu(main, main::GetPvpTime, main::setPvPTime, this::openPvpTimerEditMenu, gui);
        });
        menu.open(player);
    }

    public void openMeetupTimerEditMenu(Player player) {
        TimerEditMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Réglage : Meetup", gui -> {
            gui.setItem(4, createItem(Material.REDSTONE, ChatColor.RED + "Activation Actuelle : " + ChatColor.GREEN + formatTime(main.getMeetupTime())));
            setupTimerEditItems(gui);
            gui.setItem(18, createButtonItem(Material.BARRIER, ChatColor.RED + "Retour aux timers"));
            return new TimerEditMenu(main, main::getMeetupTime, main::setMeetupTime, this::openMeetupTimerEditMenu, gui);
        });
        menu.open(player);
    }

    private void setupTimerEditItems(Inventory gui) {
        gui.setItem(11, createItem(Material.REDSTONE, ChatColor.YELLOW + "Ajuster de 15 Secondes",
                ChatColor.GREEN + "Clic Gauche : +15s",
                ChatColor.RED + "Clic Droit : -15s"));

        gui.setItem(13, createItem(Material.GLOWSTONE_DUST, ChatColor.YELLOW + "Ajuster de 1 Minute",
                ChatColor.GREEN + "Clic Gauche : +1 min",
                ChatColor.RED + "Clic Droit : -1 min"));

        gui.setItem(15, createItem(Material.SUGAR, ChatColor.YELLOW + "Ajuster de 10 Minutes",
                ChatColor.GREEN + "Clic Gauche : +10 min",
                ChatColor.RED + "Clic Droit : -10 min"));

        gui.setItem(18, createItem(Material.BARRIER, ChatColor.RED + "Retour aux timers"));
    }

    public void openWorldConfigMenu(Player player) {
        WorldConfigMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Configuration du Monde", gui -> {
            gui.setItem(10, createItem(Material.STONE, ChatColor.GOLD + "Taille des Grottes : " + ChatColor.GREEN + main.getCaveSizePercent() + "%",
                    ChatColor.GREEN + "Clic Gauche : +50%",
                    ChatColor.RED + "Clic Droit : -50%"));

            gui.setItem(12, createItem(Material.DIAMOND_ORE, ChatColor.AQUA + "Réglage des Minerais",
                    ChatColor.GRAY + "Ajuster le taux d'apparition des minerais."));

            gui.setItem(14, createItem(Material.SAPLING, ChatColor.GREEN + "Biome Centre : " + ChatColor.WHITE + "ROOFED_FOREST"));

            gui.setItem(16, createItem(Material.EMPTY_MAP, ChatColor.YELLOW + "Générer & Téléporter au Monde",
                    ChatColor.GRAY + "Génère le monde et vous téléporte pour prévisu."));

            gui.setItem(18, createItem(Material.BARRIER, ChatColor.RED + "Retour au menu principal"));

            return new WorldConfigMenu(main, gui);
        });
        menu.open(player);
    }

    public void openOreConfigMenu(Player player) {
        OreConfigMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Configuration Minerais", gui -> {
            gui.setItem(4, createOreItem(Material.EXP_BOTTLE, "XP", main.getXpPercent()));
            gui.setItem(10, createOreItem(Material.DIAMOND_ORE, "Diamant", main.getDiamondPercent()));
            gui.setItem(11, createOreItem(Material.GOLD_ORE, "Or", main.getGoldPercent()));
            gui.setItem(12, createOreItem(Material.IRON_ORE, "Fer", main.getIronPercent()));
            gui.setItem(13, createOreItem(Material.REDSTONE_ORE, "Redstone", main.getRedstonePercent()));
            gui.setItem(14, createOreItem(Material.LAPIS_ORE, "Lapis-Lazuli", main.getLapisPercent()));
            gui.setItem(15, createOreItem(Material.COAL_ORE, "Charbon", main.getCoalPercent()));
            gui.setItem(16, createOreItem(Material.EMERALD_ORE, "Émeraude", main.getEmeraldPercent()));
            gui.setItem(18, createItem(Material.BARRIER, ChatColor.RED + "Retour"));
            gui.setItem(25, createItem(Material.BARRIER, ChatColor.DARK_RED + "Actuellement indisponible"));
            return new OreConfigMenu(main, gui);
        });
        menu.open(player);
    }

    public void openDayNightConfigMenu(Player player) {
        DayNightConfigMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Réglage : Jour / Nuit", gui -> {
            gui.setItem(11, createButtonItem(Material.WATCH, ChatColor.GOLD + "Durée du cycle : " + ChatColor.YELLOW + (main.getDayNightCycleSeconds() / 60) + " min",
                    ChatColor.GRAY + "Clic gauche: +1 min", ChatColor.GRAY + "Clic droit: -1 min"));

            gui.setItem(15, createButtonItem(Material.DOUBLE_PLANT, ChatColor.YELLOW + "% Jour : " + ChatColor.GREEN + main.getDayPercent() + "%" + ChatColor.DARK_GRAY + " / " + ChatColor.DARK_PURPLE + (100 - main.getDayPercent()) + "% Nuit",
                    ChatColor.GRAY + "Clic gauche: +5% Jour", ChatColor.GRAY + "Clic droit: -5% Jour"));

            gui.setItem(18, createButtonItem(Material.BARRIER, ChatColor.RED + "Retour aux timers"));
            return new DayNightConfigMenu(main, gui);
        });
        menu.open(player);
    }

    public void openGiveAllMenu(Player player, int currentAmount) {
        new GiveAllMenu(currentAmount).open(player);
    }

    public void openItemRestrictionMenu(Player player) {
        ItemRestrictionMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Restriction des Objets", gui -> {
            Material[] itemsToToggle = new Material[]{
                    Material.ENDER_PEARL,
                    Material.FISHING_ROD,
                    Material.LAVA_BUCKET,
                    Material.BED,
                    Material.GOLDEN_APPLE,
                    Material.FLINT_AND_STEEL,
                    Material.BOW,
                    Material.BREWING_STAND
            };

            int[] slots = {10, 11, 12, 13, 14, 15, 16, 19};

            for (int i = 0; i < itemsToToggle.length; i++) {
                Material mat = itemsToToggle[i];
                short durability = (mat == Material.GOLDEN_APPLE) ? (short) 1 : 0;
                boolean isDisabled = (mat == Material.GOLDEN_APPLE) ? main.isNotchAppleDisabled() : main.isItemDisabled(mat);

                ItemStack item = new ItemStack(mat, 1, durability);
                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    String name = (mat == Material.GOLDEN_APPLE) ? "Pomme de Notch" : mat.name().replace("_", " ");
                    meta.setDisplayName((isDisabled ? ChatColor.RED : ChatColor.GREEN) + name);
                    meta.setLore(Arrays.asList(
                            ChatColor.GRAY + "Statut : " + (isDisabled ? ChatColor.RED + "DÉSACTIVÉ" : ChatColor.GREEN + "ACTIVÉ"),
                            ChatColor.YELLOW + "Cliquez pour modifier"
                    ));
                    item.setItemMeta(meta);
                }
                gui.setItem(slots[i], item);
            }

            gui.setItem(18, createButtonItem(Material.BARRIER, ChatColor.RED + "Retour"));
            return new ItemRestrictionMenu(main, gui);
        });
        menu.open(player);
    }

    public void openIronEnchantMenu(Player player) {
        EnchantLimitMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Enchants Max : FER", gui -> {
            gui.setItem(0, createItem(Material.IRON_CHESTPLATE, ChatColor.GREEN + "► Équipement en Fer ◄", Collections.singletonList(ChatColor.GRAY + "Onglet actuel")));
            gui.setItem(4, createItem(Material.BOW, ChatColor.YELLOW + "Basculer vers ARC", Collections.singletonList(ChatColor.YELLOW + "Cliquez pour voir l'équipement en Arc")));
            gui.setItem(8, createItem(Material.DIAMOND_CHESTPLATE, ChatColor.YELLOW + "Basculer vers DIAMANT", Collections.singletonList(ChatColor.YELLOW + "Cliquez pour voir l'équipement en Diamant")));

            gui.setItem(10, createEnchantItem("Sharpness", main.getIronSharpnessMax(), 5));
            gui.setItem(12, createEnchantItem("Protection", main.getIronProtectionMax(), 4));
            gui.setItem(14, createEnchantItem("Fire Aspect", main.getIronFireMax(), 2));
            gui.setItem(16, createEnchantItem("Knockback", main.getIronKnockbackMax(), 2));

            gui.setItem(26, createItem(Material.ARROW, ChatColor.RED + "Retour", Collections.singletonList(ChatColor.GRAY + "Retour aux limites de la partie")));
            return new EnchantLimitMenu(main, EnchantLimitMenu.Type.IRON, gui);
        });
        menu.open(player);
    }

    public void openDiamondEnchantMenu(Player player) {
        EnchantLimitMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Enchants Max : DIAMANT", gui -> {
            gui.setItem(0, createItem(Material.IRON_CHESTPLATE, ChatColor.YELLOW + "Basculer vers FER", Collections.singletonList(ChatColor.YELLOW + "Cliquez pour voir l'équipement en Fer")));
            gui.setItem(4, createItem(Material.BOW, ChatColor.YELLOW + "Basculer vers ARC", Collections.singletonList(ChatColor.YELLOW + "Cliquez pour voir l'équipement en Arc")));
            gui.setItem(8, createItem(Material.DIAMOND_CHESTPLATE, ChatColor.GREEN + "► Équipement en Diamant ◄", Collections.singletonList(ChatColor.GRAY + "Onglet actuel")));

            gui.setItem(10, createEnchantItem("Sharpness", main.getDiamondSharpnessMax(), 5));
            gui.setItem(12, createEnchantItem("Protection", main.getDiamondProtectionMax(), 4));
            gui.setItem(14, createEnchantItem("Fire Aspect", main.getDiamondFireMax(), 2));
            gui.setItem(16, createEnchantItem("Knockback", main.getDiamondKnockbackMax(), 2));

            gui.setItem(26, createItem(Material.ARROW, ChatColor.RED + "Retour", Collections.singletonList(ChatColor.GRAY + "Retour aux limites de la partie")));
            return new EnchantLimitMenu(main, EnchantLimitMenu.Type.DIAMOND, gui);
        });
        menu.open(player);
    }

    public void openBowEnchantMenu(Player player) {
        EnchantLimitMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Enchants Max : ARC", gui -> {
            gui.setItem(0, createItem(Material.IRON_CHESTPLATE, ChatColor.YELLOW + "Basculer vers FER", Collections.singletonList(ChatColor.YELLOW + "Cliquez pour voir l'équipement en Fer")));
            gui.setItem(4, createItem(Material.BOW, ChatColor.GREEN + "► Équipement en Arc ◄", Collections.singletonList(ChatColor.GRAY + "Onglet actuel")));
            gui.setItem(8, createItem(Material.DIAMOND_CHESTPLATE, ChatColor.YELLOW + "Basculer vers DIAMANT", Collections.singletonList(ChatColor.YELLOW + "Cliquez pour voir l'équipement en Diamant")));

            gui.setItem(11, createEnchantItem("Power", main.getBowPowerMax(), 5));
            gui.setItem(13, createEnchantItem("Flame", main.getBowFlameMax(), 2));
            gui.setItem(15, createEnchantItem("Punch", main.getBowPunchMax(), 2));

            gui.setItem(26, createItem(Material.ARROW, ChatColor.RED + "Retour", Collections.singletonList(ChatColor.GRAY + "Retour aux limites de la partie")));
            return new EnchantLimitMenu(main, EnchantLimitMenu.Type.BOW, gui);
        });
        menu.open(player);
    }

    public void openLimitsConfigMenu(Player player) {
        LimitsConfigMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Limites de la Partie", gui -> {
            gui.setItem(4, createButtonItem(Material.FLINT, ChatColor.GOLD + "Drop custom",
                    ChatColor.GRAY + "Cliquez pour configurer les pourcentages de drop"));

            gui.setItem(11, createButtonItem(Material.DIAMOND_CHESTPLATE, ChatColor.AQUA + "Pièces Diamant Max : " + ChatColor.GREEN + main.getMaxDiamondArmorPieces(),
                    ChatColor.GRAY + "Clic Gauche : +1 pièce",
                    ChatColor.GRAY + "Clic Droit : -1 pièce",
                    ChatColor.DARK_GRAY + "Maximum : 4 pièces"));

            gui.setItem(15, createButtonItem(Material.ENCHANTED_BOOK, ChatColor.GOLD + "Limites d'Enchantement",
                    ChatColor.GRAY + "Cliquez pour configurer les enchants max Fer / Diamant"));

            gui.setItem(18, createButtonItem(Material.BARRIER, ChatColor.RED + "Retour aux paramètres"));

            gui.setItem(22, createButtonItem(Material.DIAMOND, ChatColor.BLUE + "Diamants Minés Max : " + ChatColor.GREEN + main.getMaxMinedDiamonds(),
                    ChatColor.GRAY + "Clic Gauche : +1",
                    ChatColor.GRAY + "Clic Droit : -1"));

            return new LimitsConfigMenu(main, gui);
        });
        menu.open(player);
    }

    public void openDropMenu(Player player) {
        DropConfigMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Configuration des Drops", gui -> {
            gui.setItem(10, createDropItem(Material.APPLE, "Pommes", main.getAppleDropPercent()));
            gui.setItem(12, createDropItem(Material.FLINT, "Silex", main.getFlintDropPercent()));
            gui.setItem(14, createDropItem(Material.ENDER_PEARL, "Ender Pearls", main.getEnderPearlDropPercent()));
            gui.setItem(18, createItem(Material.BARRIER, ChatColor.RED + "Retour aux paramètres"));
            return new DropConfigMenu(main, gui);
        });
        menu.open(player);
    }

    public void openRolesMenu(Player player) {
        RolesConfigMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Configuration des Rôles", gui -> {
            gui.setItem(9, createItem(Material.REDSTONE_COMPARATOR, ChatColor.DARK_PURPLE + "Paramètres Tensura", ChatColor.GRAY + "Ajuster les règles spécifiques au mode de jeu."));
            gui.setItem(17, createItem(Material.COMMAND, ChatColor.DARK_PURPLE + "Events Aléatoires", ChatColor.GRAY + "Gérer les événements pendant la partie."));
            gui.setItem(4, createItem(Material.NETHER_STAR, ChatColor.GOLD + "Solos", ChatColor.GRAY + "Configurer les rôles Solos."));
            gui.setItem(12, createItem(Material.ROTTEN_FLESH, ChatColor.DARK_GREEN + "Monstres", ChatColor.GRAY + "Configurer le camp des Monstres."));
            gui.setItem(22, createItem(Material.BEACON, ChatColor.YELLOW + "Octagramme", ChatColor.GRAY + "Configurer le camp de l'Octagramme."));
            gui.setItem(13, createItem(Material.ENDER_STONE, ChatColor.DARK_BLUE + "Clowns", ChatColor.GRAY + "Configurer le camp des clowns"));
            gui.setItem(14, createItem(Material.IRON_CHESTPLATE, ChatColor.AQUA + "Humains", ChatColor.GRAY + "Configurer le camp des Humains."));
            gui.setItem(26, createItem(Material.BANNER, ChatColor.AQUA + "Composition", ChatColor.GRAY + "Gérer les événements pendant la partie."));
            gui.setItem(18, createItem(Material.BARRIER, ChatColor.RED + "Retour aux paramètres"));
            return new RolesConfigMenu(main, gui);
        });
        menu.open(player);
    }

    public void openRoleCategoryMenu(Player player, String categoryTitle, Role.Camp camp) {
        RoleCategoryMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + categoryTitle, gui -> {
            int slot = 0;
            for (Role role : main.getRoleManager().getRoles()) {
                if (camp != null && role.getInitialCamp() != camp) {
                    continue;
                }

                int count = Math.max(0, role.getCount());
                boolean active = count > 0;
                ChatColor nameColor = active ? ChatColor.GREEN : ChatColor.GRAY;
                int itemAmount = active ? Math.min(64, count) : 1;
                short dyeData = active ? (short) 10 : (short) 8; // 10 = vert citron, 8 = gris

                ItemStack item = new ItemStack(Material.INK_SACK, itemAmount, dyeData);
                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName(nameColor + role.getName());
                    meta.setLore(Arrays.asList(
                            ChatColor.GRAY + "Nombre : " + (active ? ChatColor.GREEN + String.valueOf(count) : ChatColor.RED + "0"),
                            "",
                            ChatColor.YELLOW + "Clic Gauche : " + ChatColor.GREEN + "+1",
                            ChatColor.YELLOW + "Clic Droit : " + ChatColor.RED + "-1"
                    ));
                    item.setItemMeta(meta);
                }

                gui.setItem(slot, item);
                slot++;
                if (slot >= 18) break;
            }
            gui.setItem(18, createItem(Material.BARRIER, ChatColor.RED + "Retour"));
            return new RoleCategoryMenu(main, categoryTitle, camp, gui);
        });
        menu.open(player);
    }

    public void openColorPickerMenu(Player player, List<Player> targets) {
        pendingColorTargets.put(player.getUniqueId(), targets);
        ColorPickerMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Choisir une couleur", gui -> {
            ChatColor[] colors = {
                    ChatColor.RED, ChatColor.GOLD, ChatColor.YELLOW, ChatColor.GREEN,
                    ChatColor.AQUA, ChatColor.BLUE, ChatColor.LIGHT_PURPLE, ChatColor.WHITE
            };
            short[] woolData = {
                    14, // RED
                    1,  // GOLD (Orange)
                    4,  // YELLOW
                    5,  // GREEN (Lime)
                    3,  // AQUA (Light Blue)
                    11, // BLUE
                    2,  // LIGHT_PURPLE (Magenta)
                    0   // WHITE
            };

            for (int i = 0; i < colors.length; i++) {
                ChatColor c = colors[i];
                ItemStack item = createItem(Material.WOOL, c + "Couleur " + c.name(), Collections.singletonList(c.toString()));
                item.setDurability(woolData[i]);
                gui.setItem(i, item);
            }
            return new ColorPickerMenu(main, targets, gui);
        });
        menu.open(player);
    }

    public void openYuukiFacadeMenu(Player player) {
        YuukiFacadeMenu menu = createHeldMenu(54, ChatColor.DARK_GRAY + "Façade : Rôles Monstres", gui -> {
            int slot = 0;
            for (Role role : main.getRoleManager().getRoles()) {
                if (role.getInitialCamp() != Role.Camp.MONSTRES) {
                    continue;
                }
                gui.setItem(slot++, createItem(Material.PAPER, ChatColor.GOLD + role.getName()));
                if (slot >= 54) break;
            }
            return new YuukiFacadeMenu(main, gui);
        });
        menu.open(player);
    }

    public void openPlayerSelectMenu(Player player) {
        PlayerSelectMenu menu = createHeldMenu(54, ChatColor.DARK_GRAY + "Sélectionner un joueur", gui -> {
            int slot = 0;
            for (Player online : Bukkit.getOnlinePlayers()) {
                ItemStack skull = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
                SkullMeta meta = (SkullMeta) skull.getItemMeta();
                if (meta != null) {
                    meta.setOwner(online.getName());
                    meta.setDisplayName(ChatColor.YELLOW + online.getName());
                    skull.setItemMeta(meta);
                }
                gui.setItem(slot++, skull);
                if (slot >= 54) break;
            }
            return new PlayerSelectMenu(main, gui);
        });
        menu.open(player);
    }

    public void openTensuraSettingsMenu(Player player) {
        TensuraSettingsMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Configuration des Paramètres", gui -> {
            gui.setItem(18, createItem(Material.BARRIER, ChatColor.RED + "Retour"));
            return new TensuraSettingsMenu(main, gui);
        });
        menu.open(player);
    }

    public void openRandomEventsMenu(Player player) {
        RandomEventsMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Configuration des Events", gui -> {
            gui.setItem(18, createItem(Material.BARRIER, ChatColor.RED + "Retour"));
            return new RandomEventsMenu(main, gui);
        });
        menu.open(player);
    }

    public void openStarterKitEditor(Player player) {
        player.closeInventory();
        Bukkit.getScheduler().runTaskLater(main, () -> {
            main.setEditingStarterKit(true);
            player.getInventory().clear();
            player.getInventory().setArmorContents(null);
            player.setGameMode(GameMode.CREATIVE);

            player.sendMessage(ChatColor.GOLD + "=================================");
            player.sendMessage(ChatColor.GREEN + "Mode Édition du Starter Kit activé !");
            player.sendMessage(ChatColor.YELLOW + "1. Prenez dans l'inventaire créatif les items du kit.");
            player.sendMessage(ChatColor.YELLOW + "2. Tapez " + ChatColor.AQUA + "/saveinv " + ChatColor.YELLOW + "pour enregistrer.");
            player.sendMessage(ChatColor.GOLD + "=================================");
        }, 1L);
    }

    private String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return (seconds > 0) ? String.format("%d min %d s", minutes, seconds) : minutes + " min";
    }

    private ItemStack createItem(Material mat, String name, String... lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore.length > 0) meta.setLore(Arrays.asList(lore));
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createButtonItem(Material mat, String name, String... lore) {
        return createItem(mat, name, lore);
    }

    private ItemStack createOreItem(Material mat, String name, int percent) {
        return createItem(mat, ChatColor.GOLD + name + " : " + ChatColor.GREEN + percent + "%",
                ChatColor.GREEN + "Clic Gauche : +50%",
                ChatColor.RED + "Clic Droit : -50%");
    }

    private ItemStack createEnchantItem(String enchantName, int currentLevel, int maxPossible) {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.AQUA + enchantName);
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Niveau Max : " + ChatColor.WHITE + currentLevel + " / " + maxPossible,
                    "",
                    ChatColor.GREEN + "Clic Gauche : +1",
                    ChatColor.RED + "Clic Droit : -1"
            ));
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createDropItem(Material material, String name, int percent) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GOLD + "Drop " + name + " : " + ChatColor.GREEN + percent + "%");
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Clic gauche : +5%",
                    ChatColor.GRAY + "Clic droit : -5%",
                    ChatColor.GRAY + "Shift + Clic gauche : +10%",
                    ChatColor.GRAY + "Shift + Clic droit : -10%"
            ));
            item.setItemMeta(meta);
        }
        return item;
    }

    /**
     * Holder pont permettant de créer l'Inventory avec un holder non-null
     * puis d'y attacher l'instance MenuHandler concrète.
     */
    private static final class BoundInventoryHolder implements MenuHandler {
        private MenuHandler delegate;

        void setDelegate(MenuHandler delegate) {
            this.delegate = delegate;
        }

        @Override
        public Inventory getInventory() {
            return delegate != null ? delegate.getInventory() : null;
        }

        @Override
        public void onClick(org.bukkit.event.inventory.InventoryClickEvent event, Player player) {
            if (delegate != null) delegate.onClick(event, player);
        }

        @Override
        public void onClose(org.bukkit.event.inventory.InventoryCloseEvent event, Player player) {
            if (delegate != null) delegate.onClose(event, player);
        }

        @Override
        public boolean allowBottomClick() {
            return delegate != null && delegate.allowBottomClick();
        }

        @Override
        public boolean cancelByDefault() {
            return delegate == null || delegate.cancelByDefault();
        }
    }
    public void openDamageMenu(Player player) {
        DamageConfigMenu menu = createHeldMenu(27, ChatColor.DARK_GRAY + "Dégâts et effets", gui -> {
            gui.setItem(10, createItem(Material.DIAMOND_SWORD,
                    ChatColor.GOLD + "Dégâts Critiques : " + ChatColor.GREEN + String.format("%.1f", main.getCritDamageMultiplier()) + "x",
                    ChatColor.GREEN + "Clic Gauche : +0.2x",
                    ChatColor.RED + "Clic Droit : -0.2x"));

            gui.setItem(12, createItem(Material.BLAZE_POWDER,
                    ChatColor.RED + "Force : " + ChatColor.GREEN + String.format("%.1f", main.getStrengthMultiplier()) + "x",
                    ChatColor.GREEN + "Clic Gauche : +0.1x",
                    ChatColor.RED + "Clic Droit : -0.1x"));

            gui.setItem(14, createItem(Material.IRON_CHESTPLATE,
                    ChatColor.AQUA + "Résistance : " + ChatColor.GREEN + String.format("%.1f", main.getResistanceMultiplier()) + "x",
                    ChatColor.GREEN + "Clic Gauche : +0.1x",
                    ChatColor.RED + "Clic Droit : -0.1x"));

            gui.setItem(16, createItem(Material.SUGAR,
                    ChatColor.YELLOW + "Speed : " + ChatColor.GREEN + String.format("%.1f", main.getSpeedMultiplier()) + "x",
                    ChatColor.GREEN + "Clic Gauche : +0.1x",
                    ChatColor.RED + "Clic Droit : -0.1x"));

            gui.setItem(18, createItem(Material.BARRIER, ChatColor.RED + "Retour"));

            return new DamageConfigMenu(main, gui);
        });
        menu.open(player);
    }

}
