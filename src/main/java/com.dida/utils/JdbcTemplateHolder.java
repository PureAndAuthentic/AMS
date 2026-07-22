package com.dida.utils;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import javax.sql.DataSource;
import com.alibaba.druid.pool.DruidDataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class JdbcTemplateHolder {

    private static DataSource dataSource;
    private static JdbcTemplate defaultJdbcTemplate;
    private static ThreadLocal<JdbcTemplate> currentJdbcTemplate = new ThreadLocal<>();
    private static ThreadLocal<Connection> currentConnection = new ThreadLocal<>();
    private static ThreadLocal<SingleConnectionDataSource> currentDataSource = new ThreadLocal<>();

    static {
        try {
            Properties props = new Properties();
            InputStream is = JdbcTemplateHolder.class.getClassLoader()
                    .getResourceAsStream("jdbc.properties");
            props.load(is);

            DruidDataSource ds = new DruidDataSource();
            ds.setDriverClassName(props.getProperty("driverClassName"));
            ds.setUrl(props.getProperty("url"));
            ds.setUsername(props.getProperty("username"));
            ds.setPassword(props.getProperty("password"));
            ds.setInitialSize(Integer.parseInt(props.getProperty("initialSize", "5")));
            ds.setMaxActive(Integer.parseInt(props.getProperty("maxActive", "20")));
            ds.setMinIdle(Integer.parseInt(props.getProperty("minIdle", "5")));
            ds.setMaxWait(Long.parseLong(props.getProperty("maxWait", "60000")));

            // ===== 新增：开启监控统计 =====
            String filters = props.getProperty("filters");
            if (filters != null && !filters.isEmpty()) {
                ds.setFilters(filters);
            }
            String connectionProperties = props.getProperty("connectionProperties");
            if (connectionProperties != null && !connectionProperties.isEmpty()) {
                ds.setConnectionProperties(connectionProperties);
            }

            dataSource = ds;
            defaultJdbcTemplate = new JdbcTemplate(dataSource);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("数据库连接池初始化失败！", e);
        }
    }

    /**
     * 获取当前线程绑定的 JdbcTemplate（事务内使用），若没有则返回默认的
     */
    public static JdbcTemplate getJdbcTemplate() {
        JdbcTemplate jt = currentJdbcTemplate.get();
        if (jt != null) {
            return jt;
        }
        return defaultJdbcTemplate;
    }

    /**
     * 开启手动事务（从数据源获取连接并设置为手动提交）
     */
    public static void beginTransaction() {
        if (currentConnection.get() != null) {
            throw new RuntimeException("事务已开启，请勿重复开启");
        }
        try {
            Connection conn = dataSource.getConnection();
            conn.setAutoCommit(false);
            currentConnection.set(conn);

            // 使用 SingleConnectionDataSource 包装当前连接
            SingleConnectionDataSource scds = new SingleConnectionDataSource(conn, false);
            scds.setSuppressClose(true); // 防止连接被 JdbcTemplate 提前关闭
            currentDataSource.set(scds);

            JdbcTemplate jt = new JdbcTemplate(scds);
            currentJdbcTemplate.set(jt);
        } catch (SQLException e) {
            throw new RuntimeException("开启事务失败", e);
        }
    }

    /**
     * 提交事务并释放资源
     */
    public static void commitTransaction() {
        Connection conn = currentConnection.get();
        if (conn == null) {
            throw new RuntimeException("未开启事务，无法提交");
        }
        try {
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException("提交事务失败", e);
        } finally {
            closeTransactionResources();
        }
    }

    /**
     * 回滚事务并释放资源
     */
    public static void rollbackTransaction() {
        Connection conn = currentConnection.get();
        if (conn == null) {
            return; // 没有事务则忽略
        }
        try {
            conn.rollback();
        } catch (SQLException e) {
            throw new RuntimeException("回滚事务失败", e);
        } finally {
            closeTransactionResources();
        }
    }

    private static void closeTransactionResources() {
        // 释放 SingleConnectionDataSource
        SingleConnectionDataSource scds = currentDataSource.get();
        if (scds != null) {
            scds.destroy();
            currentDataSource.remove();
        }

        // 关闭连接
        Connection conn = currentConnection.get();
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            currentConnection.remove();
        }

        // 移除 JdbcTemplate
        currentJdbcTemplate.remove();
    }

    public static DataSource getDataSource() {
        return dataSource;
    }
}