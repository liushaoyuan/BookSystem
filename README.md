# 图书管理系统 (BookSystem)

基于 Java Swing + JDBC + MySQL 的桌面版图书管理系统，采用分层架构设计，支持管理员/普通用户双角色、多客户端并发操作。

## 技术栈

- **GUI**：Java Swing（JFrame / JTable / JDialog / JFileChooser）
- **数据库**：MySQL 8 + JDBC（PreparedStatement、事务控制）
- **并发**：SwingWorker、ServerSocket + 线程池
- **网络**：TCP Socket（多客户端登录）、HttpURLConnection（每日一言）
- **其他**：I/O 流（CSV 导出）、集合、Lambda 表达式

## 项目结构

```
src/
├── Main.java / Main2.java      程序入口（Main2 用于启动第二个客户端）
├── util/                       工具类：数据库连接、输入处理、CSV 导出、Socket 客户端
├── entity/                     实体类：Admin、Book、Borrow
├── dao/                        数据访问层：AdminDao、BookDao、BorrowDao
├── view/                       界面层：登录窗口、主界面、主界面扩展类
└── server/                     服务端：多线程 Socket 服务端
lib/                            第三方 jar（flatlaf 主题、mysql-connector 驱动）
```

## 运行说明

### 1. 数据库准备

用 Navicat 导入建库建表 SQL，创建数据库 `book_manage`，包含 `admin`、`book`、`borrow` 三张表，并插入默认管理员账号。

### 2. 修改数据库配置

打开 `src/util/DBUtil.java`，把连接地址、账号、密码改成你本机的 MySQL 配置：

```java
private static final String URL = "jdbc:mysql://localhost:3306/book_manage?...";
private static final String USER = "root";
private static final String PASSWORD = "你的密码";
```

### 3. 导入依赖

在 IDEA 中把 `lib/` 下的 jar 包 Add as Library（flatlaf 和 mysql-connector）。

### 4. 启动顺序

1. 先运行 `src/server/BookServer.java`（端口 8888），保持后台运行。
2. 再运行 `src/Main.java` 登录管理员，运行 `src/Main2.java` 登录普通用户，实现双客户端并发演示。

> 若 IDEA 提示单实例限制，为 Main 运行配置勾选 "Allow multiple instances"。

## 默认账号

| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | admin | 123456 |
| 普通用户 | user | 123456 |

## 功能模块

1. 登录与角色权限控制
2. 图书管理：增删改查、模糊搜索、多线程刷新
3. 借阅归还：状态校验、事务控制、并发防重复借阅
4. 借阅记录查询、CSV 导出备份、每日一言
