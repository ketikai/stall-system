package pers.floret.stallsystem.runnable;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.*;
import org.bukkit.scheduler.BukkitRunnable;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.shop.SignData;
import pers.floret.stallsystem.util.BlockUtils;
import pers.floret.stallsystem.util.FacingUtils;

/**
 * StallSystem
 * pers.floret.stallsystem.runnable
 *
 * @author Floret
 * @since 2024/4/15 23:05
 */
public class ShopItemUpdateTask extends BukkitRunnable {

    public static void start(StallSystem ins) {
        new ShopItemUpdateTask().runTaskTimer(ins, 0, 20);
    }

    @Override
    public void run() {
        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                for (BlockState blockState : chunk.getTileEntities()) {
                    if (blockState instanceof Chest) {
                        final Block block = blockState.getBlock();
                        final Chest chest = (Chest) blockState;
                        final BlockFace chestFacing = FacingUtils.getBlockFacing(block);
                        final Block facingBlock = block.getRelative(chestFacing);
                        if (BlockUtils.isShopSign(facingBlock)) {
                            final Sign sign = (Sign) facingBlock.getState();
                            final String signDataJson = sign.getLine(1);
                            final SignData signData = StallSystem.getIns().getGson().fromJson(signDataJson, SignData.class);
                            if (signData == null) {
                                continue;
                            }
                            final int count = signData.getCount(chest);
                            sign.setLine(2, String.valueOf(count));
                            sign.update();
                        }
                    }
                }
            }
        }
    }
}
