package pers.floret.stallsystem.util;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import pers.floret.stallsystem.StallSystem;
import pers.ketikai.minecraft.tags.stallsystem.Tags;

/**
 * StallSystem
 * pers.floret.stallsystem.util
 *
 * @author Floret
 * @since 2024/4/14 23:34
 */
public class BlockUtils {

    public static boolean blockIsShop(Block block) {
        if (block.getType().equals(Material.CHEST)) {
            final BlockFace chestFacing = FacingUtils.getBlockFacing(block);
            final Block facingBlock = block.getRelative(chestFacing);
            return isShopSign(facingBlock) ||
                   isShopSign(facingBlock) ||
                   isShopSign(facingBlock) ||
                   isShopSign(facingBlock);
        }
        return false;
    }

    public static boolean isShopSign(Block block) {
        if (block.getState() instanceof Sign) {
            Sign sign = (Sign) block.getState();
            return sign.getLine(0).contains(Tags.ID);
        }
        return false;
    }
}
