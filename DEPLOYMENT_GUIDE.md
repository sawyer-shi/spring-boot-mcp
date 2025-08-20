# 部署和使用指南 / Deployment and Usage Guide

## 🚀 快速部署 / Quick Deployment

### 环境要求 / Environment Requirements
- **Java**: JDK 17 或更高版本 / JDK 17 or higher
- **Maven**: 3.6+ 
- **内存**: 最少512MB / Minimum 512MB RAM
- **磁盘空间**: 最少100MB / Minimum 100MB disk space

### 一键部署 / One-Click Deployment

1. **下载并启动 / Download and Start**
```bash
# 克隆项目
git clone <repository-url>
cd spring-boot-mcp

# 编译并启动
mvn clean spring-boot:run
```

2. **验证部署 / Verify Deployment**
```bash
# 检查服务状态
curl http://localhost:8088/mcp/test

# 预期响应: {"status": "MCP Server is running", "timestamp": "..."}
```

## 🔧 配置选项 / Configuration Options

### 端口配置 / Port Configuration
默认端口: `8088`

如需修改，编辑 `src/main/resources/application.yml`:
```yaml
server:
  port: 9090  # 修改为您需要的端口
```

### 数据库配置 / Database Configuration
默认使用H2文件数据库，数据保存在 `./data/testdb.mv.db`

**内存数据库 (开发环境)**:
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```

**文件数据库 (生产环境)**:
```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```

### 网络配置 / Network Configuration
默认监听所有网络接口 (`0.0.0.0`)，如需限制访问:
```yaml
server:
  address: 127.0.0.1  # 仅本地访问
```

## 🤖 AI平台集成 / AI Platform Integration

### Dify集成 / Dify Integration

1. **添加MCP服务器**:
   - 进入Dify管理界面
   - 选择 "工具" → "MCP服务器"
   - 点击 "添加服务器"

2. **配置参数**:
   - **名称**: Spring Boot MCP
   - **端点URL**: `http://your-server-ip:8088/mcp`
   - **协议类型**: StreamableHTTP
   - **协议版本**: 2025-03-26

3. **测试连接**:
   - 点击 "测试连接"
   - 确认显示 "连接成功" 和工具列表

### CherryStudio集成 / CherryStudio Integration

1. **添加MCP服务器**:
   - 打开CherryStudio设置
   - 进入 "MCP服务器" 配置页面
   - 添加新的服务器配置

2. **配置参数**:
   - **服务器URL**: `http://your-server-ip:8088/mcp`
   - **协议**: StreamableHTTP
   - **启用流式传输**: 是

## 📝 使用示例 / Usage Examples

### 通过AI平台使用 / Using via AI Platforms

**产品查询**:
- "显示所有产品信息"
- "查找价格在100-500之间的产品"
- "搜索Electronics类别的产品"

**客户管理**:
- "显示所有VIP客户"
- "查找邮箱包含@gmail.com的客户"
- "获取最新注册的10个客户"

**订单查询**:
- "显示所有待处理的订单"
- "查看今天的订单列表"
- "查找金额超过1000的订单"

**报表生成**:
- "生成本月销售报表"
- "显示最畅销的产品"
- "按类别统计销售额"

### 直接API调用 / Direct API Calls

**获取产品信息**:
```bash
curl -X POST http://localhost:8088/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 1,
    "method": "tools/call",
    "params": {
      "name": "get_products",
      "arguments": {"action": "all", "limit": 10}
    }
  }'
```

**获取客户信息**:
```bash
curl -X POST http://localhost:8088/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 2,
    "method": "tools/call",
    "params": {
      "name": "get_customers",
      "arguments": {"action": "search", "query": "VIP"}
    }
  }'
```

## 🔍 监控和维护 / Monitoring and Maintenance

### 健康检查 / Health Check
```bash
# 基本健康检查
curl http://localhost:8088/mcp/test

# MCP协议检查
curl http://localhost:8088/mcp

# 数据库检查
curl http://localhost:8088/h2-console
```

### 日志监控 / Log Monitoring
应用启动后，观察控制台日志：
- ✅ 绿色信息: 正常操作
- ⚠️ 黄色警告: 需要注意的情况
- ❌ 红色错误: 需要立即处理的问题

