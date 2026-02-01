package pers.floret.stallsystem;

import com.google.gson.Gson;
import eos.moe.dragoncore.config.Config;
import eos.moe.dragoncore.config.SlotSetting;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import pers.floret.shinycore.event.EventListenerRegistry;
import pers.floret.stallsystem.command.MainCmd;
import pers.floret.stallsystem.config.ConfigManager;
import pers.floret.stallsystem.config.MessageManager;
import pers.floret.stallsystem.database.DataManager;
import pers.floret.stallsystem.database.IStorage;
import pers.floret.stallsystem.database.impl.MySqlStorage;
import pers.floret.stallsystem.hooks.hook.HookHelper;
import pers.floret.stallsystem.listener.CustomPacketListener;
import pers.floret.stallsystem.packet.SpigotPacketChannel;
import pers.floret.stallsystem.runnable.ShopItemUpdateTask;
import pers.floret.stallsystem.shop.ShopManager;
import pers.floret.stallsystem.util.Logger;
import pers.ketikai.minecraft.protocol.stallsystem.codec.GsonPacketCodec;
import pers.ketikai.minecraft.protocol.stallsystem.util.Entry;
import pers.ketikai.minecraft.tags.stallsystem.Tags;

import java.util.Objects;
//import pers.floret.stallsystem.util.StartShopUtils;

@Getter
public final class StallSystem extends JavaPlugin {

    @Getter
    private static StallSystem ins;
    private ConfigManager configManager;
    private MessageManager messageManager;
    private ShopManager shopManager;
    private DataManager dataManager;
    private IStorage storage;
    private Gson gson;
    private static volatile SpigotPacketChannel channel;

    @NotNull
    public static SpigotPacketChannel channel() {
        return Objects.requireNonNull(channel);
    }

    @Override
    public void onEnable() {
//        channel = new SpigotPacketChannel(this, Tags.ID,
//                Entry.of(Configuration.ID, new GsonPacketCodec<>(Configuration.class))
//        );
        ins = this;
        this.gson = new Gson();
        this.initManager();
        Bukkit.getScheduler().runTask(this, () -> {
            if (!HookHelper.initPluginHooks(this)) {
                Bukkit.getPluginManager().disablePlugin(this);
                return;
            }
            this.configLoad();
            if (HookHelper.dragonCoreHook.isEnable()) {
                this.registerSlot();
            }
            final EventListenerRegistry registry = new EventListenerRegistry(this);
            registry.run();
            this.initDataStorage();
            this.enableMsg();
        });
        ShopItemUpdateTask.start(this);
        this.getCommand(Tags.NAME).setExecutor(new MainCmd(this));
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, "stall_system");
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public void registerSlot() {
        final YamlConfiguration yaml = new YamlConfiguration();
        final ConfigurationSection stallsystemShopEdit = yaml.createSection(CustomPacketListener.SHOP_EDIT);
        final SlotSetting slotSetting = new SlotSetting(stallsystemShopEdit);
        Config.slotSettings.put(slotSetting.getIdentifier(), slotSetting);
    }

    public void initDataStorage() {
        final ConfigManager.DataStorage dataStorage = this.configManager.getDataStorage();
        final String model = dataStorage.getModel();
        switch (model.toUpperCase()) {
//            case "JSON":
//                this.storage = new JsonData(this);
//                Logger.log("  &9" + this.getName() + "&f[&b摆摊系统&f]&9 - 已启用JSON数据存储");
//                Logger.log("");
//                break;
            case "MYSQL":
                this.storage = new MySqlStorage();
                Logger.log("  &9" + this.getName() + "&f[&b摆摊系统&f]&9 - 已启用MySQL数据存储");
                Logger.log("");
                break;
//            case "SQLITE":
//            default:
//                this.DB = new SQLiteData(this);
//                Logger.log("  &9" + this.getName() +"&f[&b唤醒者&f]&9 - 已启用SQLite数据存储");
//                Logger.log("");
//                break;
        }
    }

    public void initManager() {
        this.messageManager = new MessageManager( this, "1.0.0");
        this.dataManager = new DataManager();
        this.configManager = new ConfigManager(this);
        this.shopManager = new ShopManager(this);
    }

    public void configLoad() {
        Logger.log("");
        Logger.log("  &9" + this.getName() +"&f[&b摆摊系统&f]&9 - 开始载入配置数据...");
        Logger.log("&1╔═════════════════════════════════════════════════════");
        this.messageManager.load();
        this.configManager.load();
        this.shopManager.load();
        Logger.log("&1╚═════════════════════════════════════════════════════");
        Logger.log("");
    }

    void enableMsg() {
        Logger.log("");
        Logger.log("   &f>>> &3" + this.getName() + "&f[&b摆摊系统&f] &a启动成功 &6- " + this.getDescription().getVersion());
        Logger.log("   &f Author By - [&bFloret&f]");
        Logger.log("");
    }

    public void registerListener(Listener listener) {
        Bukkit.getPluginManager().registerEvents(listener, this);
    }
}
