package pers.floret.stallsystem.listener;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import pers.floret.shinycore.event.AutoRegisterEvent;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.util.BlockUtils;
import pers.floret.stallsystem.util.FacingUtils;

/**
 * StallSystem
 * pers.floret.stallsystem.listener
 *
 * @author Floret
 * @since 2024/4/13 22:28
 */
@AutoRegisterEvent
public class BlockBreakListener extends ListenerBase {

    public BlockBreakListener(StallSystem ins) {
        super(ins);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent e) {
        final Block block = e.getBlock();
        if (block.getState() instanceof Chest) {
            final BlockFace chestFacing = FacingUtils.getBlockFacing(block);
            if (chestFacing == null) {
                return;
            }
            final Block signBlock = block.getRelative(chestFacing);
            if (!BlockUtils.isShopSign(signBlock)) {
                return;
            }
            e.setCancelled(true);
        }
        if (BlockUtils.isShopSign(block)) {
            e.setCancelled(true);
        }
    }
}
