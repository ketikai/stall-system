package pers.floret.stallsystem.hooks.hook;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import pers.floret.shinycore.util.Strings;
import pers.floret.stallsystem.util.Logger;

public final class  PluginHook {

    private final String name;

    private final String versions;

    @Getter
    private boolean enable = false;

    @Getter
    private double versionInto10;

    /**
     *
     * @param name 插件名
     * @param versions 版本
     */
    public PluginHook(String name, String versions) {
        this.name = name;
        this.versions = versions;
    }

    public PluginHook load() {
        PluginManager manager = Bukkit.getPluginManager();
        Plugin plugin = manager.getPlugin(this.name);
        boolean enable = false;
        if (plugin == null) {
            Logger.log(Strings.replace("§1║  §f>> &3{0} &f[&8已跳过兼容&f]", this.name));
        } else {
            String version = plugin.getDescription().getVersion();
            this.versionInto10 = VersionUtil.toVersionInto10(version);
            if (VersionUtil.isCompatible(version, this.versions)) {
                Logger.log(Strings.replace("§1║  §f>> &3{0} &6- {1} &f[&a已成功兼容&f]", this.name, version));
                enable = true;
            } else  {
                Logger.log(Strings.replace("§1║  §f>> &3{0} &6- {1} &f[&c版本不兼容&f]", this.name, version));
            }
        }

        this.enable = enable;
        return this;
    }

}
