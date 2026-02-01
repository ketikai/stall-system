package pers.floret.stallsystem.listener;

//import ink.star.shop.plugin.api.PlayerProfileHelper;
//import ink.star.shop.plugin.api.player.PlayerProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import pers.floret.shinycore.event.AutoRegisterEvent;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.database.DataManager;
import pers.floret.stallsystem.database.IStorage;
import pers.floret.stallsystem.shop.ShopProfile;

import java.util.Map;

/**
 * StallSystem
 * pers.floret.stallsystem.listener
 *
 * @author Floret
 * @since 2024/4/15 23:22
 */
@AutoRegisterEvent
public class PlayerJoinListener extends ListenerBase {

    public PlayerJoinListener(StallSystem ins) {
        super(ins);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        final Player player = e.getPlayer();
        final IStorage db = this.ins.getStorage();
        db.getAllTagsAsync(player, new IStorage.Callback<Map<String, ShopProfile>>() {
            @Override
            public void onResult(Map<String, ShopProfile> res) {
                final DataManager dataManager = StallSystem.getIns().getDataManager();
                dataManager.getPlayerTags().put(player.getUniqueId(), res);
            }

            @Override
            public void onFail() {

            }
        });
    }
}
