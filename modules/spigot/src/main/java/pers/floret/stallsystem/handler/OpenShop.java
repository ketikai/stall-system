package pers.floret.stallsystem.handler;

import eos.moe.dragoncore.network.PacketSender;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import pers.floret.shinycore.hooks.CoreHelper;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.config.MsgNode;
import pers.floret.stallsystem.database.DataManager;
import pers.floret.stallsystem.database.IStorage;
import pers.floret.stallsystem.listener.CustomPacketListener;
import pers.floret.stallsystem.shop.Shop;
import pers.floret.stallsystem.shop.ShopProfile;
import pers.floret.stallsystem.shop.SignData;
import pers.floret.stallsystem.util.BlockUtils;
import pers.floret.stallsystem.util.FacingUtils;
import pers.floret.stallsystem.util.Logger;

import java.util.Map;
import java.util.UUID;

/**
 * StallSystem
 * pers.floret.stallsystem.handle.interact
 *
 * @author Floret
 * @since 2024/4/16 15:54
 */
public class OpenShop implements IHandler {

    @Override
    public boolean handle(PlayerInteractEvent e) {
        final Player player = e.getPlayer();
        final Block block = e.getClickedBlock();
        if (block.getState() instanceof Chest) {
            final BlockFace chestFacing = FacingUtils.getBlockFacing(block);
            if (chestFacing == null) {
                return false;
            }
            final Block signBlock = block.getRelative(chestFacing);
            if (!BlockUtils.isShopSign(signBlock)) {
                return false;
            }
            Sign sign = (Sign) signBlock.getState();
            final String shopProfileKey = sign.getLine(3).split("<->")[0];
            final String id = sign.getLine(3).split("<->")[1];
            final UUID ownerId = UUID.fromString(id);
            if (ownerId.equals(player.getUniqueId())) {
                return false;
            }
            final DataManager dataManager = StallSystem.getIns().getDataManager();
            if (!dataManager.getPlayerTags().containsKey(ownerId)) {
                StallSystem.getIns().getStorage().getAllTagsAsync(Bukkit.getOfflinePlayer(ownerId), new IStorage.Callback<Map<String, ShopProfile>>() {
                    @Override
                    public void onResult(Map<String, ShopProfile> res) {
                        dataManager.getPlayerTags().put(ownerId, res);
                        final ShopProfile shopProfile = dataManager.getPlayerTags().get(ownerId).get(shopProfileKey);
                        e.setCancelled(true);
                        final String signDataJson = sign.getLine(1);
                        final SignData signData = StallSystem.getIns().getGson().fromJson(signDataJson, SignData.class);
                        OpenShop.this.open(player, block, shopProfile, signData);
                    }

                    @Override
                    public void onFail() {

                    }
                });
            }else {
                final ShopProfile shopProfile = dataManager.getPlayerTags().get(ownerId).get(shopProfileKey);
                e.setCancelled(true);
                final String signDataJson = sign.getLine(1);
                final SignData signData = StallSystem.getIns().getGson().fromJson(signDataJson, SignData.class);
                OpenShop.this.open(player, block, shopProfile, signData);
            }
        }
        if (block.getState() instanceof Sign) {
            if (!BlockUtils.isShopSign(block)) {
                return false;
            }
            final Sign sign = (Sign) block.getState();
            final String shopProfileKey = sign.getLine(3).split("<->")[0];
            final String id = sign.getLine(3).split("<->")[1];
            final UUID ownerId = UUID.fromString(id);
            if (ownerId.equals(player.getUniqueId())) {
                return false;
            }
            final DataManager dataManager = StallSystem.getIns().getDataManager();
            if (!dataManager.getPlayerTags().containsKey(ownerId)) {
                StallSystem.getIns().getStorage().getAllTagsAsync(Bukkit.getOfflinePlayer(ownerId), new IStorage.Callback<Map<String, ShopProfile>>() {
                    @Override
                    public void onResult(Map<String, ShopProfile> res) {
                        dataManager.getPlayerTags().put(ownerId, res);
                        final ShopProfile shopProfile = dataManager.getPlayerTags().get(ownerId).get(shopProfileKey);
                        final BlockFace signFacing = FacingUtils.getBlockFacing(block);
                        if (signFacing == null) {
                            return;
                        }
                        final Block chestBlock = block.getRelative(signFacing.getOppositeFace());
                        if (chestBlock.getState() instanceof Chest) {
                            final String signDataJson = sign.getLine(1);
                            final SignData signData = StallSystem.getIns().getGson().fromJson(signDataJson, SignData.class);
                            OpenShop.this.open(player, chestBlock, shopProfile, signData);
                        }
                    }

                    @Override
                    public void onFail() {

                    }
                });
            }else {
                final ShopProfile shopProfile = dataManager.getPlayerTags().get(ownerId).get(shopProfileKey);
                final BlockFace signFacing = FacingUtils.getBlockFacing(block);
                if (signFacing == null) {
                    return false;
                }
                final Block chestBlock = block.getRelative(signFacing.getOppositeFace());
                if (chestBlock.getState() instanceof Chest) {
                    final String signDataJson = sign.getLine(1);
                    final SignData signData = StallSystem.getIns().getGson().fromJson(signDataJson, SignData.class);
                    return this.open(player, chestBlock, shopProfile, signData);
                }
            }

        }
        return false;
    }


    private boolean open(Player player, Block block, ShopProfile shopProfile, SignData signData) {
        if (signData.getItemStack().getType().equals(Material.AIR)) {
            Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_34));
            return false;
        }
        final DataManager dataManager = StallSystem.getIns().getDataManager();
        dataManager.getPlayerCurrentBlock().put(player.getUniqueId(), block);
        if (signData.getType().equals("BUY")) {
            CoreHelper.sendPlaceholder(player, "StallSystem_Vault", String.valueOf(shopProfile.getVault()));
            CoreHelper.sendPlaceholder(player, "StallSystem_Points", String.valueOf(shopProfile.getPoints()));
            PacketSender.putClientSlotItem(player, CustomPacketListener.SHOP_BUY, signData.getItemStack());
            PacketSender.sendOpenGui(player, CustomPacketListener.SHOP_BUY);
        }
        if (signData.getType().equals("SELL")) {
            CoreHelper.sendPlaceholder(player, "StallSystem_Vault", String.valueOf(shopProfile.getVault()));
            CoreHelper.sendPlaceholder(player, "StallSystem_Points", String.valueOf(shopProfile.getPoints()));
            PacketSender.putClientSlotItem(player, CustomPacketListener.SHOP_SELL, signData.getItemStack());
            PacketSender.sendOpenGui(player, CustomPacketListener.SHOP_SELL);
        }
        return true;
    }
}
