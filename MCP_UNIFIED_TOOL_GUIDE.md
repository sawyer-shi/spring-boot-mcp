# MCP协议使用指南 / MCP Protocol Usage Guide

## 🚀 概述 / Overview

本项目实现了标准的MCP (Model Context Protocol) 协议，基于StreamableHTTP传输和JSON-RPC 2.0消息格式，为AI平台提供统一的业务功能接口。支持Dify、CherryStudio等主流AI平台的无缝集成。

This project implements the standard MCP (Model Context Protocol) based on StreamableHTTP transport and JSON-RPC 2.0 message format, providing unified business functionality interfaces for AI platforms. Supports seamless integration with mainstream AI platforms like Dify and CherryStudio.

## 🔧 MCP协议规范 / MCP Protocol Specification

### 协议信息 / Protocol Information
- **协议版本 / Protocol Version**: `2025-03-26`
- **传输方式 / Transport**: StreamableHTTP
- **消息格式 / Message Format**: JSON-RPC 2.0
- **端点地址 / Endpoint**: `http://your-server:8088/mcp`

### 支持的消息类型 / Supported Message Types
1. **initialize** - 初始化连接 / Initialize Connection
2. **tools/list** - 获取工具列表 / Get Tools List
3. **tools/call** - 调用工具 / Call Tool
4. **notifications/initialized** - 初始化完成通知 / Initialization Complete Notification

## 🛠️ 可用工具 / Available Tools

### 1. **get_products** - 产品管理工具
**功能描述 / Description**: 获取产品信息，支持多条件搜索和分页

**参数 / Parameters**:
- `action` (string): 操作类型 (默认: "all")
  - `"all"` - 获取所有产品
  - `"search"` - 搜索产品
  - `"filter"` - 按条件筛选
- `query` (string): 搜索关键词或筛选条件
- `limit` (integer): 最大返回数量 (默认: 10)

**使用示例 / Usage Examples**:
```json
{
  "name": "get_products",
  "arguments": {
    "action": "all",
    "limit": 20
  }
}
```

### 2. **get_customers** - 客户管理工具
**功能描述 / Description**: 获取客户信息，支持多条件搜索和分页

**参数 / Parameters**:
- `action` (string): 操作类型 (默认: "all")
  - `"all"` - 获取所有客户
  - `"search"` - 搜索客户
  - `"filter"` - 按条件筛选
- `query` (string): 搜索关键词或筛选条件
- `limit` (integer): 最大返回数量 (默认: 10)

**使用示例 / Usage Examples**:
```json
{
  "name": "get_customers",
  "arguments": {
    "action": "search",
    "query": "VIP",
    "limit": 10
  }
}
```

### 3. **get_orders** - 订单管理工具
**功能描述 / Description**: 获取订单信息，支持按客户、状态、日期范围筛选

**参数 / Parameters**:
- `action` (string): 操作类型 (默认: "all")
  - `"all"` - 获取所有订单
  - `"search"` - 搜索订单
  - `"filter"` - 按条件筛选
- `query` (string): 搜索关键词或筛选条件
- `limit` (integer): 最大返回数量 (默认: 10)

**使用示例 / Usage Examples**:
```json
{
  "name": "get_orders",
  "arguments": {
    "action": "filter",
    "query": "PENDING",
    "limit": 15
  }
}
```

### 4. **generate_report** - 业务报表工具
**功能描述 / Description**: 生成综合业务报表，包括交易统计、销售分析等

**参数 / Parameters**:
- `action` (string): 报表类型 (默认: "all")
  - `"all"` - 综合报表
  - `"sales"` - 销售报表
  - `"transactions"` - 交易报表
- `query` (string): 报表筛选条件（如日期范围）
- `limit` (integer): 最大返回数量 (默认: 10)

**使用示例 / Usage Examples**:
```json
{
  "name": "generate_report",
  "arguments": {
    "action": "sales",
    "query": "2024-01-01,2024-12-31",
    "limit": 50
  }
}
```

## 🌐 API端点详解 / API Endpoints Details

