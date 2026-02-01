package pers.floret.stallsystem.listener;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockPlaceEvent;
import pers.floret.shinycore.event.AutoRegisterEvent;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.config.MsgNode;
import pers.floret.stallsystem.util.BlockUtils;
import pers.floret.stallsystem.util.Logger;

/**
 * StallSystem
 * pers.floret.chestshop.listener
 *
 * @author Floret
 * @since 2024/4/10 8:30
 */
@AutoRegisterEvent
public class PlayerPlaceListener extends ListenerBase {

    public PlayerPlaceListener(StallSystem ins) {
        super(ins);
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent e) {
        final Block block = e.getBlockPlaced();
        if (block.getType() == Material.CHEST) {
            final Block westBlock = block.getRelative(BlockFace.WEST);
            final Block southBlock = block.getRelative(BlockFace.SOUTH);
            final Block northBlock = block.getRelative(BlockFace.NORTH);
            final Block estBlock = block.getRelative(BlockFace.EAST);

            if (this.blockRoundIsShop(westBlock) ||
                    this.blockRoundIsShop(southBlock) ||
                    this.blockRoundIsShop(northBlock) ||
                    this.blockRoundIsShop(estBlock)) {
                e.setBuild(false);
                e.setCancelled(true);
                Logger.log(e.getPlayer(), this.ins.getMessageManager().get(MsgNode.MESSAGE_9));
            }
        }
        if (block.getType() == Material.WALL_SIGN) {
            final Block westBlock = block.getRelative(BlockFace.WEST);
            final Block southBlock = block.getRelative(BlockFace.SOUTH);
            final Block northBlock = block.getRelative(BlockFace.NORTH);
            final Block estBlock = block.getRelative(BlockFace.EAST);
            if (BlockUtils.blockIsShop(westBlock) ||
                    BlockUtils.blockIsShop(southBlock) ||
                    BlockUtils.blockIsShop(northBlock) ||
                    BlockUtils.blockIsShop(estBlock)) {
                e.setBuild(false);
                e.setCancelled(true);
                Logger.log(e.getPlayer(), this.ins.getMessageManager().get(MsgNode.MESSAGE_14));
            }
        }
    }


    private boolean blockRoundIsShop(Block block) {
        if (block.getType().equals(Material.CHEST)) {
            final Block westBlock = block.getRelative(BlockFace.WEST);
            final Block southBlock = block.getRelative(BlockFace.SOUTH);
            final Block northBlock = block.getRelative(BlockFace.NORTH);
            final Block estBlock = block.getRelative(BlockFace.EAST);
            return BlockUtils.isShopSign(westBlock) ||
                    BlockUtils.isShopSign(southBlock) ||
                    BlockUtils.isShopSign(northBlock) ||
                    BlockUtils.isShopSign(estBlock);
        }
        return false;
    }
}
