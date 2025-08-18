# 修改为文件数据库的步骤 / Steps to Change to File Database

## 当前状态 / Current Status
- 配置: 内存数据库 (jdbc:h2:mem:testdb)
- 数据位置: 内存中，无物理文件
- 重启后: 数据丢失

## 修改步骤 / Modification Steps

### 1. 停止应用 / Stop Application
先停止当前运行的Spring Boot应用

### 2. 修改配置文件 / Modify Configuration File
编辑 `src/main/resources/application.yml` 文件

**原配置 / Original Configuration:**
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```

**新配置选项 / New Configuration Options:**

#### 选项A: 项目目录下存储 (推荐)
```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```
- 文件位置: `D:\Work\Cursor\spring-boot-mcp\data\testdb.mv.db`
- 优点: 相对路径，便于项目迁移

#### 选项B: 用户目录存储
```yaml
spring:
  datasource:
    url: jdbc:h2:file:~/h2data/testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```
- 文件位置: `C:\Users\sawye\h2data\testdb.mv.db`
- 优点: 用户专属目录

#### 选项C: 指定绝对路径
```yaml
spring:
  datasource:
    url: jdbc:h2:file:C:/h2database/testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```
- 文件位置: `C:\h2database\testdb.mv.db`
- 优点: 明确的存储位置

### 3. 创建存储目录 / Create Storage Directory
如果选择选项A，需要创建data目录：
```bash
mkdir data
```

### 4. 重启应用 / Restart Application
```bash
mvn spring-boot:run
```

### 5. 更新H2控制台连接信息 / Update H2 Console Connection
访问 http://localhost:8088/h2-console

**新的连接信息:**
- JDBC URL: `jdbc:h2:file:./data/testdb` (根据选择的选项调整)
- 用户名: `sa`
- 密码: (空)

## 文件结构说明 / File Structure Explanation

修改后，H2会创建以下文件：
- `testdb.mv.db` - 主数据文件
- `testdb.trace.db` - 跟踪文件 (可选)

## 验证数据持久化 / Verify Data Persistence

1. 启动应用，查看数据
2. 停止应用
3. 重新启动应用
4. 确认数据仍然存在

## 注意事项 / Important Notes

1. **备份**: 文件数据库支持备份和恢复
2. **性能**: 文件数据库比内存数据库稍慢，但仍然很快
3. **并发**: 文件模式支持更好的并发访问
4. **迁移**: 可以轻松在不同环境间迁移数据文件
