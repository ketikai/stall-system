package pers.floret.stallsystem.shop;

import com.google.common.collect.Maps;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import pers.floret.shinycore.util.Strings;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.util.Logger;

import java.io.File;
import java.util.Map;


@Getter
public class ShopManager {

    private final Map<String, Shop> shops = Maps.newConcurrentMap();
    private final StallSystem ins;

    public ShopManager(StallSystem ins) {
        this.ins = ins;
    }

    public void load() {
        this.shops.clear();
        final File folder = new File(this.ins.getDataFolder(), "/shop/");
        if (!folder.exists()) {
            this.ins.saveResource("shop/example.yml", false);
        }
        final File[] files = folder.listFiles();
        if (files == null) return;
        for (File mainFile : files) {
            if (!mainFile.isFile() && !mainFile.getName().endsWith(".yml")) {
                if (!mainFile.isDirectory()) continue;
                File[] subFiles = mainFile.listFiles();
                if (subFiles == null) continue;
                for (File subFile : subFiles) {
                    if (!subFile.isFile() && !subFile.getName().endsWith(".yml")) continue;
                    this.loadShops(subFile);
                }
                continue;
            }
            this.loadShops(mainFile);
        }
    }

    private void loadShops(File file) {
        final FileConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        for (String key : yaml.getKeys(false)) {
            final ConfigurationSection section = yaml.getConfigurationSection(key);
            final Shop shop = new Shop(section);
            this.shops.put(key, shop);
            Logger.log(Strings.replace("&1║ &3载入&b商店&3配置 >> &7[&6{0}&7]", key));
        }
    }
}
