[EN](#unihub) · [中文](#unihub-1)

---

# UniHub

Campus Management Platform

全栈教务管理平台，基于 Java 17 · Jakarta Servlet · MyBatis · 嵌入式 Tomcat 构建，支持管理员、教师、学生三种角色权限分离。

---

## Overview / 简介

**EN** | A full-stack education administration system with role-based access control for administrators, teachers, and students. Covers student records, course selection, exam/grading, attendance, homework, announcements, and audit logging.

**中文** | 覆盖学生信息、选课、考试/成绩、考勤、作业、公告、审计日志等完整教务流程的三端权限管理系统。

## Tech Stack / 技术栈

| Layer | Stack |
|-------|-------|
| Backend / 后端 | Java 17, Jakarta Servlet 6.0 |
| ORM | MyBatis 3.5.15 |
| Frontend / 前端 | JSP + CSS3 + Vanilla JS |
| Database / 数据库 | MySQL 8 |
| Server / 服务器 | Apache Tomcat 10.1.34 (embedded) |
| Build / 构建 | Maven 3.x |

## Roles / 角色

- **Admin / 管理员** — full system management, logs, statistics / 系统管理、日志审计、数据统计
- **Teacher / 教师** — grade entry, attendance, homework, schedule / 成绩录入、考勤、作业、课表
- **Student / 学生** — profile, enrollment, grades, homework / 资料、选课、成绩、作业

## Quick Start / 快速开始

```bash
# Requirements: JDK 17+, MySQL 8+, Maven 3+

# 1. Create database / 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS test DEFAULT CHARACTER SET utf8mb4;"

# 2. Initialize schema & seed data / 初始化表结构与示例数据
mysql -u root -p test < src/main/resources/db/schema-new.sql
mysql -u root -p test < src/main/resources/db/seed-data.sql

# 3. Configure connection / 配置数据库连接 (default: root/123456)
# Edit / 编辑 src/main/resources/mybatis-config.xml

# 4. Build & run / 启动
mvnw clean compile exec:java

# 5. Open in browser / 访问
open http://localhost:8080/
```

## Test Accounts / 测试账号

| Role / 角色 | Username / 账号 | Password / 密码 |
|------|----------|----------|
| Admin / 管理员 | admin | 123456 |
| Teacher / 教师 | teacher00 | 123456 |
| Student / 学生 | 2501330000 | 123456 |

## Project Structure / 项目结构

```
src/
├── main/java/com/example/
│   ├── TomcatLauncher.java     # Entry / 启动入口
│   ├── entity/                 # Domain models / 实体类
│   ├── mapper/                 # MyBatis interfaces / 数据访问接口
│   ├── servlet/                # Controllers / 控制器 (31)
│   └── util/                   # Utilities / 工具类
├── main/resources/
│   ├── mybatis-config.xml
│   ├── com/example/mapper/     # XML mappings / 映射文件
│   └── db/                     # SQL scripts / 数据库脚本
├── main/webapp/
│   ├── *.jsp                   # Views / 视图
│   ├── scripts/app.js          # JS utilities / JS 工具库
│   ├── styles/ui.css           # Design system / 样式系统
│   └── WEB-INF/                # Web config / Web 配置
└── test/java/
```

## License / 许可

MIT License — see [LICENSE](LICENSE).
