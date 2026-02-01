package pers.floret.stallsystem.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.block.SignChangeEvent;
import pers.floret.shinycore.event.AutoRegisterEvent;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.config.MsgNode;
import pers.floret.stallsystem.util.Logger;
import pers.ketikai.minecraft.tags.stallsystem.Tags;

/**
 * StallSystem
 * pers.floret.stallsystem.listener
 *
 * @author Floret
 * @since 2024/4/13 22:28
 */
@AutoRegisterEvent
public class SignChangeListener extends ListenerBase {

    public SignChangeListener(StallSystem ins) {
        super(ins);
    }

    @EventHandler
    public void onChange(SignChangeEvent e) {
        if (e.getLine(0).contains(Tags.ID)) {
            e.setCancelled(true);
            Logger.log(e.getPlayer(), this.ins.getMessageManager().get(MsgNode.MESSAGE_11));
        }
    }
}