### 数据备份 / Data Backup
**H2文件数据库备份**:
```bash
# 停止应用
# 复制数据库文件
cp ./data/testdb.mv.db ./backup/testdb_backup_$(date +%Y%m%d).mv.db
```

**数据恢复**:
```bash
# 停止应用
# 恢复数据库文件
cp ./backup/testdb_backup_20240120.mv.db ./data/testdb.mv.db
# 重启应用
```

## 🐛 故障排除 / Troubleshooting

### 常见问题和解决方案 / Common Issues and Solutions

1. **应用启动失败**
   ```
   问题: 端口8088被占用
   解决: netstat -ano | findstr :8088 (查找占用进程)
        taskkill /PID <进程ID> /F (结束进程)
   ```

2. **AI平台连接失败**
   ```
   问题: 无法连接到MCP服务器
   检查: 1. 服务器是否启动 (curl http://localhost:8088/mcp/test)
         2. 网络连接是否正常
         3. 防火墙是否阻止端口8088
   ```

3. **数据库连接错误**
   ```
   问题: H2数据库文件锁定
   解决: 1. 完全停止应用
         2. 删除 ./data/testdb.lock.db 文件
         3. 重启应用
   ```

4. **内存不足**
   ```
   问题: Java heap space
   解决: 增加JVM内存参数
        export MAVEN_OPTS="-Xmx1g -Xms512m"
        mvn spring-boot:run
   ```

### 性能调优 / Performance Tuning

**JVM参数优化**:
```bash
export MAVEN_OPTS="-Xmx2g -Xms1g -XX:+UseG1GC"
mvn spring-boot:run
```

**数据库连接池优化**:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
```

## 🚀 生产环境部署 / Production Deployment

### 使用JAR包部署 / Deploy with JAR

1. **构建JAR包**:
```bash
mvn clean package -DskipTests
```

2. **运行JAR包**:
```bash
java -jar target/spring-boot-mcp-1.0.0.jar
```

3. **后台运行**:
```bash
nohup java -jar target/spring-boot-mcp-1.0.0.jar > app.log 2>&1 &
```

### 使用Docker部署 / Deploy with Docker

1. **创建Dockerfile**:
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/spring-boot-mcp-1.0.0.jar app.jar
EXPOSE 8088
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

2. **构建和运行**:
```bash
docker build -t spring-boot-mcp .
docker run -d -p 8088:8088 --name mcp-server spring-boot-mcp
```

### 使用systemd服务 / Deploy as systemd Service

1. **创建服务文件** `/etc/systemd/system/spring-boot-mcp.service`:
```ini
[Unit]
Description=Spring Boot MCP Application
After=network.target

[Service]
Type=simple
User=mcp
ExecStart=/usr/bin/java -jar /opt/spring-boot-mcp/app.jar
WorkingDirectory=/opt/spring-boot-mcp
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

2. **启动服务**:
```bash
sudo systemctl daemon-reload
sudo systemctl enable spring-boot-mcp
sudo systemctl start spring-boot-mcp
```

## 📊 监控和指标 / Monitoring and Metrics

### 应用指标 / Application Metrics
访问: `http://localhost:8088/actuator/health`

### 自定义监控脚本 / Custom Monitoring Script
```bash
#!/bin/bash
# health_check.sh

URL="http://localhost:8088/mcp/test"
RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" $URL)

if [ $RESPONSE -eq 200 ]; then
    echo "✅ MCP Server is healthy"
    exit 0
else
    echo "❌ MCP Server is unhealthy (HTTP $RESPONSE)"
    exit 1
fi
```

## 🎯 最佳实践 / Best Practices

1. **安全配置**:
   - 使用HTTPS (生产环境)
   - 配置适当的CORS策略
   - 实施API限流

2. **性能优化**:
   - 启用数据库连接池
   - 配置适当的缓存策略
   - 监控JVM性能指标

3. **高可用性**:
   - 使用负载均衡器
   - 配置健康检查
   - 实施自动重启机制

4. **数据管理**:
   - 定期备份数据库
   - 监控磁盘使用情况
   - 实施日志轮转

---

🎉 **部署完成！您的Spring Boot MCP服务器现在已经准备好为AI平台提供服务了！**

🎉 **Deployment Complete! Your Spring Boot MCP server is now ready to serve AI platforms!**

如有问题，请参考故障排除部分或查看应用日志获取更多信息。
For any issues, please refer to the troubleshooting section or check application logs for more information.
