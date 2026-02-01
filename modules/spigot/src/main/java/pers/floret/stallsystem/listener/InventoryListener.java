package pers.floret.stallsystem.listener;

import eos.moe.dragoncore.network.PacketSender;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import pers.floret.shinycore.event.AutoRegisterEvent;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.database.DataManager;

/**
 * StallSystem
 * pers.floret.stallsystem.listener
 *
 * @author Floret
 * @since 2024/6/1 0:04
 */
@AutoRegisterEvent
public class InventoryListener extends ListenerBase {

    public InventoryListener(StallSystem ins) {
        super(ins);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (e.getView().getTitle().equals(CustomPacketListener.SHOP_EDIT)) {
            e.setCancelled(true);
            if (e.getWhoClicked() instanceof Player) {
                final Player player = (Player) e.getWhoClicked();
                final ItemStack currentItem = e.getCurrentItem();
                if (currentItem != null) {
                    PacketSender.putClientSlotItem(player, CustomPacketListener.SHOP_EDIT, currentItem);
                    final DataManager dataManager = this.ins.getDataManager();
                    dataManager.getPlayerCurrentItem().put(player.getUniqueId(), currentItem);
                }
            }
        }
    }

    @EventHandler
    public void onClick(InventoryCloseEvent e) {
        if (e.getView().getTitle().equals(CustomPacketListener.SHOP_EDIT)) {
            if (e.getPlayer() instanceof Player) {
                final Player player = (Player) e.getPlayer();
                final ItemStack itemStack = new ItemStack(Material.AIR);
                PacketSender.putClientSlotItem(player, CustomPacketListener.SHOP_EDIT, itemStack);
                final DataManager dataManager = this.ins.getDataManager();
                dataManager.getPlayerCurrentItem().put(player.getUniqueId(), itemStack);
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTitle().equals(CustomPacketListener.SHOP_EDIT)) {
            e.setCancelled(true);
        }
    }
}
