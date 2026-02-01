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
import org.bukkit.inventory.PlayerInventory;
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
public class ShopItemSell implements IGuiHandler {

    @Override
    public void run(Player player, String guiName, List<String> data) {
        final DataManager dataManager = StallSystem.getIns().getDataManager();
        final Block block = dataManager.getPlayerCurrentBlock().get(player.getUniqueId());
        if (block == null) {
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
                Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_27));
                return;
            }
            final Sign sign = (Sign) signBlock.getState();
            final String signDataJson = sign.getLine(1);
            final SignData signData = StallSystem.getIns().getGson().fromJson(signDataJson, SignData.class);
            final int count = signData.getCount(chest);

            if (amount > count) {
                Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_28));
                return;
            }

            final String shopProfileKey = sign.getLine(3).split("<->")[0];
            final String id = sign.getLine(3).split("<->")[1];
            final UUID ownerId = UUID.fromString(id);
            final ShopProfile shopProfile = dataManager.getPlayerTags().get(ownerId).get(shopProfileKey);
            final OfflinePlayer owner = Bukkit.getOfflinePlayer(ownerId);
            final double vault = shopProfile.getVault() * amount;
            if (!VaultHelper.has(owner, vault)) {
                final int vaultCount = (int) (VaultHelper.getMoney(owner) / shopProfile.getVault());
                Logger.log(player, Strings.replace(StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_29), vaultCount));
                return;
            }

            final int points = shopProfile.getPoints() * amount;
            final int pointsVal = PointsHelper.getPoints(owner);
            if (pointsVal < points) {
                final int goldCount = pointsVal / shopProfile.getPoints();
                Logger.log(player, Strings.replace(StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_30), goldCount));
                return;
            }

            final ItemStack itemStack = signData.getItemStack().clone();

            if (!this.checkItem(player, itemStack, amount)) {
                Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_32));
                return;
            }

            if (!this.checkInvEmptySlot(chest.getInventory(), amount)) {
                Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_31));
                return;
            }

            VaultHelper.takeMoney(owner, vault);
            PointsHelper.takePoints(owner, points);

            final ShopManager sm = StallSystem.getIns().getShopManager();
            final Shop shop = sm.getShops().get(shopProfile.getShopKey());
            final float rate = shop.getRate();
            final double finalVault = vault - vault * rate;
            final int finalPoints = (int) (points - points * rate);

            VaultHelper.addMoney(player, finalVault);
            PointsHelper.addPoints(owner, finalPoints);

            final Player ownerPlayer = owner.getPlayer();

            final String displayName = ItemTranslate.getIns().getDisplayName(itemStack);

            if (ownerPlayer != null) {
//                StartShopUtils.syncData(ownerPlayer);
                final String sellMessage = Strings.replace(StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_38),
                        player.getName(), displayName, amount);
                Logger.log(ownerPlayer, sellMessage);
            }

            this.takeItems(player, itemStack, amount);

            this.giveItems(chest.getInventory(), itemStack, amount);


            final String message = Strings.replace(StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_33),
                    displayName, amount);
            Logger.log(player, message);

        }
    }

    private void giveItems(Inventory inventory, ItemStack itemStack, int amount) {
        while (amount >= 64) {
            itemStack.setAmount(64);
            inventory.addItem(itemStack);
            amount = amount - 64;
        }
        itemStack.setAmount(amount);
        inventory.addItem(itemStack);
    }

    private boolean checkInvEmptySlot(Inventory inventory, int amount) {
        int emptySlots = 0;
        for (ItemStack item : inventory.getStorageContents()) {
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

    private boolean checkItem(Player player, ItemStack itemStack, int amount) {
        PlayerInventory playerInventory = player.getInventory();
        int count = 0;
        ItemStack[] itemStacks = playerInventory.getStorageContents();

        for (ItemStack item : itemStacks) {
            if (!ItemUtils.isEmpty(item) && item.isSimilar(itemStack)) {
                int itemAmount = item.getAmount();
                count += itemAmount;
            }
        }

        return count >= amount;
    }

    private void takeItems(Player player, ItemStack itemStack, int amount) {
        final PlayerInventory inventory = player.getInventory();
        final ItemStack[] contents = player.getInventory().getStorageContents();
        int remaining = amount;

        for (int i = 0; i < contents.length; i++) {
            final ItemStack item = contents[i];
            if (item == null || item.getType().equals(Material.AIR)) {
                continue;
            }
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
