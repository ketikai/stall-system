package pers.floret.stallsystem.listener;

import eos.moe.dragoncore.api.gui.event.CustomPacketEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import pers.floret.shinycore.event.AutoRegisterEvent;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.dragoncore.IGuiHandler;
import pers.floret.stallsystem.dragoncore.impl.EditShopInfo;
import pers.floret.stallsystem.dragoncore.impl.ShopItemBuy;
import pers.floret.stallsystem.dragoncore.impl.ShopItemSell;


@AutoRegisterEvent
public class CustomPacketListener extends ListenerBase {

    public static final String SHOP_EDIT = "stallsystem_shop_edit";
    public static final String SHOP_BUY = "stallsystem_shop_buy";
    public static final String SHOP_SELL = "stallsystem_shop_sell";

    public CustomPacketListener(StallSystem ins) {
        super(ins);
    }

    @EventHandler
    public void on(CustomPacketEvent e) {
        if (!"StallSystem".equals(e.getIdentifier())) return;

        final Player player = e.getPlayer();

        if (e.getData().get(0).equals("EditShopInfo")) {
            final IGuiHandler iGuiHandler = new EditShopInfo();
            iGuiHandler.run(player, SHOP_EDIT, e.getData().subList(1, e.getData().size()));
        }

        if (e.getData().get(0).equals("ShopItemBuy")) {
            final IGuiHandler iGuiHandler = new ShopItemBuy();
            iGuiHandler.run(player, SHOP_BUY, e.getData().subList(1, e.getData().size()));
        }

        if (e.getData().get(0).equals("ShopItemSell")) {
            final IGuiHandler iGuiHandler = new ShopItemSell();
            iGuiHandler.run(player, SHOP_SELL, e.getData().subList(1, e.getData().size()));
        }
    }

    @EventHandler
    public void onReloadCache(CustomPacketEvent e) {
        if (!"DragonCore".equals(e.getIdentifier()) || e.getData().size() != 1)
            return;
        if (!"cache_loaded".equals(e.getData().get(0)))
            return;
        this.ins.getConfigManager().sendYaml(e.getPlayer());
    }


}
