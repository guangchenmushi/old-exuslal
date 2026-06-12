[中文](#中文) · [EN](#english)

---

# 中文

## 简介

基于 Java 17 + Jakarta Servlet 6.0 + MyBatis 3.5 + 嵌入式 Tomcat 的全栈教务管理平台，支持管理员、教师、学生三种角色权限分离，覆盖学生信息、选课、考试/成绩、考勤、作业、公告、审计日志等完整教务流程。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 17, Jakarta Servlet 6.0 |
| ORM | MyBatis 3.5.15 |
| 前端 | JSP + CSS3 |
| 数据库 | MySQL 8 |
| 服务器 | Apache Tomcat 10.1.34 (嵌入式) |
| 构建 | Maven 3.x |

## 角色权限

- **管理员** — 系统管理、日志审计、数据统计
- **教师** — 成绩录入、考勤、作业、课表
- **学生** — 资料修改、选课退课、成绩查看、作业提交

## 快速开始

```bash
# 依赖：JDK 17+, MySQL 8+, Maven 3+

# 1. 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS test DEFAULT CHARACTER SET utf8mb4;"

# 2. 初始化数据
mysql -u root -p test < src/main/resources/db/schema-new.sql
mysql -u root -p test < src/main/resources/db/seed-data.sql

# 3. 配置连接（默认 root/123456）
# 编辑 src/main/resources/mybatis-config.xml

# 4. 编译启动
mvnw clean compile exec:java

# 5. 访问
open http://localhost:8080/
```

## 测试账号

| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | admin | 123456 |
| 教师 | teacher00 | 123456 |
| 学生 | 2501330000 | 123456 |

## 项目结构

```
src/
├── main/java/com/example/
│   ├── TomcatLauncher.java     # 启动入口
│   ├── entity/                 # 实体类
│   ├── mapper/                 # 数据访问接口
│   ├── servlet/                # 控制器 (31)
│   └── util/                   # 工具类
├── main/resources/
│   ├── mybatis-config.xml
│   ├── com/example/mapper/     # XML 映射
│   └── db/                     # SQL 脚本
├── main/webapp/
│   ├── *.jsp                   # 视图
│   ├── scripts/app.js          # JS 工具库
│   ├── styles/ui.css           # 样式系统
│   └── WEB-INF/                # Web 配置
└── test/java/
```

## 许可

MIT License — 详见 [LICENSE](LICENSE)。

---

# English

## Overview

A full-stack campus management platform built with Java 17 + Jakarta Servlet 6.0 + MyBatis 3.5 + embedded Tomcat. Role-based access control for administrators, teachers, and students. Covers student records, course selection, exam/grading, attendance, homework, announcements, and audit logging.

## Tech Stack

| Layer | Stack |
|-------|-------|
| Backend | Java 17, Jakarta Servlet 6.0 |
| ORM | MyBatis 3.5.15 |
| Frontend | JSP + CSS3 |
| Database | MySQL 8 |
| Server | Apache Tomcat 10.1.34 (embedded) |
| Build | Maven 3.x |

## Roles

- **Admin** — system management, logs, statistics
- **Teacher** — grade entry, attendance, homework, schedule
- **Student** — profile, enrollment, grades, homework

## Quick Start

```bash
# Requirements: JDK 17+, MySQL 8+, Maven 3+

# 1. Create database
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS test DEFAULT CHARACTER SET utf8mb4;"

# 2. Initialize data
mysql -u root -p test < src/main/resources/db/schema-new.sql
mysql -u root -p test < src/main/resources/db/seed-data.sql

# 3. Configure connection (default: root/123456)
# Edit src/main/resources/mybatis-config.xml

# 4. Build & run
mvnw clean compile exec:java

# 5. Open in browser
open http://localhost:8080/
```

## Test Accounts

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | 123456 |
| Teacher | teacher00 | 123456 |
| Student | 2501330000 | 123456 |

## Project Structure

```
src/
├── main/java/com/example/
│   ├── TomcatLauncher.java     # Embedded Tomcat entry
│   ├── entity/                 # Domain models
│   ├── mapper/                 # MyBatis interfaces
│   ├── servlet/                # Controllers (31)
│   └── util/                   # Utilities
├── main/resources/
│   ├── mybatis-config.xml
│   ├── com/example/mapper/     # XML mappings
│   └── db/                     # SQL scripts
├── main/webapp/
│   ├── *.jsp                   # Views
│   ├── scripts/app.js          # JS utilities
│   ├── styles/ui.css           # Design system
│   └── WEB-INF/                # Web config
└── test/java/
```

## License

MIT License — see [LICENSE](LICENSE).
