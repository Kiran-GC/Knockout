package org.mynion.knockoutplugin;

import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandMap;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.mynion.knockoutplugin.commands.DieCommand;
import org.mynion.knockoutplugin.commands.CarryCommand;
import org.mynion.knockoutplugin.commands.DropCommand;
import org.mynion.knockoutplugin.commands.KnockoutCommand;
import org.mynion.knockoutplugin.compatibility.PVPManagerListener;
import org.mynion.knockoutplugin.compatibility.PapiExpansion;
import org.mynion.knockoutplugin.listeners.*;
import org.mynion.knockoutplugin.listeners.cancelled.*;
import org.mynion.knockoutplugin.utils.*;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.logging.Level;
import org.bukkit.configuration.file.YamlConfiguration;
import org.mynion.knockoutplugin.storage.KnockoutStorage;

public final class Knockout extends JavaPlugin {
    private static Plugin plugin;
    private static NpcManager NpcManager;
    private static String version;
    private static KnockoutStorage storage;

    @Override
    public void onEnable() {
        plugin = this;
        version = getServer().getBukkitVersion();
        VersionController versionController;
        int pluginId = 24588;
        Metrics metrics = new Metrics(this, pluginId);
        try {
            versionController = VersionControllerFactory.getNmsController(version);
        } catch (IllegalArgumentException e) {
            getServer().getPluginManager().disablePlugin(this);
            e.printStackTrace();
            return;
        }
        NpcManager = new NpcManager(versionController);

        getConfig().options().copyDefaults(true);
        saveDefaultConfig();
        addMissingConfigOptions();
        storage = new KnockoutStorage(this, getConfig().getBoolean("persist-knockouts", true));
        loadAliases();
        getServer().getPluginManager().registerEvents(new PlayerDamageListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerSneakListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerInteractListener(), this);
        getServer().getPluginManager().registerEvents(new GameModeListener(), this);
        getServer().getPluginManager().registerEvents(new InventoryClickListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerInteractEntityListener(), this);
        getServer().getPluginManager().registerEvents(new EntityDamageListener(), this);
        getServer().getPluginManager().registerEvents(new EntityInteractListener(), this);
        getServer().getPluginManager().registerEvents(new RegainHealthListener(), this);
        getServer().getPluginManager().registerEvents(new EntityTargetListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerMoveListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(), this);
        getServer().getPluginManager().registerEvents(new DropItemListener(), this);
        getServer().getPluginManager().registerEvents(new PotionEffectListener(), this);
        getServer().getPluginManager().registerEvents(new PickupItemListener(), this);
        getServer().getPluginManager().registerEvents(new PickupArrowListener(), this);
        getServer().getPluginManager().registerEvents(new EditBookListener(), this);
        getServer().getPluginManager().registerEvents(new SwapHandItemsListener(), this);
        getServer().getPluginManager().registerEvents(new CommandListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerWorldListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerPortalListener(), this);
        getServer().getPluginManager().registerEvents(new PotionSplashListener(), this);
        if (Bukkit.getPluginManager().isPluginEnabled("PvPManager"))
            PVPManagerListener.register(this);
        getCommand("carry").setExecutor(new CarryCommand());
        getCommand("drop").setExecutor(new DropCommand());
        getCommand("die").setExecutor(new DieCommand());
        getCommand("knockout").setExecutor(new KnockoutCommand());

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) { //
            new PapiExpansion().register();
        }
    }

    @Override
    public void onDisable() {
        if (NpcManager != null) {
            if (storage != null && storage.isEnabled()) {
                for (NpcModel npc : new ArrayList<>(NpcManager.getNPCs())) {
                    if (npc.isEnding()) continue;
                    storage.save(npc);
                    NpcManager.endKnockout(npc.getPlayer(), false);
                }
            } else {
                NpcManager.endAllKnockouts();
            }
        }
        if (storage != null) {
            storage.close();
            storage = null;
        }

        for (Player player : this.getServer().getOnlinePlayers()) {
            if (player.hasMetadata("KnockoutLooting")) {
                player.closeInventory();
                player.removeMetadata("KnockoutLooting", this);
            }
        }
    }

    private void addMissingConfigOptions() {
        var file = getDataFolder().toPath().resolve("config.yml");
        if (!Files.exists(file)) return;
        // Append missing keys only. Existing values and comments remain untouched.
        var keys = YamlConfiguration.loadConfiguration(file.toFile()).getKeys(false);
        var additions = new StringBuilder();
        if (!keys.contains("persist-knockouts")) {
            additions.append("\n# Save offline and shutdown knockouts to SQLite. Restart to apply.\npersist-knockouts: true\n");
        }
        if (!keys.contains("auto-revived-message")) {
            additions.append("\n# Shown privately when the knockout timer revives a player.\nauto-revived-message: '&aYou recovered automatically.'\n");
        }
        if (!keys.contains("auto-revived-title")) {
            additions.append("auto-revived-title: '&aYou recovered!'\n");
        }
        if (!keys.contains("auto-revived-subtitle")) {
            additions.append("auto-revived-subtitle: '&7Your knockout timer ended.'\n");
        }
        if (additions.isEmpty()) return;
        try {
            Files.writeString(file, additions.toString(), StandardOpenOption.APPEND);
        } catch (Exception e) {
            getLogger().log(Level.WARNING, "Could not append missing settings to config.yml", e);
        }
    }
    public static KnockoutStorage getStorage() {
        return storage;
    }

    private void loadAliases() {
        try {
            final Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");

            commandMapField.setAccessible(true);
            CommandMap commandMap = (CommandMap) commandMapField.get(Bukkit.getServer());

            getConfig().getStringList("aliases.carry").forEach(alias -> commandMap.register(alias, "knockoutplugin", getCommand("carry")));
            getConfig().getStringList("aliases.drop").forEach(alias -> commandMap.register(alias, "knockoutplugin", getCommand("drop")));
            getConfig().getStringList("aliases.die").forEach(alias -> commandMap.register(alias, "knockoutplugin", getCommand("die")));
            getConfig().getStringList("aliases.knockout").forEach(alias -> commandMap.register(alias, "knockoutplugin", getCommand("knockout")));

        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    public static Plugin getPlugin() {
        return plugin;
    }

    public static NpcManager getNpcManager() {
        return NpcManager;
    }

    public static String getVersion() {
        return version;
    }
}
