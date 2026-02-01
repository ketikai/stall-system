package pers.floret.stallsystem.database;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import pers.floret.stallsystem.shop.ShopProfile;

import java.util.Map;

/**
 * TeamSystem
 * pers.floret.teamsystem.database
 *
 * @author Floret
 * @since 2024/4/8 12:25
 */
public interface IStorage {

    void getAllTagsAsync(OfflinePlayer player, Callback<Map<String, ShopProfile>> callback);

    void setTagAsync(OfflinePlayer player, String tagName, ShopProfile shopProfile, Callback<ShopProfile> callback);

    void deleteTagAsync(OfflinePlayer player, String tagName, IStorage.Callback<String> callback);

    interface Callback<T> {
        void onResult(T res);

        void onFail();
    }
}
