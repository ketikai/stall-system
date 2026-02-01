package pers.floret.stallsystem.handler;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.database.DataManager;
import pers.floret.stallsystem.shop.ShopProfile;
import pers.floret.stallsystem.util.BlockUtils;
import pers.floret.stallsystem.util.FacingUtils;

import java.util.UUID;

/**
 * StallSystem
 * pers.floret.stallsystem.handle.interact
 *
 * @author Floret
 * @since 2024/4/16 15:54
 */
public class OpenShopInventory implements IHandler {

    @Override
    public boolean handle(PlayerInteractEvent e) {
        final Player player = e.getPlayer();
        if (player.isSneaking()) {
            return false;
        }
        final Block block = e.getClickedBlock();
        if (block.getState() instanceof Chest) {
            final boolean cancel = this.clickChest(player, block);
            if (cancel) {
                e.setCancelled(true);
            }
        }
        if (block.getState() instanceof Sign) {
            return clickSign(player, block);
        }
        return false;
    }

    public boolean clickChest(Player player, Block block) {
        final BlockFace chestFacing = FacingUtils.getBlockFacing(block);
        if (chestFacing == null) {
            return false;
        }
        final Block signBlock = block.getRelative(chestFacing);
        if (!BlockUtils.isShopSign(signBlock)) {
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
        return shopProfile == null;
    }

    public boolean clickSign(Player player, Block block) {
        if (!BlockUtils.isShopSign(block)) {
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
            final Chest chest = (Chest) chestBlock.getState();
            player.openInventory(chest.getInventory());
            return true;
        }
        return false;
    }
}
