package pers.floret.stallsystem.dragoncore.impl;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import pers.floret.shinycore.util.NumberUtils;
import pers.floret.shinycore.util.nms.ItemUtils;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.config.ConfigManager;
import pers.floret.stallsystem.config.MsgNode;
import pers.floret.stallsystem.database.DataManager;
import pers.floret.stallsystem.database.IStorage;
import pers.floret.stallsystem.dragoncore.IGuiHandler;
import pers.floret.stallsystem.shop.Shop;
import pers.floret.stallsystem.shop.ShopManager;
import pers.floret.stallsystem.shop.ShopProfile;
import pers.floret.stallsystem.shop.SignData;
import pers.floret.stallsystem.util.BlockUtils;
import pers.floret.stallsystem.util.FacingUtils;
import pers.floret.stallsystem.util.Logger;

import java.util.List;
import java.util.UUID;

/**
 * StallSystem
 * pers.floret.stallsystem.dragoncore.impl
 *
 * @author Floret
 * @since 2024/4/17 15:35
 */
public class EditShopInfo implements IGuiHandler {
    @Override
    public void run(Player player, String guiName, List<String> data) {
        final DataManager dataManager = StallSystem.getIns().getDataManager();
        final ItemStack slotItem = dataManager.getPlayerCurrentItem().get(player.getUniqueId());
        if (ItemUtils.isEmpty(slotItem)) {
            Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_20));
            return;
        }
        final Block block = dataManager.getPlayerCurrentBlock().get(player.getUniqueId());
        if (block == null) {
            return;
        }

        final ConfigManager configManager = StallSystem.getIns().getConfigManager();
        final List<String> limitLore = configManager.getLimitLore();
        if (slotItem.hasItemMeta()) {
            final ItemMeta itemMeta = slotItem.getItemMeta();
            if (itemMeta.hasLore()) {
                final List<String> lore = itemMeta.getLore();
                for (String str : lore) {
                    for (String limit : limitLore) {
                        if (str.equals(limit) || str.contains(limit)) {
                            Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_41));
                            return;
                        }
                    }
                }
            }
        }

        final BlockFace chestFacing = FacingUtils.getBlockFacing(block);
        final Block signBlock = block.getRelative(chestFacing);
        if (!BlockUtils.isShopSign(signBlock)) {
            return;
        }

        final double vault = NumberUtils.toDouble(data.get(0), -1);
        final int points = NumberUtils.toInt(data.get(1), -1);

        if (vault < 0 || points < 0) {
            Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_19));
            return;
        }

        final Sign sign = (Sign) signBlock.getState();
        final String shopProfileKey = sign.getLine(3).split("<->")[0];
        final ShopProfile shopProfile = dataManager.getPlayerTags().get(player.getUniqueId()).get(shopProfileKey);
        final String shopKey = shopProfile.getShopKey();
        final ShopManager sm = StallSystem.getIns().getShopManager();
        final Shop shop = sm.getShops().get(shopKey);
        final ItemStack itemStack = slotItem.clone();
        itemStack.setAmount(1);
        final SignData newSignData = shop.getSignData(player, itemStack, vault, points);
        final String newSignDataJson = StallSystem.getIns().getGson().toJson(newSignData).replaceAll("§", "&");
        sign.setLine(1, newSignDataJson);
        shopProfile.setVault(vault);
        shopProfile.setPoints(points);
        StallSystem.getIns().getStorage().setTagAsync(player, shopProfileKey, shopProfile, new IStorage.Callback<ShopProfile>() {
            @Override
            public void onResult(ShopProfile res) {
                sign.update();
            }

            @Override
            public void onFail() {

            }
        });
    }
}
