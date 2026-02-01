package pers.floret.stallsystem.shop;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import pers.floret.shinycore.config.ItemTranslate;
import pers.floret.shinycore.script.function.Function;
import pers.floret.shinycore.util.nms.ItemUtils;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.config.MsgNode;

import java.util.ArrayList;
import java.util.List;

/**
 * ChestShop
 * pers.floret.chestshop.shop
 *
 * @author Floret
 * @since 2024/4/10 16:33
 */

/**
 * Shop类用于表示一个商店，封装了商店的各种属性。
 */
@Getter
public class Shop {
    private String type; // 商店类型
    private Function placeCondition; // 商店放置条件
    private List<String> info; // 商店信息
    private double infoOffsetY; // 信息偏移Y轴值
    private double itemOffsetY; // 物品偏移Y轴值
    private float rate; // 商店评级
    private String model; // 商店模型

    /**
     * Shop构造函数，从配置节中加载商店信息。
     *
     * @param section 配置节，包含商店的所有配置信息。
     */
    public Shop(ConfigurationSection section) {
        this.type = section.getString("type"); // 初始化商店类型
        this.placeCondition = Function.parse(section.getString("placeCondition"), "placeCondition"); // 初始化商店放置条件
        this.info = section.getStringList("info"); // 初始化商店信息列表
        this.infoOffsetY = section.getDouble("infoOffsetY"); // 初始化信息偏移Y轴值
        this.itemOffsetY = section.getDouble("itemOffsetY"); // 初始化物品偏移Y轴值
        this.rate = (float) section.getDouble("rate"); // 初始化商店评级
        this.model = section.getString("model"); // 初始化商店模型
    }

    public SignData getSignData(Player player, ItemStack itemStack, double vault, int gold) {
        final List<String> info = new ArrayList<>(this.info);
        final String vaultStr = vault == -1 ?
                StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_16) : String.valueOf(vault);
        final String goldStr = gold == -1 ?
                StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_16) : String.valueOf(gold);
        final String tradeName = itemStack.getType().equals(Material.AIR) ?
                StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_15) : ItemTranslate.getIns().getDisplayName(itemStack);
        final String type = this.type.equals("SELL") ?
                StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_17) : StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_18);
        info.replaceAll( v -> {
            v = v.replace("{trade_name}", tradeName)
                    .replace("{owner}", player.getName())
                    .replace("{vault}", vaultStr)
                    .replace("{gold}", goldStr)
                    .replace("{type}", type);
            return v;
        });
        return new SignData(this.model, this.type, ItemUtils.itemToJson(itemStack), this.infoOffsetY, this.itemOffsetY, info);
    }
}
