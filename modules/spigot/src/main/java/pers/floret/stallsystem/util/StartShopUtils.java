//package pers.floret.stallsystem.util;
//
//import ink.star.shop.plugin.api.PlayerProfileHelper;
//import org.bukkit.OfflinePlayer;
//import org.bukkit.entity.Player;
//
///**
// * StallSystem-87244266
// * pers.floret.stallsystem.util
// *
// * @author Floret
// * @since 2025/11/29 下午10:51
// */
//public class StartShopUtils {
//
//    public static int getCustomVal(OfflinePlayer player, String name) {
//        return PlayerProfileHelper.INSTANCE.getShopProfile(player).getCurrency().get(name);
//    }
//
//    public static void setCustomVal(OfflinePlayer player, String name, int val) {
//        PlayerProfileHelper.INSTANCE.getShopProfile(player).getCurrency().put(name, val);
//    }
//
//    public static void addCustomVal(OfflinePlayer player, String name, int val) {
//        PlayerProfileHelper.INSTANCE.getShopProfile(player).getCurrency().put(name, getCustomVal(player, name) + val);
//    }
//
//    public static void takeCustomVal(OfflinePlayer player, String name, int val) {
//        PlayerProfileHelper.INSTANCE.getShopProfile(player).getCurrency().put(name, getCustomVal(player, name) - val);
//    }
//
//
//    public static void syncData(Player player) {
//        PlayerProfileHelper.INSTANCE.syncData(player, true, true);
//    }
//
//}
