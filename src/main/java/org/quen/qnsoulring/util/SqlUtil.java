package org.quen.qnsoulring.util;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库工具类（支持大文本分块存储）
 */
public final class SqlUtil {
    // 分块大小（单位：字符），可根据需要调整（建议8KB-1MB之间）
    private static final int CHUNK_SIZE = 65536; // 64KB

    // SQLite 分块表结构
    private static final String CREATE_CHUNKS_TABLE_SQLITE =
            "CREATE TABLE IF NOT EXISTS `data_chunks` (" +
                    "`key` TEXT NOT NULL, " +
                    "`chunkIndex` INTEGER NOT NULL, " +
                    "`content` TEXT NOT NULL, " +
                    "PRIMARY KEY (`key`, `chunkIndex`))";

    // MySQL 分块表结构
    private static final String CREATE_CHUNKS_TABLE_MYSQL =
            "CREATE TABLE IF NOT EXISTS `data_chunks` (" +
                    "`key` VARCHAR(36) NOT NULL, " +
                    "`chunkIndex` INT NOT NULL, " +
                    "`content` LONGTEXT NOT NULL, " +
                    "PRIMARY KEY (`key`, `chunkIndex`))";

    // ==================== SQLite 实现 ====================

    /**
     * 分块存储数据到SQLite
     */
    public static void setSQLiteDatabase(File dbFile, String key, String content) {
        String url = "jdbc:sqlite:" + dbFile.getPath().replace("\\", "/");

        try (Connection conn = DriverManager.getConnection(url)) {
            // 1. 创建分块表
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(CREATE_CHUNKS_TABLE_SQLITE);
            }

            // 2. 删除旧数据（原子操作）
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM `data_chunks` WHERE `key` = ?")) {
                ps.setString(1, key);
                ps.executeUpdate();
            }

            // 3. 分块写入新数据
            List<String> chunks = splitIntoChunks(content);
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO `data_chunks` (`key`, `chunkIndex`, `content`) VALUES (?, ?, ?)")) {

                conn.setAutoCommit(false); // 开启事务
                for (int i = 0; i < chunks.size(); i++) {
                    ps.setString(1, key);
                    ps.setInt(2, i);
                    ps.setString(3, chunks.get(i));
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            }
        } catch (SQLException e) {
            System.err.println("SQLite分块存储失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 从SQLite数据库获取所有存储的key值
     * @param dbFile SQLite数据库文件
     * @return 包含所有key的列表，如果出错返回空列表
     */
    public static List<String> getKeysFromSQLiteDatabase(File dbFile) {
        String url = "jdbc:sqlite:" + dbFile.getPath().replace("\\", "/");
        List<String> keys = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT `key` FROM `data_chunks`")) {

            while (rs.next()) {
                keys.add(rs.getString("key"));
            }
        } catch (SQLException e) {
            System.err.println("从SQLite获取key列表失败,有可能没创建数据库: " + e.getMessage());
        }
        return keys;
    }

    /**
     * 从SQLite读取分块数据并合并
     */
    public static String getSQLiteDatabase(File dbFile, String key) {
        String url = "jdbc:sqlite:" + dbFile.getPath().replace("\\", "/");

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT `content` FROM `data_chunks` " +
                             "WHERE `key` = ? ORDER BY `chunkIndex` ASC")) {

            ps.setString(1, key);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append(rs.getString("content"));
            }
            return sb.toString();
        } catch (SQLException e) {
            System.err.println("SQLite分块读取失败: " + e.getMessage());
            return null;
        }
    }

    // ==================== MySQL 实现 ====================

    /**
     * 分块存储数据到MySQL
     */
    public static void setMySQLTable(String host, String port, String database,
                                     String user, String password,
                                     String key, String content) {
        String url = String.format(
                "jdbc:mysql://%s:%s/%s?autoReconnect=true&useSSL=false&characterEncoding=UTF-8&serverTimezone=UTC",
                host, port, database);

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            // 1. 创建分块表
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(CREATE_CHUNKS_TABLE_MYSQL);
            }

            // 2. 删除旧数据
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM `data_chunks` WHERE `key` = ?")) {
                ps.setString(1, key);
                ps.executeUpdate();
            }

            // 3. 分块写入
            List<String> chunks = splitIntoChunks(content);
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO `data_chunks` (`key`, `chunkIndex`, `content`) VALUES (?, ?, ?)")) {

                conn.setAutoCommit(false);
                for (int i = 0; i < chunks.size(); i++) {
                    ps.setString(1, key);
                    ps.setInt(2, i);
                    ps.setString(3, chunks.get(i));
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            }
        } catch (SQLException e) {
            System.err.println("MySQL分块存储失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 从MySQL数据库获取所有存储的key值
     * @param host 数据库主机
     * @param port 数据库端口
     * @param database 数据库名
     * @param user 用户名
     * @param password 密码
     * @return 包含所有key的列表，如果出错返回空列表
     */
    public static List<String> getKeysFromMySQLTable(String host, String port, String database,
                                                     String user, String password) {
        String url = String.format(
                "jdbc:mysql://%s:%s/%s?autoReconnect=true&useSSL=false&characterEncoding=UTF-8&serverTimezone=UTC",
                host, port, database);
        List<String> keys = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT `key` FROM `data_chunks`")) {

            while (rs.next()) {
                keys.add(rs.getString("key"));
            }
        } catch (SQLException e) {
            System.err.println("从MySQL获取key列表失败,有可能没创建数据库: " + e.getMessage());
        }
        return keys;
    }

    /**
     * 从MySQL读取分块数据并合并
     */
    public static String getMySQLTable(String host, String port, String database,
                                       String user, String password, String key) {
        String url = String.format(
                "jdbc:mysql://%s:%s/%s?autoReconnect=true&useSSL=false&characterEncoding=UTF-8&serverTimezone=UTC",
                host, port, database);

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT `content` FROM `data_chunks` " +
                             "WHERE `key` = ? ORDER BY `chunkIndex` ASC")) {

            ps.setString(1, key);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append(rs.getString("content"));
            }
            return sb.toString();
        } catch (SQLException e) {
            System.err.println("MySQL分块读取失败: " + e.getMessage());
            return null;
        }
    }

    // ==================== 工具方法 ====================

    /**
     * 将字符串分割为指定大小的块
     */
    private static List<String> splitIntoChunks(String content) {
        List<String> chunks = new ArrayList<>();
        int length = content.length();

        for (int i = 0; i < length; i += CHUNK_SIZE) {
            int end = Math.min(i + CHUNK_SIZE, length);
            chunks.add(content.substring(i, end));
        }

        return chunks;
    }
}