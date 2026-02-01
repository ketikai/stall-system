package pers.floret.stallsystem.database;

import com.google.common.collect.Maps;
import lombok.Getter;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import pers.floret.stallsystem.shop.ShopProfile;

import java.util.Map;
import java.util.UUID;

/**
 * TeamSystem
 * pers.floret.teamsystem.database
 *
 * @author Floret
 * @since 2024/4/6 19:57
 */
@Getter
public class DataManager {

    private final Map<UUID, Map<String, ShopProfile>> playerTags = Maps.newConcurrentMap();
    private final Map<UUID, Block> playerCurrentBlock = Maps.newConcurrentMap();
    private final Map<UUID, ItemStack> playerCurrentItem = Maps.newConcurrentMap();

}
