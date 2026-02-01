package pers.floret.stallsystem.hooks.hook;

import com.intellectualcrafters.plot.object.Location;
import com.intellectualcrafters.plot.object.Plot;
import com.plotsquared.bukkit.util.BukkitUtil;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

/**
 * StallSystem
 * pers.floret.stallsystem.hooks.hook
 *
 * @author Floret
 * @since 2024/5/1 16:59
 */
public class PlotHelper {

    public static boolean isOwner(Player player, Block block) {
        final Location location = BukkitUtil.getLocation(block.getLocation());
        Plot plot = location.getPlot();
        if (plot != null) {
            return plot.isOwner(player.getUniqueId());
        }
        return false;
    }
}
