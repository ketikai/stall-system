package pers.floret.stallsystem.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import pers.floret.shinycore.util.Strings;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.util.Logger;

import java.io.File;
import java.util.EnumMap;

public final class MessageManager {
    // enumMap通常情况下效率比其他类型map更好
    private final EnumMap<MsgNode, String> MESSAGE_MAP = new EnumMap<>(MsgNode.class);
    private final StallSystem ins;
    private final String MESSAGE_NOW_VERSION;

    public MessageManager(StallSystem ins, String MESSAGE_NOW_VERSION) {
        this.ins = ins;
        this.MESSAGE_NOW_VERSION = MESSAGE_NOW_VERSION;
    }

    public void load() {
        File file = new File(this.ins.getDataFolder(), "lang/message.yml"); // 读取配置文件路径
        if (!file.exists()) {
            this.ins.saveResource("lang/message.yml", false);
        }
        FileConfiguration yaml = YamlConfiguration.loadConfiguration(file); // 读取配置文件
        // 将消息枚举与配置文件中的对应项绑定到 MESSAGE_MAP 上
        for (MsgNode msgNode : MsgNode.values()) {
            MESSAGE_MAP.put(msgNode, yaml.getString(msgNode.name(), ""));
        }
        messageUpdate();
    }

    public String get(MsgNode msg) {
        return Strings.colors(MESSAGE_MAP.get(msg));
    }

    private void messageUpdate() {
        if (get(MsgNode.MESSAGE_VERSION).equals(MESSAGE_NOW_VERSION)) return;
        Logger.log(Strings.replace(get(MsgNode.MESSAGE_NEW), MESSAGE_NOW_VERSION));
        this.ins.saveResource("lang/message.yml", true);
        Logger.log(Strings.replace(get(MsgNode.MESSAGE_UPDATE), MESSAGE_NOW_VERSION));
    }
}
