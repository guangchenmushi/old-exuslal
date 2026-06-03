package com.example;

import java.io.File;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import com.example.util.MyBatisUtil;

public class TomcatLauncher {
    public static void main(String[] args) throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);
        tomcat.getConnector().setProperty("URIEncoding", "UTF-8");

        String webappDir = new File("src/main/webapp").getAbsolutePath();
        Context ctx = tomcat.addWebapp("", webappDir);

        // 共享 classpath，让 webapp 能看到所有 Maven 依赖
        ctx.setParentClassLoader(Thread.currentThread().getContextClassLoader());

        // 注册 classes 目录
        File classesDir = new File("target/classes");
        StandardRoot resources = new StandardRoot(ctx);
        resources.addPreResources(
            new DirResourceSet(resources, "/WEB-INF/classes",
                classesDir.getAbsolutePath(), "/"));
        ctx.setResources(resources);

        // 优雅关闭钩子：释放数据库连接池等资源
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n正在关闭服务...");
            MyBatisUtil.shutdown();
            try { tomcat.stop(); } catch (org.apache.catalina.LifecycleException e) {
                System.err.println("关闭 Tomcat 时出现异常: " + e.getMessage());
            }
            System.out.println("服务已安全关闭");
        }));

        System.out.println("===========================================");
        System.out.println("  Tomcat 启动成功！");
        System.out.println("  访问地址: http://localhost:8080/");
        System.out.println("  按 Ctrl+C 停止服务");
        System.out.println("  内存优化：连接池20/空闲10/批量提交");
        System.out.println("===========================================");

        tomcat.start();
        tomcat.getServer().await();
    }
}
