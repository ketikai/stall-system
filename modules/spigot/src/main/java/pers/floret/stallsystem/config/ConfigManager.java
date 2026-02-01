package pers.floret.stallsystem.config;

import eos.moe.dragoncore.network.PacketSender;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import pers.floret.stallsystem.StallSystem;

import java.io.File;
import java.util.List;

@Getter
public final class ConfigManager {

    private final StallSystem ins;
    private String prefix;
    private boolean debug;
    private DataStorage dataStorage;
    private String shopItemNBT;
    private List<String> worldBlackList;
    private List<String> limitLore;

    public ConfigManager(StallSystem ins) {
        this.ins = ins;
    }

    public void load() {
        // 载入config.yml
        final File file = new File(this.ins.getDataFolder(), "config.yml");
        if (!file.exists()) {
            this.ins.saveResource("config.yml", false);
        }
        final FileConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        this.prefix = yaml.getString("msgPrefix", "&d[&f" + this.ins.getName() + "&d]");
        this.debug = yaml.getBoolean("debug", false);

        final ConfigurationSection dataStorageSec = yaml.getConfigurationSection("dataStorage");
        this.loadDataStorage(dataStorageSec);

        final ConfigurationSection settings = yaml.getConfigurationSection("settings");

        if (settings != null) {
            this.shopItemNBT = settings.getString("shopItemNBT", "stallsystem");
            this.worldBlackList = settings.getStringList("worldBlackList");
            this.limitLore = settings.getStringList("limitLore");
            this.limitLore.replaceAll(s -> s.replaceAll("&", "§"));
        }

        File guiFolder = new File(this.ins.getDataFolder(), "/gui/");
        if (!guiFolder.exists()) {
            this.ins.saveResource("gui/stallsystem_shop_edit.yml", false);
            this.ins.saveResource("gui/stallsystem_shop_buy.yml", false);
            this.ins.saveResource("gui/stallsystem_shop_sell.yml", false);
        }
    }

    public void sendYaml(Player player) {
        File guiFolder = new File(StallSystem.getIns().getDataFolder(), "/gui/");
        File[] guiFolderFiles = guiFolder.listFiles();
        if (guiFolderFiles == null) return;
        for (File mainFile : guiFolderFiles) {
            if (!mainFile.isFile() && !mainFile.getName().endsWith(".yml")) {
                if (!mainFile.isDirectory()) continue;
                File[] subFiles = mainFile.listFiles();
                if (subFiles == null) continue;
                for (File subFile : subFiles) {
                    if (!subFile.isFile() && !subFile.getName().endsWith(".yml")) continue;
                    YamlConfiguration guiYaml = YamlConfiguration.loadConfiguration(subFile);
                    PacketSender.sendYaml(player, "gui/" + subFile.getName(), guiYaml);
                }
                continue;
            }
            YamlConfiguration guiYaml = YamlConfiguration.loadConfiguration(mainFile);
            PacketSender.sendYaml(player, "gui/" + mainFile.getName(), guiYaml);
        }
    }

    public void loadDataStorage(ConfigurationSection section) {
        final String model = section.getString("model");
        final String hostname = section.getString("hostname");
        final String port = section.getString("port");
        final String username = section.getString("username");
        final String password = section.getString("password");
        final String database = section.getString("database");
        final int connections = section.getInt("connections");
        final List<String> properties = section.getStringList("properties");
        final String table = section.getString("table");
        this.dataStorage = new DataStorage(model, hostname, port, username, password, database, table, connections, properties);
    }

    @Getter
    @AllArgsConstructor
    public static class DataStorage {
        private String model;
        private String hostname;
        private String port;
        private String username;
        private String password;
        private String database;
        private String table;
        private int connections;
        private List<String> properties;
    }
}
