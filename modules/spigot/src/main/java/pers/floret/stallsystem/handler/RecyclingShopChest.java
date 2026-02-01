package pers.floret.stallsystem.handler;

import net.minecraft.server.v1_12_R1.MojangsonParseException;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import pers.floret.shinycore.util.InventoryUtils;
import pers.floret.shinycore.util.nms.ItemUtils;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.config.MsgNode;
import pers.floret.stallsystem.database.DataManager;
import pers.floret.stallsystem.database.IStorage;
import pers.floret.stallsystem.shop.ShopProfile;
import pers.floret.stallsystem.util.FacingUtils;
import pers.floret.stallsystem.util.Logger;
import pers.ketikai.minecraft.tags.stallsystem.Tags;

import java.util.UUID;

/**
 * ChestShop
 * pers.floret.stallsystem.handle
 *
 * @author Floret
 * @since 2024/4/13 20:23
 */
public class RecyclingShopChest implements IHandler {

    @Override
    public boolean handle(PlayerInteractEvent e) {
        final Block block = e.getClickedBlock();
        if (block.getState() instanceof Chest) {
            final Chest chest = (Chest) block.getState();
            final Player player = e.getPlayer();
            if (this.exitsItem(chest.getInventory())) {
                Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_36));
                return false;
            }
            final BlockFace chestFacing = FacingUtils.getBlockFacing(block);
            if (chestFacing != null) {
                final Block signBlock = block.getRelative(chestFacing);
                if (signBlock.getState() instanceof Sign) {
                    Sign sign = (Sign) signBlock.getState();
                    if (sign.getLine(0).contains(Tags.ID)) {
                        final DataManager dataManager = StallSystem.getIns().getDataManager();
                        final String shopProfileKey = sign.getLine(3).split("<->")[0];
                        final String id = sign.getLine(3).split("<->")[1];
                        final UUID ownerId = UUID.fromString(id);
                        final ShopProfile shopProfile = dataManager.getPlayerTags().get(player.getUniqueId()).get(shopProfileKey);
                        if (shopProfile == null) {
                            return false;
                        }
                        if (!ownerId.equals(player.getUniqueId())) {
                            return false;
                        }
                        StallSystem.getIns().getStorage().deleteTagAsync(player, shopProfileKey, new IStorage.Callback<String>() {
                            @Override
                            public void onResult(String res) {
                                signBlock.setType(Material.AIR);
                                block.setType(Material.AIR);
                                try {
                                    final ItemStack itemStack = ItemUtils.jsonToItem(shopProfile.getShopItem().replaceAll("&", "§"));
                                    InventoryUtils.safeGiveItem(e.getPlayer(), itemStack);
                                } catch (MojangsonParseException ex) {
                                    throw new RuntimeException(ex);
                                }
                            }

                            @Override
                            public void onFail() {

                            }
                        });
                    }
                }
            }
        } else if (block.getState() instanceof Sign) {
            final BlockFace signFacing = FacingUtils.getBlockFacing(block);
            if (block.getState() instanceof Sign) {
                Sign sign = (Sign) block.getState();
                if (sign.getLine(0).contains(Tags.ID)) {
                    final Player player = e.getPlayer();
                    final String shopProfileKey = sign.getLine(3).split("<->")[0];
                    final String id = sign.getLine(3).split("<->")[1];
                    final UUID ownerId = UUID.fromString(id);
                    final DataManager dataManager = StallSystem.getIns().getDataManager();
                    final ShopProfile shopProfile = dataManager.getPlayerTags().get(player.getUniqueId()).get(shopProfileKey);
                    if (shopProfile == null) {
                        return false;
                    }
                    if (!ownerId.equals(player.getUniqueId())) {
                        return false;
                    }
                    if (signFacing != null) {
                        final Block chestBlock = block.getRelative(signFacing.getOppositeFace());
                        final Chest chest = (Chest) chestBlock.getState();
                        if (RecyclingShopChest.this.exitsItem(chest.getInventory())) {
                            Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_36));
                            return false;
                        }
                        StallSystem.getIns().getStorage().deleteTagAsync(player, shopProfileKey, new IStorage.Callback<String>() {
                            @Override
                            public void onResult(String res) {
                                block.setType(Material.AIR);
                                chestBlock.setType(Material.AIR);
                                try {
                                    final ItemStack itemStack = ItemUtils.jsonToItem(shopProfile.getShopItem().replaceAll("&", "§"));
                                    InventoryUtils.safeGiveItem(e.getPlayer(), itemStack);
                                } catch (MojangsonParseException ex) {
                                    throw new RuntimeException(ex);
                                }
                            }

                            @Override
                            public void onFail() {

                            }
                        });
                    }
                }
            }
        }
        return true;
    }

    private boolean exitsItem(Inventory inventory) {
        boolean noEmpty = false;
        for (ItemStack itemStack : inventory.getStorageContents()) {
            if (!ItemUtils.isEmpty(itemStack)) {
                noEmpty = true;
            }
        }
        return noEmpty;
    }
}
