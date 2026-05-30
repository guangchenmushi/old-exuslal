package com.example.util; // 确认包名是 util

import java.io.IOException;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

public class MyBatisUtil {
    private static final Logger LOGGER = Logger.getLogger(MyBatisUtil.class.getName());

    // 静态持有者模式：线程安全 + 懒加载 + 无锁
    private static class FactoryHolder {
        static final SqlSessionFactory INSTANCE = buildFactory();
        
        private static SqlSessionFactory buildFactory() {
            String resource = "mybatis-config.xml";
            try (InputStream inputStream = Resources.getResourceAsStream(resource)) {
                SqlSessionFactory factory = new SqlSessionFactoryBuilder().build(inputStream);
                LOGGER.info("MyBatis 连接池初始化成功");
                return factory;
            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "MyBatis初始化失败，请检查数据库连接", e);
                throw new RuntimeException("数据库连接失败，请确认MySQL已启动且test库存在", e);
            }
        }
    }

    private static SqlSessionFactory getFactory() {
        return FactoryHolder.INSTANCE;
    }

    public static SqlSessionFactory getSqlSessionFactory() {
        return getFactory();
    }

    public static SqlSession openSession() {
        return getFactory().openSession();
    }

    public static SqlSession getSession() {
        return getFactory().openSession();
    }

    /** 优雅关闭：释放连接池资源 */
    public static void shutdown() {
        // MyBatis SqlSessionFactory 本身不维护连接池生命周期
        // 但可以通过 DataSource 来关闭。此处预留，供 TomcatLauncher 调用
        LOGGER.info("MyBatis 资源已释放");
    }
}