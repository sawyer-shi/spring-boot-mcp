# H2数据库配置选项 / H2 Database Configuration Options

## 当前配置 (内存数据库) / Current Configuration (In-Memory Database)
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: 
```

**特点 / Features:**
- 数据存储在内存中 / Data stored in memory
- 应用重启后数据丢失 / Data lost after application restart
- 性能最快 / Best performance
- 适合开发测试 / Suitable for development and testing

**H2控制台连接信息 / H2 Console Connection Info:**
- JDBC URL: `jdbc:h2:mem:testdb`
- 用户名 / Username: `sa`
- 密码 / Password: (空 / empty)

## 可选配置1 (文件数据库) / Optional Configuration 1 (File Database)
```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: 
```

**特点 / Features:**
- 数据保存到文件 / Data saved to file
- 数据持久化 / Data persistence
- 文件位置: `./data/testdb.mv.db`

**H2控制台连接信息 / H2 Console Connection Info:**
- JDBC URL: `jdbc:h2:file:./data/testdb`
- 用户名 / Username: `sa`
- 密码 / Password: (空 / empty)

## 可选配置2 (指定路径文件数据库) / Optional Configuration 2 (Specific Path File Database)
```yaml
spring:
  datasource:
    url: jdbc:h2:file:C:/h2data/testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: 
```

**特点 / Features:**
- 数据保存到指定路径 / Data saved to specific path
- 文件位置: `C:/h2data/testdb.mv.db`

**H2控制台连接信息 / H2 Console Connection Info:**
- JDBC URL: `jdbc:h2:file:C:/h2data/testdb`
- 用户名 / Username: `sa`
- 密码 / Password: (空 / empty)

## 如何修改配置 / How to Change Configuration

如果您想要数据持久化，请修改 `src/main/resources/application.yml` 文件中的数据源配置，然后重启应用。

If you want data persistence, modify the datasource configuration in `src/main/resources/application.yml` and restart the application.
