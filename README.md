# 学生管理系统 (Student Management System)

<div align="center">

[🇨🇳 **中文**](#中文文档) &nbsp;|&nbsp; [🇺🇸 **English**](#english-document)

</div>

---

## <span id="中文文档">📖 中文文档</span>

基于 **Java 17 + Jakarta Servlet 6.0 + MyBatis 3.5 + Tomcat 10.1** 的全栈校园管理平台，提供学生、教师、管理员三端权限分离的教务管理功能。

---

## ✨ 功能特性

### 角色与权限
| 角色 | 权限范围 |
|------|---------|
| 👑 **管理员** | 全部功能：数据统计、学生管理（增删改查）、班级/学期管理、考试/成绩管理、考勤、作业、公告、审计/登录日志 |
| 👨‍🏫 **教师** | 成绩录入/查询、考勤管理、作业布置、公告查看、课程表、成绩趋势统计 |
| 🎓 **学生** | 修改资料、选课/退课、课程表、作业提交、成绩查看、公告查看 |

### 核心模块
- **数据统计仪表盘** — 学生/教师/班级/课程总数、平均分/及格率、班级排名、选课人数
- **学生管理** — 添加/删除/查询/编辑/搜索/分页，支持 Excel 导入导出
- **班级/学期管理** — 班级创建与转班、学期切换
- **考试管理** — 创建考试、成绩录入（单个+批量Excel导入）、成绩查询与排名
- **考勤管理** — 按课程/日期查询，状态标记（正常/迟到/缺勤/请假）
- **作业管理** — 教师发布作业、学生提交、查看提交状态与评分
- **选课系统** — 学生选课/退课、容量控制
- **公告系统** — 按角色发布（全体/学生/教师）
- **审计日志** — 操作行为记录
- **登录日志** — 登录时间/IP/状态记录（北京时间）
- **深色模式** — 明暗主题切换

---

## 🛠️ 技术栈

| 层级 | 技术 |
|------|------|
| **前端** | JSP (Jakarta Server Pages) + CSS3 + 原生 JavaScript（无框架，`app.js` 共享工具库） |
| **后端** | Java 17, Jakarta Servlet 6.0 |
| **ORM** | MyBatis 3.5.15 |
| **权限** | AuthFilter (`@WebFilter("/*")`) — 统一拦截静态资源/页面/API |
| **数据库** | MySQL 8.x |
| **服务器** | Apache Tomcat 10.1.34（嵌入式） |
| **构建** | Maven 3.x |
| **Excel** | Apache POI 5.2.3 |

---

## 🚀 快速开始

### 前置要求
- JDK 17+
- MySQL 8.x
- Maven 3.x

### 1. 创建数据库
```sql
CREATE DATABASE IF NOT EXISTS test DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 初始化表结构与示例数据
```bash
# 方式一：直接运行项目附带的SQL脚本
mysql -u root -p test < src/main/resources/db/schema-new.sql
mysql -u root -p test < src/main/resources/db/seed-data.sql

# 方式二：项目启动时会自动检查并建表
```

### 3. 配置数据库连接
在 `src/main/resources/mybatis-config.xml` 中修改数据库连接信息（默认 root/123456）。

### 4. 启动项目
```bash
# Windows
mvnw.cmd clean compile exec:java

# Linux/Mac
./mvnw clean compile exec:java
```

### 5. 访问系统
打开浏览器访问 **http://localhost:8080/**

---

## 🔑 默认测试账号

| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | `admin` | `123456` |
| 教师 | `teacher00` | `123456` |
| 学生 | `2501330000` | `123456` |

---

## 📄 许可证

本项目采用 **MIT License**，详情请参见 [LICENSE](LICENSE) 文件。

---

## 📁 项目结构

```
├── pom.xml                          # Maven 构建配置
├── mvnw / mvnw.cmd                  # Maven Wrapper
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/example/
│   │   │   ├── TomcatLauncher.java  # 嵌入式 Tomcat 启动器
│   │   │   ├── entity/              # 实体类 (User, Grade, Course...)
│   │   │   ├── mapper/              # MyBatis Mapper 接口
│   │   │   ├── servlet/             # Servlet 控制器
│   │   │   └── util/                # 工具类 (MyBatisUtil, PasswordUtil)
│   │   ├── resources/
│   │   │   ├── mybatis-config.xml   # MyBatis 全局配置
│   │   │   ├── com/example/mapper/  # MyBatis XML 映射
│   │   │   └── db/                  # SQL 脚本 (建表、示例数据)
│   │   └── webapp/
│   │       ├── *.jsp               # 27+ JSP 页面（已从 .html 迁移）
│   │       ├── scripts/app.js      # 全局 JS 工具库 (CTX, escHtml, routeGuard…)
│   │       ├── styles/ui.css        # 样式系统 (支持深色模式)
│   │       ├── img/                 # 背景图片 (8 张随机切换)
│   │       ├── WEB-INF/include/     # JSP 公共片段 (header/footer)
│   │       └── WEB-INF/web.xml      # Web 部署描述符
│   └── test/java/                   # 测试代码
└── target/                          # 编译输出
```

---


---

## <span id="english-document">📖 English Document</span>

A full-stack campus management platform built with **Java 17 + Jakarta Servlet 6.0 + MyBatis 3.5 + Tomcat 10.1**, featuring role-based access control for administrators, teachers, and students.

---

## ✨ Features

### Roles & Permissions
| Role | Access Scope |
|------|-------------|
| 👑 **Admin** | Full access: dashboard, student CRUD, class/semester management, exams/grades, attendance, homework, announcements, audit/login logs |
| 👨‍🏫 **Teacher** | Grade entry/query, attendance, homework assignment, announcements, course schedule, grade trends |
| 🎓 **Student** | Profile editing, course enrollment/drop, schedule, homework submission, grade viewing, announcements |

### Core Modules
- **Dashboard** — Student/teacher/class/course counts, average scores, pass rates, class rankings
- **Student Management** — Add/delete/search/edit with pagination, Excel import/export
- **Class/Semester Management** — Class creation, student transfers, semester switching
- **Exam Management** — Create exams, grade entry (single + batch Excel import), score queries & rankings
- **Attendance** — Filter by course/date, status markers (normal/late/absent/leave)
- **Homework** — Teachers assign, students submit, submission status & scoring
- **Course Selection** — Student enrollment/drop with capacity control
- **Announcements** — Publish by role (all/students/teachers)
- **Audit Log** — Operation history tracking
- **Login Log** — Login time/IP/status records (Beijing time)
- **Dark Mode** — Theme switching

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| **Frontend** | JSP (Jakarta Server Pages) + CSS3 + Vanilla JavaScript (shared `app.js`) |
| **Backend** | Java 17, Jakarta Servlet 6.0 |
| **ORM** | MyBatis 3.5.15 |
| **Auth** | AuthFilter (`@WebFilter("/*")`) — unified static/page/API interception |
| **Database** | MySQL 8.x |
| **Server** | Apache Tomcat 10.1.34 (embedded) |
| **Build** | Maven 3.x |
| **Excel** | Apache POI 5.2.3 |

---

## 🚀 Quick Start

### Prerequisites
- JDK 17+
- MySQL 8.x
- Maven 3.x

### 1. Create Database
```sql
CREATE DATABASE IF NOT EXISTS test DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Initialize Schema & Seed Data
```bash
mysql -u root -p test < src/main/resources/db/schema-new.sql
mysql -u root -p test < src/main/resources/db/seed-data.sql
```

### 3. Configure Database Connection
Edit database credentials in `src/main/resources/mybatis-config.xml` (default: root/123456).

### 4. Start the Application
```bash
# Windows
mvnw.cmd clean compile exec:java

# Linux/Mac
./mvnw clean compile exec:java
```

### 5. Access
Open **http://localhost:8080/** in your browser.

---

## 🔑 Default Test Accounts

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `123456` |
| Teacher | `teacher00` | `123456` |
| Student | `2501330000` | `123456` |

---

## 📁 Project Structure

```
├── pom.xml                          # Maven build config
├── mvnw / mvnw.cmd                  # Maven Wrapper
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/example/
│   │   │   ├── TomcatLauncher.java  # Embedded Tomcat launcher
│   │   │   ├── entity/              # Entity classes (User, Grade, Course...)
│   │   │   ├── mapper/              # MyBatis mapper interfaces
│   │   │   ├── servlet/             # Servlet controllers
│   │   │   └── util/                # Utilities (MyBatisUtil, PasswordUtil)
│   │   ├── resources/
│   │   │   ├── mybatis-config.xml   # MyBatis global config
│   │   │   ├── com/example/mapper/  # MyBatis XML mappings
│   │   │   └── db/                  # SQL scripts
│   │   └── webapp/
│   │       ├── *.jsp               # 27+ JSP pages (migrated from .html)
│   │       ├── scripts/app.js      # Shared JS utilities (CTX, escHtml, routeGuard…)
│   │       ├── styles/ui.css        # Style system (dark mode support)
│   │       ├── img/                 # Background images (8 random)
│   │       ├── WEB-INF/include/     # JSP shared fragments (header/footer)
│   │       └── WEB-INF/web.xml      # Web deployment descriptor
│   └── test/java/                   # Test code
└── target/                          # Build output
```

---

## 📄 License

This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for details.