### 服务器发现 / Server Discovery
```http
GET /mcp
```
**响应 / Response**:
```json
{
  "protocolVersion": "2025-03-26",
  "capabilities": {
    "tools": { "listChanged": true },
    "resources": { "subscribe": false, "listChanged": false },
    "prompts": { "listChanged": false },
    "logging": {}
  },
  "serverInfo": {
    "name": "spring-boot-mcp",
    "version": "1.0.0"
  }
}
```

### MCP协议消息处理 / MCP Protocol Message Handling
```http
POST /mcp
Content-Type: application/json
```

#### 初始化连接 / Initialize Connection
**请求 / Request**:
```json
{
  "jsonrpc": "2.0",
  "id": 0,
  "method": "initialize",
  "params": {
    "protocolVersion": "2025-03-26",
    "capabilities": {
      "sampling": {},
      "roots": { "listChanged": true }
    },
    "clientInfo": {
      "name": "Dify",
      "version": "1.7.0"
    }
  }
}
```

#### 获取工具列表 / Get Tools List
**请求 / Request**:
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "tools/list"
}
```

**响应 / Response**:
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "result": {
    "tools": [
      {
        "name": "get_products",
        "displayName": "Get Products",
        "description": "Retrieve all products or search products by criteria. Supports filtering and pagination.",
        "inputSchema": {
          "type": "object",
          "properties": {
            "action": {
              "type": "string",
              "description": "Action to perform (e.g., 'all', 'search', 'filter')",
              "default": "all"
            },
            "query": {
              "type": "string",
              "description": "Search query or filter criteria"
            },
            "limit": {
              "type": "integer",
              "description": "Maximum number of results to return",
              "default": 10
            }
          }
        }
      }
    ]
  }
}
```

#### 调用工具 / Call Tool
**请求 / Request**:
```json
{
  "jsonrpc": "2.0",
  "id": 2,
  "method": "tools/call",
  "params": {
    "name": "get_products",
    "arguments": {
      "action": "all",
      "limit": 10
    }
  }
}
```

**响应 / Response**:
```json
{
  "jsonrpc": "2.0",
  "id": 2,
  "result": {
    "content": [
      {
        "type": "text",
        "text": "📦 Products Information:\n\n1. iPhone 15 Pro (Electronics) - $999.00 [Stock: 50]\n   📝 Latest iPhone with advanced features\n\n2. Samsung Galaxy S24 (Electronics) - $899.00 [Stock: 30]\n   📝 Flagship Android smartphone\n\n..."
      }
    ]
  }
}
```

## 🤖 AI平台集成示例 / AI Platform Integration Examples

### Dify集成 / Dify Integration

1. **添加MCP服务器 / Add MCP Server**:
   - 服务器类型: StreamableHTTP
   - 端点URL: `http://your-server-ip:8088/mcp`
   - 协议版本: 2025-03-26

2. **自然语言查询示例 / Natural Language Query Examples**:
   - "显示所有产品信息"
   - "查找VIP客户列表"
   - "生成本月销售报表"
   - "查看待处理的订单"

### CherryStudio集成 / CherryStudio Integration

1. **配置MCP服务器 / Configure MCP Server**:
   - 协议: StreamableHTTP
   - 端点: `http://your-server-ip:8088/mcp`
   - 启用流式传输

2. **实时数据流 / Real-time Streaming**:
```http
GET /mcp/stream/{clientId}
Accept: text/event-stream
```

## 🔄 流式传输 / Streaming Support

### Server-Sent Events (SSE)
**端点 / Endpoint**: `GET /mcp/stream/{clientId}`
**内容类型 / Content-Type**: `text/event-stream`

**连接示例 / Connection Example**:
```javascript
const eventSource = new EventSource('/mcp/stream/client123');

eventSource.onmessage = function(event) {
  const data = JSON.parse(event.data);
  console.log('Received data:', data);
};

eventSource.addEventListener('connected', function(event) {
  console.log('Connected to stream:', event.data);
});
```

## 🧪 测试和调试 / Testing and Debugging

