package pers.floret.stallsystem.shop;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.server.v1_12_R1.MojangsonParseException;
import org.bukkit.Material;
import org.bukkit.block.Chest;
import org.bukkit.inventory.ItemStack;
import pers.floret.shinycore.util.nms.ItemUtils;

import java.util.List;

/**
 * ChestShop
 * pers.floret.chestshop.shop
 *
 * @author Floret
 * @since 2024/4/12 22:34
 */
@Data
@AllArgsConstructor
public class SignData {
    private String modelName;
    private String type;
    private String item;
    private double infoOffsetY;
    private double itemOffsetY;
    private List<String> info;

    public ItemStack getItemStack() {
        try {
            final String str = this.item.replaceAll("&", "§");
            return ItemUtils.jsonToItem(str);
        } catch (MojangsonParseException e) {
            return new ItemStack(Material.AIR);
        }
    }

    public int getCount(Chest chest) {
        int count = 0;
        switch (this.type) {
            case "SELL":
                count = getShopItemCount(chest, this.getItemStack());
                break;
            case "BUY":
                count = getEmptyItemCount(chest, this.getItemStack());
                break;
        }
        return count;
    }

    private int getShopItemCount(Chest chest, ItemStack item) {
        int shopItemCount = 0;
        for (ItemStack itemStack : chest.getInventory().getStorageContents()) {
            if (ItemUtils.notEmpty(itemStack) && itemStack.isSimilar(item)) {
                shopItemCount += itemStack.getAmount();
            }
        }
        return shopItemCount;
    }

    private int getEmptyItemCount(Chest chest, ItemStack item) {
        int emptyItemCount = 0;
        for (ItemStack itemStack : chest.getInventory().getStorageContents()) {
            if (ItemUtils.isEmpty(itemStack)) {
                emptyItemCount += 64;
                continue;
            }
            if (itemStack.isSimilar(item) && itemStack.getAmount() != 64) {
                emptyItemCount += 64 - itemStack.getAmount();
            }
        }
        return emptyItemCount;
    }
}
