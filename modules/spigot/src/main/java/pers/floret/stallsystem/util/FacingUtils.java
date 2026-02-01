package pers.floret.stallsystem.util;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.material.MaterialData;

/**
 * ChestShop
 * pers.floret.chestshop.util
 *
 * @author Floret
 * @since 2024/4/12 18:00
 */
public class FacingUtils {

    public static BlockFace getFacingFromPlayerYaw(double yaw) {
        // 根据玩家的朝向来确定箱子的朝向
        if (yaw >= 45 && yaw < 135) {
            return BlockFace.WEST;
        } else if (yaw >= 135 && yaw < 225) {
            return BlockFace.NORTH;
        } else if (yaw >= 225 && yaw < 315) {
            return BlockFace.EAST;
        } else {
            return BlockFace.SOUTH;
        }
    }

    public static BlockFace getBlockFacing(Block block) {
        MaterialData data = block.getState().getData();
        switch (data.getData()) {
            case 2:
                return BlockFace.NORTH;
            case 3:
                return BlockFace.SOUTH;
            case 4:
                return BlockFace.WEST;
            case 5:
                return BlockFace.EAST;
            default:
                return null;
        }
    }

//    public static BlockFace getChestFacing(Block block) {
//        if (block.getState() instanceof Chest) {
//            MaterialData data = block.getState().getData();
//            switch (data.getData()) {
//                case 2:
//                    return BlockFace.NORTH;
//                case 3:
//                    return BlockFace.SOUTH;
//                case 4:
//                    return BlockFace.WEST;
//                case 5:
//                    return BlockFace.EAST;
//                default:
//                    return null;
//            }
//        }
//        return null;
//    }

    public static void setChestFacing(Block block, BlockFace blockFace) {
        if (block.getState() instanceof Chest) {
            final BlockState chest = block.getState();
            MaterialData data = block.getState().getData();
            // 获取箱子的朝向
            switch (blockFace) {
                case NORTH:
                    data.setData((byte) 2);
                    break;
                case SOUTH:
                    data.setData((byte) 3);
                    break;
                case WEST:
                    data.setData((byte) 4);
                    break;
                case EAST:
                    data.setData((byte) 5);
                    break;
            }
            chest.setData(data);
            chest.update();
        }
    }
}