### 连接测试 / Connection Test
```bash
# 基本连接测试
curl http://localhost:8088/mcp/test

# 服务器发现测试
curl http://localhost:8088/mcp
```

### 完整MCP流程测试 / Complete MCP Flow Test
```bash
# 1. 初始化连接
curl -X POST http://localhost:8088/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 0,
    "method": "initialize",
    "params": {
      "protocolVersion": "2025-03-26",
      "capabilities": {"sampling": {}},
      "clientInfo": {"name": "TestClient", "version": "1.0"}
    }
  }'

# 2. 发送初始化完成通知
curl -X POST http://localhost:8088/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "method": "notifications/initialized"
  }'

# 3. 获取工具列表
curl -X POST http://localhost:8088/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 1,
    "method": "tools/list"
  }'

# 4. 调用工具
curl -X POST http://localhost:8088/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 2,
    "method": "tools/call",
    "params": {
      "name": "get_products",
      "arguments": {"action": "all", "limit": 5}
    }
  }'
```

## 🔧 配置说明 / Configuration

### 服务器配置 / Server Configuration
- **端口 / Port**: 8088
- **地址 / Address**: 0.0.0.0 (监听所有网络接口)
- **CORS**: 已启用，支持跨域访问
- **协议版本 / Protocol Version**: 自动适配客户端版本

### 客户端兼容性 / Client Compatibility
- ✅ **Dify**: 完全支持，包括Python HTTP客户端特性
- ✅ **CherryStudio**: 完全支持，包括JavaScript客户端特性
- ✅ **其他MCP客户端**: 遵循标准MCP协议，通用兼容

## 🐛 故障排除 / Troubleshooting

### 常见问题 / Common Issues

1. **连接失败 / Connection Failed**
   - 检查服务器是否启动: `curl http://localhost:8088/mcp/test`
   - 确认端口8088未被占用
   - 检查防火墙设置

2. **工具调用失败 / Tool Call Failed**
   - 确认工具名称正确: `get_products`, `get_customers`, `get_orders`, `generate_report`
   - 检查参数格式是否符合JSON-RPC 2.0规范
   - 查看服务器日志获取详细错误信息

3. **Dify集成问题 / Dify Integration Issues**
   - 确保使用正确的协议版本: `2025-03-26`
   - 检查Content-Type是否为`application/json`
   - 确认通知消息不包含`id`字段

4. **流式传输问题 / Streaming Issues**
   - 确认客户端支持Server-Sent Events
   - 检查网络连接稳定性
   - 验证客户端ID是否唯一

### 调试日志 / Debug Logs
服务器提供详细的调试日志，包括：
- 客户端类型检测结果
- 请求和响应详情
- 工具调用过程
- 错误信息和堆栈跟踪

## 📈 性能优化 / Performance Optimization

### 推荐配置 / Recommended Configuration
- **连接池大小**: 根据并发客户端数量调整
- **缓存策略**: 启用Spring Cache提高查询性能
- **日志级别**: 生产环境建议使用INFO级别
- **数据库连接**: 配置适当的连接池参数

### 扩展性 / Scalability
- 支持多客户端并发连接
- 无状态设计，便于水平扩展
- 可配置的限流和熔断机制

## 🎯 最佳实践 / Best Practices

1. **客户端实现 / Client Implementation**
   - 正确处理JSON-RPC 2.0协议
   - 实现适当的错误处理和重试机制
   - 使用合理的超时设置

2. **工具调用 / Tool Calling**
   - 使用描述性的查询参数
   - 适当设置limit参数避免返回过多数据
   - 处理可能的错误响应

3. **流式传输 / Streaming**
   - 实现连接断开重连机制
   - 处理网络异常情况
   - 适当的客户端ID管理

---

🎉 **恭喜！您现在已经掌握了MCP协议的使用方法。通过这个统一的接口，您可以轻松地将业务功能集成到各种AI平台中！**

🎉 **Congratulations! You now have mastered the usage of MCP protocol. Through this unified interface, you can easily integrate business functions into various AI platforms!**