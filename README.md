# UniHub

**Campus Management Platform**

A full-stack education administration system with role-based access control, built on Java 17 + Jakarta Servlet 6.0 + MyBatis 3.5 + embedded Tomcat.

---

## Overview

UniHub delivers a complete campus management workflow across three roles: administrator, teacher, and student. The system covers student records, course selection, exam/grading, attendance tracking, homework management, announcements, and audit logging.

## Tech Stack

| Layer | Stack |
|-------|-------|
| Backend | Java 17, Jakarta Servlet 6.0 |
| ORM | MyBatis 3.5.15 |
| Frontend | JSP + CSS3 + Vanilla JS |
| Database | MySQL 8 |
| Server | Apache Tomcat 10.1.34 (embedded) |
| Build | Maven 3.x |

## Roles

- **Admin** — full system management, logs, statistics
- **Teacher** — grade entry, attendance, homework, course schedule
- **Student** — profile, course enrollment, grades, homework submission

## Quick Start

```bash
# Requirements: JDK 17+, MySQL 8+, Maven 3+

# 1. Create database
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS test DEFAULT CHARACTER SET utf8mb4;"

# 2. Initialize schema & seed data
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
│   ├── servlet/                # Controllers (31 servlets)
│   └── util/                   # Utilities
├── main/resources/
│   ├── mybatis-config.xml
│   ├── com/example/mapper/     # MyBatis XML mappings
│   └── db/                     # SQL scripts
├── main/webapp/
│   ├── *.jsp                   # Views
│   ├── scripts/app.js          # Shared JS utilities
│   ├── styles/ui.css           # Design system
│   └── WEB-INF/                # Web config
└── test/java/
```

## License

MIT License — see [LICENSE](LICENSE).
