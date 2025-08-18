# H2数据库版本兼容性问题解决方案

## 问题描述
```
The write format 3 is larger than the supported format 1, and the file was not opened in read-only mode [1.4.199/5]
```

## 问题原因
H2数据库文件格式版本不兼容：
- 数据库文件是用较新版本H2创建的 (format 3)
- 当前工具/版本只支持较旧格式 (format 1)

## 解决方案

### 方案1：删除数据库文件重新创建 ⭐推荐
1. 停止Spring Boot应用
2. 删除data目录下的H2文件：
   ```
   D:\Work\Cursor\spring-boot-mcp\data\testdb.mv.db
   D:\Work\Cursor\spring-boot-mcp\data\testdb.trace.db
   ```
3. 重新启动应用: `mvn spring-boot:run`
4. 重新连接H2控制台

### 方案2：指定H2版本
在pom.xml中明确指定H2版本：
```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <version>2.2.224</version>
    <scope>runtime</scope>
</dependency>
```

### 方案3：回到内存数据库
修改application.yml：
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```

### 方案4：使用兼容模式
在JDBC URL中添加兼容参数：
```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;MODE=LEGACY
```

## 验证步骤

### 1. 检查H2版本
启动应用后查看日志，确认H2版本：
```
H2 database version: x.x.xxx
```

### 2. 测试连接
访问: http://localhost:8088/h2-console
连接信息:
- JDBC URL: `jdbc:h2:file:./data/testdb`
- 用户名: `sa`
- 密码: (空)

### 3. 验证数据
连接成功后执行：
```sql
SHOW TABLES;
SELECT COUNT(*) FROM PRODUCTS;
```

## 预防措施

1. **统一H2版本**: 在pom.xml中明确指定版本
2. **定期备份**: 备份.mv.db文件
3. **版本记录**: 记录使用的H2版本
4. **测试环境**: 先在测试环境验证版本兼容性

## 常见错误对照

| 错误信息 | 原因 | 解决方案 |
|---------|------|----------|
| write format 3 > supported format 1 | 版本不兼容 | 删除文件重建或指定版本 |
| Database not found | 路径错误 | 检查JDBC URL路径 |
| Connection refused | 应用未启动 | 启动Spring Boot应用 |
| Access denied | 权限问题 | 检查文件权限 |

## 推荐配置

### 开发环境 (内存数据库)
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```

### 测试环境 (文件数据库)
```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```

### 生产环境
建议使用MySQL、PostgreSQL等企业级数据库
