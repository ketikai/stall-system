package pers.floret.stallsystem.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import pers.floret.shinycore.event.AutoRegisterEvent;
import pers.floret.shinycore.util.nms.ItemUtils;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.handler.*;
import pers.floret.stallsystem.hooks.hook.HookHelper;
import pers.floret.stallsystem.hooks.hook.PlotHelper;

/**
 * StallSystem
 * pers.floret.chestshop.listener
 *
 * @author Floret
 * @since 2024/4/10 8:30
 */
@AutoRegisterEvent
public class PlayerInteractListener extends ListenerBase {

    public PlayerInteractListener(StallSystem ins) {
        super(ins);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent e) {
        if (!e.hasBlock()) {
            return;
        }
        final String name = e.getAction().name();
        final Player player = e.getPlayer();
        if (name.contains("LEFT") && player.isSneaking()) {
            final IHandler iHandler = new RecyclingShopChest();
            iHandler.handle(e);
        }
        if (!name.contains("RIGHT")) {
            return;
        }

        if (!player.isSneaking()) {
            if (HookHelper.plotSquaredHook.isEnable()) {
                if (PlotHelper.isOwner(player, e.getClickedBlock())) {
                    final IHandler openShopInventory = new OpenShopInventory();
                    openShopInventory.handle(e);
                }
            }else {
                final IHandler openShopInventory = new OpenShopInventory();
                openShopInventory.handle(e);
            }
        }

        final IHandler openChestShop = new OpenShopEdit();
        openChestShop.handle(e);

        final IHandler openShop = new OpenShop();
        openShop.handle(e);

        final ItemStack itemStack = e.getItem();

        if (ItemUtils.isEmpty(itemStack)) {
            return;
        }

        final IHandler placeShopChest = new PlaceShopChest();
        placeShopChest.handle(e);
    }
}
