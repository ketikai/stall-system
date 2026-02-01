package pers.floret.stallsystem.dragoncore.impl;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import pers.floret.shinycore.config.ItemTranslate;
import pers.floret.shinycore.hooks.PointsHelper;
import pers.floret.shinycore.hooks.VaultHelper;
import pers.floret.shinycore.util.NumberUtils;
import pers.floret.shinycore.util.Strings;
import pers.floret.shinycore.util.nms.ItemUtils;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.config.MsgNode;
import pers.floret.stallsystem.database.DataManager;
import pers.floret.stallsystem.dragoncore.IGuiHandler;
import pers.floret.stallsystem.shop.Shop;
import pers.floret.stallsystem.shop.ShopManager;
import pers.floret.stallsystem.shop.ShopProfile;
import pers.floret.stallsystem.shop.SignData;
import pers.floret.stallsystem.util.BlockUtils;
import pers.floret.stallsystem.util.FacingUtils;
import pers.floret.stallsystem.util.Logger;
//import pers.floret.stallsystem.util.StartShopUtils;

import java.util.List;
import java.util.UUID;

/**
 * StallSystem
 * pers.floret.stallsystem.dragoncore.impl
 *
 * @author Floret
 * @since 2024/4/17 15:35
 */
public class ShopItemBuy implements IGuiHandler {

    @Override
    public void run(Player player, String guiName, List<String> data) {
        final DataManager dm = StallSystem.getIns().getDataManager();
//        final int points = PlayerProfileHelper.INSTANCE.getPlayersProfile().get(player.getName()).getCurrency().get("绑定点券");
        final Block block = dm.getPlayerCurrentBlock().get(player.getUniqueId());
        if (block.getType().equals(Material.AIR)) {
            Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_35));
            return;
        }

        final Block chestBlock = block.getWorld().getBlockAt(block.getLocation());

        final BlockFace chestFacing = FacingUtils.getBlockFacing(chestBlock);
        if (chestBlock.getState() instanceof Chest) {
            final Chest chest = (Chest) chestBlock.getState();
            final Block signBlock = chestBlock.getRelative(chestFacing);
            if (!BlockUtils.isShopSign(signBlock)) {
                return;
            }
            int amount = NumberUtils.toInt(data.get(0), -1);
            if (amount <= 0) {
                Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_21));
                return;
            }
            final Sign sign = (Sign) signBlock.getState();
            final String signDataJson = sign.getLine(1);
            final SignData signData = StallSystem.getIns().getGson().fromJson(signDataJson, SignData.class);
            final int count = signData.getCount(chest);

            if (amount > count) {
                Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_22));
                return;
            }
            final String shopProfileKey = sign.getLine(3).split("<->")[0];
            final String id = sign.getLine(3).split("<->")[1];
            final UUID ownerId = UUID.fromString(id);
            final DataManager dataManager = StallSystem.getIns().getDataManager();
            final ShopProfile shopProfile = dataManager.getPlayerTags().get(ownerId).get(shopProfileKey);
            final double vault = shopProfile.getVault() * amount;
            if (!VaultHelper.has(player, vault)) {
                Logger.log(player, Strings.replace(StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_25), vault));
                return;
            }

            final int gold = shopProfile.getPoints() * amount;
            if (PointsHelper.getPoints(player) < gold) {
                Logger.log(player, Strings.replace(StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_26), gold));
                return;
            }

            final ItemStack itemStack = signData.getItemStack().clone();
            if (!this.checkInvEmptySlot(player, amount)) {
                Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_24));
                return;
            }

            VaultHelper.takeMoney(player, vault);
            PointsHelper.takePoints(player, gold);

            final OfflinePlayer owner = Bukkit.getPlayer(ownerId);
            final ShopManager sm = StallSystem.getIns().getShopManager();
            final Shop shop = sm.getShops().get(shopProfile.getShopKey());
            final float rate = shop.getRate();
            final double finalVault = vault - vault * rate;
            final int finalPoints = (int) (gold - gold * rate);
            VaultHelper.addMoney(owner, finalVault);
            PointsHelper.addPoints(owner, finalPoints);

            final Player ownerPlayer = owner.getPlayer();

            final String displayName = ItemTranslate.getIns().getDisplayName(itemStack);

            if (ownerPlayer != null) {
//                StartShopUtils.syncData(ownerPlayer);
                final String buyMessage = Strings.replace(StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_37),
                        player.getName(), displayName, amount, (int)finalVault, finalPoints);
                Logger.log(owner.getPlayer(), buyMessage);
            }

            this.takeItems(chest.getInventory(), itemStack, amount);

            this.giveItems(player, itemStack, amount);


            final String message = Strings.replace(StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_23),
                    displayName, amount);
            Logger.log(player, message);

        }
    }

    private void giveItems(Player player, ItemStack itemStack, int amount) {
        while (amount >= 64) {
            itemStack.setAmount(64);
            player.getInventory().addItem(itemStack);
            amount = amount - 64;
        }
        itemStack.setAmount(amount);
        player.getInventory().addItem(itemStack);
    }

    private boolean checkInvEmptySlot(Player player, int amount) {
        int emptySlots = 0;
        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (ItemUtils.isEmpty(item)) {
                emptySlots++;
            }
        }
        int count = 1;
        int remaining = amount;
        while (remaining >= 64) {
            remaining  = remaining % 64;
            count++;
        }
        return emptySlots >= count;
    }

    private void takeItems(Inventory inventory, ItemStack itemStack, int amount) {
        ItemStack[] contents = inventory.getStorageContents();
        int remaining = amount;

        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];

            if (item.isSimilar(itemStack)) {
                if (item.getAmount() >= remaining) {
                    item.setAmount(item.getAmount() - remaining);
                    break;
                } else {
                    remaining -= item.getAmount();
                    inventory.setItem(i, new ItemStack(Material.AIR));
                }
            }
        }
    }
}
