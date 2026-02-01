package pers.floret.stallsystem.listener;

import org.bukkit.event.Listener;
import pers.floret.stallsystem.StallSystem;

/**
 * ChestShop
 * pers.floret.chestshop.listener
 *
 * @author Floret
 * @since 2024/4/10 8:30
 */
public class ListenerBase implements Listener {

    public final StallSystem ins;

    public ListenerBase(StallSystem ins) {
        this.ins = ins;
    }
}
