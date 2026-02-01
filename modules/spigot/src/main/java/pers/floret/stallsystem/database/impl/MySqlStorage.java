package pers.floret.stallsystem.database.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.*;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

import org.bukkit.OfflinePlayer;
import pers.floret.shinycore.util.Scheduler;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.config.ConfigManager;
import pers.floret.stallsystem.database.IStorage;
import pers.floret.stallsystem.shop.ShopProfile;

/**
 * StallSystem
 * pers.floret.stallsystem.database.impl
 *
 * @author Floret
 * @since 2025/11/26 下午10:42
 */
public class MySqlStorage implements IStorage {

    private HikariDataSource dataSource;
    private String hostname;
    private String port;
    private String database;
    private String username;
    private String password;
    private String table;
    private int maxConnections;
    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool(new ThreadFactory() {
        private final ThreadGroup group = new ThreadGroup("StallSystem MySql Threads");
        private int index = 1;

        @Override
        public Thread newThread(Runnable r) {
            return new Thread(this.group, r, "StallSystem Thread #" + this.index++);
        }
    });

    public MySqlStorage() {
        final ConfigManager.DataStorage dataStorage = StallSystem.getIns().getConfigManager().getDataStorage();
        this.hostname = dataStorage.getHostname();
        this.port = dataStorage.getPort();
        this.database = dataStorage.getDatabase();
        this.username = dataStorage.getUsername();
        this.password = dataStorage.getPassword();
        this.table = dataStorage.getTable();
        this.maxConnections = dataStorage.getConnections();
        if (this.maxConnections <= 0) {
            this.maxConnections = Runtime.getRuntime().availableProcessors() * 2;
        }

        List<String> list = dataStorage.getProperties();
        if (list.isEmpty()) {
            list = Lists.newArrayList();
            list.add("useUnicode=true");
            list.add("characterEncoding=utf8");
            list.add("useSSL=false");
        }

        StringBuilder str = new StringBuilder();

        for (String s : list) {
            str.append("&").append(s);
        }

        this.dataSource = new HikariDataSource();
        this.dataSource.setJdbcUrl("jdbc:mysql://" + this.hostname + ":" + this.port + "/" + this.database + "?autoReconnect=true" + str);
        this.dataSource.setUsername(this.username);
        this.dataSource.setPassword(this.password);
        this.dataSource.setMaximumPoolSize(this.maxConnections);
        this.dataSource.addDataSourceProperty("cachePrepStmts", true);
        this.dataSource.setLeakDetectionThreshold(10000L);
        this.dataSource.setPoolName("StallSystem-Connection-Pool");

        // 异步创建数据表
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        try (Connection conn = dataSource.getConnection()) {
            final DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet rs = meta.getTables(null, null, this.table, new String[]{"TABLE"})) {
                if (!rs.next()) {
                    // 表不存在，创建
                    final String sql = "CREATE TABLE `" + this.table + "` (" +
                            "`player_uuid` CHAR(36) NOT NULL," +
                            "`shop_name` CHAR(36) NOT NULL," +
                            "`shop_value` TEXT NOT NULL," +
                            "PRIMARY KEY (`player_uuid`, `shop_name`)" +
                            ");";
                    try (Statement stmt = conn.createStatement()) {
                        stmt.execute(sql);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void getAllTagsAsync(OfflinePlayer player, IStorage.Callback<Map<String, ShopProfile>> callback) {
        EXECUTOR.execute(() -> {
            try {
                Map<String, ShopProfile> result = getAllTags(player); // 调用你已有的同步方法
                Scheduler.runTask(() -> callback.onResult(result));
            } catch (Exception e) {
                Scheduler.runTask(callback::onFail);
                throw new RuntimeException(e);
            }
        });
    }

    public Map<String, ShopProfile> getAllTags(OfflinePlayer player) {
        final Map<String, ShopProfile> tags = Maps.newHashMap();
        final String sql = String.format("SELECT `shop_name`, `shop_value` FROM `%s` WHERE `player_uuid` = ?", this.table);

        try (Connection conn = dataSource.getConnection();
             final PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, player.getUniqueId().toString());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    final String shopName = rs.getString("shop_name");
                    final String tagValue = rs.getString("shop_value");
                    final ShopProfile shopProfile = StallSystem.getIns().getGson().fromJson(tagValue, ShopProfile.class);
                    tags.put(shopName, shopProfile);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return tags; // 即使为空也返回空 Map，避免 null
    }

    public void setTagAsync(OfflinePlayer player, String shopName, ShopProfile shopProfile, IStorage.Callback<ShopProfile> callback) {
        EXECUTOR.execute(() -> {
            try {
                final String shopProfileJson = StallSystem.getIns().getGson().toJson(shopProfile);
                this.setTag(player, shopName, shopProfileJson); // 调用你已有的同步方法
                Scheduler.runTask(() -> callback.onResult(shopProfile));
            } catch (Exception e) {
                Scheduler.runTask(callback::onFail);
                throw new RuntimeException(e);
            }
        });
    }


    public void setTag(OfflinePlayer player, String shopName, String tagValue) {
        final String sql = String.format("INSERT INTO `%s` (`player_uuid`, `shop_name`, `shop_value`) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE `shop_value` = VALUES(`shop_value`)", this.table);
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, player.getUniqueId().toString());
            stmt.setString(2, shopName);
            stmt.setString(3, tagValue);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteTagAsync(OfflinePlayer player, String shopName, IStorage.Callback<String> callback) {
        EXECUTOR.execute(() -> {
            try {
                this.deleteTag(player, shopName); // 调用你已有的同步方法
                Scheduler.runTask(() -> callback.onResult(shopName));
            } catch (Exception e) {
                Scheduler.runTask(callback::onFail);
                throw new RuntimeException(e);
            }
        });
    }

    public void deleteTag(OfflinePlayer player, String shopName) {
        final String sql = String.format("DELETE FROM `%s` WHERE `player_uuid` = ? AND `shop_name` = ?", this.table);

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, player.getUniqueId().toString());
            stmt.setString(2, shopName);

            stmt.executeUpdate(); // 返回受影响行数，可忽略

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
