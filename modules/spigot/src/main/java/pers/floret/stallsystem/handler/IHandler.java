package pers.floret.stallsystem.handler;

import org.bukkit.event.player.PlayerInteractEvent;

/**
 * ChestShop
 * pers.floret.stallsystem.handle
 *
 * @author Floret
 * @since 2024/4/13 20:24
 */
public interface IHandler {
    boolean handle(PlayerInteractEvent e);
}
