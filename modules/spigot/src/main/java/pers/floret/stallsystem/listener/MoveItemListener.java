package pers.floret.stallsystem.listener;

import org.bukkit.block.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.inventory.ItemStack;
import pers.floret.shinycore.event.AutoRegisterEvent;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.shop.SignData;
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
public class MoveItemListener extends ListenerBase {

    public MoveItemListener(StallSystem ins) {
        super(ins);
    }

    @EventHandler
    public void onItemMove(InventoryMoveItemEvent e) {
        // 检查移动的物品来源是不是漏斗
        final Block sourceBlock = e.getSource().getLocation().getBlock();
        final Block destinationBlock = e.getDestination().getLocation().getBlock();
        if (sourceBlock.getState() instanceof Hopper && destinationBlock.getState() instanceof Chest) {
            final BlockFace chestFacing = FacingUtils.getBlockFacing(destinationBlock);
            final Block signBlock = destinationBlock.getRelative(chestFacing);
            if (!BlockUtils.isShopSign(signBlock)) {
                return;
            }
            final ItemStack itemStack = e.getItem();
            final Sign sign = (Sign) signBlock.getState();
            final String signDataJson = sign.getLine(1);
            final SignData signData = StallSystem.getIns().getGson().fromJson(signDataJson, SignData.class);
            if (itemStack.isSimilar(signData.getItemStack())) {
                return;
            }
            e.setCancelled(true);
        }
    }
}
