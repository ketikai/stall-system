package pers.floret.stallsystem.handler;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.database.DataManager;
import pers.floret.stallsystem.listener.CustomPacketListener;
import pers.floret.stallsystem.shop.ShopProfile;
import pers.floret.stallsystem.util.BlockUtils;
import pers.floret.stallsystem.util.FacingUtils;

import java.util.Map;
import java.util.UUID;

/**
 * StallSystem
 * pers.floret.stallsystem.handle.interact
 *
 * @author Floret
 * @since 2024/4/16 15:54
 */
public class OpenShopEdit implements IHandler {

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
            if (!player.isSneaking()) {
                return false;
            }
            e.setCancelled(true);
            final ItemStack mainHand = player.getInventory().getItemInMainHand();
            if (mainHand.getType().equals(Material.HOPPER)) {
                return false;
            }
            final Sign sign = (Sign) signBlock.getState();
            final String shopProfileKey = sign.getLine(3).split("<->")[0];
            final String id = sign.getLine(3).split("<->")[1];
            final UUID ownerId = UUID.fromString(id);
            if (!ownerId.equals(player.getUniqueId())) {
                return false;
            }
            final DataManager dataManager = StallSystem.getIns().getDataManager();
            final ShopProfile shopProfile = dataManager.getPlayerTags().get(player.getUniqueId()).get(shopProfileKey);
            if (shopProfile == null) {
                return false;
            }
//            final String signDataJson = sign.getLine(1);
//            final SignData signData = StallSystem.getIns().getGson().fromJson(signDataJson, SignData.class);
            return this.open(player, block);
        }
        if (block.getState() instanceof Sign) {
            if (!BlockUtils.isShopSign(block)) {
                return false;
            }
            if (!player.isSneaking()) {
                return false;
            }
            e.setCancelled(true);
            final ItemStack mainHand = player.getInventory().getItemInMainHand();
            if (mainHand.getType().equals(Material.HOPPER)) {
                return false;
            }
            final Sign sign = (Sign) block.getState();
            final String shopProfileKey = sign.getLine(3).split("<->")[0];
            final String id = sign.getLine(3).split("<->")[1];
            final UUID ownerId = UUID.fromString(id);
            if (!ownerId.equals(player.getUniqueId())) {
                return false;
            }
            final DataManager dataManager = StallSystem.getIns().getDataManager();
            final ShopProfile shopProfile = dataManager.getPlayerTags().get(player.getUniqueId()).get(shopProfileKey);
            if (shopProfile == null) {
                return false;
            }
            final BlockFace signFacing = FacingUtils.getBlockFacing(block);
            if (signFacing == null) {
                return false;
            }
            final Block chestBlock = block.getRelative(signFacing.getOppositeFace());
            if (chestBlock.getState() instanceof Chest) {
//                final String signDataJson = sign.getLine(1);
//                final SignData signData = StallSystem.getIns().getGson().fromJson(signDataJson, SignData.class);
                return this.open(player, chestBlock);
            }
        }
        return false;
    }

    private boolean open(Player player, Block block) {
        final DataManager dataManager = StallSystem.getIns().getDataManager();
        dataManager.getPlayerCurrentBlock().put(player.getUniqueId(), block);
        final Inventory inventory = Bukkit.createInventory(player, 9, CustomPacketListener.SHOP_EDIT);
        player.openInventory(inventory);
//        final ItemStack itemStack = signData.getItemStack();
//        PacketSender.putClientSlotItem(player, CustomPacketListener.SHOP_EDIT, itemStack);
        return true;
    }
}
