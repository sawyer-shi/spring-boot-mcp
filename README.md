# Spring Boot MCP Application

一个基于Spring Boot 3.x的企业级应用程序，提供商品、客户、订单管理和交易统计报表功能，并通过MCP (Model Context Protocol) 协议为AI平台提供服务。

A Spring Boot 3.x enterprise application providing Product, Customer, Order management and Transaction Reports functionality, with MCP (Model Context Protocol) support for AI platforms.

## 🚀 项目概述 / Project Overview

本项目是一个基于Spring Boot 3.x和JDK 17构建的企业级应用程序，使用H2文件数据库作为数据存储。项目不仅提供了完整的商品、客户、订单管理功能，还实现了标准的MCP协议，可以与Dify、CherryStudio等AI平台无缝集成。

This project is an enterprise-level application built with Spring Boot 3.x and JDK 17, using H2 file database for data storage. It provides complete Product, Customer, Order management functionality and implements standard MCP protocol for seamless integration with AI platforms like Dify and CherryStudio.

## 🛠️ 技术栈 / Technology Stack

- **框架 / Framework**: Spring Boot 3.2.0
- **Java版本 / Java Version**: JDK 17
- **数据库 / Database**: H2 File Database (文件数据库)
- **ORM**: Spring Data JPA + Hibernate
- **缓存 / Caching**: Spring Cache (Simple Cache Provider)
- **构建工具 / Build Tool**: Maven
- **端口 / Port**: 8088
- **MCP协议 / MCP Protocol**: StreamableHTTP (JSON-RPC 2.0)

## 🎯 核心功能 / Core Features

### 1. 商品管理 / Product Management
- ✅ 商品查询 (支持多条件搜索) / Product Query (Multi-criteria search support)
- ✅ 商品创建和更新 / Product Creation and Update
- ✅ 库存管理 / Inventory Management
- ✅ 类别管理 / Category Management

### 2. 客户管理 / Customer Management
- ✅ 客户查询 (支持多条件搜索) / Customer Query (Multi-criteria search support)
- ✅ 客户创建和更新 / Customer Creation and Update
- ✅ 客户类型管理 (个人/企业/VIP) / Customer Type Management (Individual/Business/VIP)
- ✅ 客户状态管理 / Customer Status Management

### 3. 订单管理 / Order Management
- ✅ 订单查询 (支持多条件搜索) / Order Query (Multi-criteria search support)
- ✅ 订单创建和更新 / Order Creation and Update
- ✅ 订单状态管理 / Order Status Management
- ✅ 支付状态管理 / Payment Status Management
- ✅ 库存自动扣减 / Automatic Inventory Deduction

### 4. 交易统计报表 / Transaction Reports
- ✅ 综合交易报表 (宽表查询) / Comprehensive Transaction Report (Wide Table Query)
- ✅ 按类别销售统计 / Sales Statistics by Category
- ✅ 按客户销售统计 / Sales Statistics by Customer

### 5. MCP协议支持 / MCP Protocol Support
- ✅ **StreamableHTTP协议** / StreamableHTTP Protocol: 基于HTTP的MCP实现
- ✅ **JSON-RPC 2.0** / JSON-RPC 2.0: 标准的消息格式
- ✅ **多平台兼容** / Multi-platform Compatible: 支持Dify、CherryStudio等
- ✅ **工具集成** / Tool Integration: 所有业务功能都可作为AI工具使用
- ✅ **实时流式传输** / Real-time Streaming: 支持SSE流式数据传输

## 🌐 MCP端点 / MCP Endpoints

### MCP协议端点 / MCP Protocol Endpoints
```
GET  /mcp                    # MCP服务器发现 / Server Discovery
POST /mcp                    # MCP协议消息处理 / Protocol Message Handling
GET  /mcp/stream/{clientId}  # SSE流式传输 / SSE Streaming
GET  /mcp/test              # 连接测试 / Connection Test
```

### 可用MCP工具 / Available MCP Tools
1. **get_products** - 获取产品信息 / Get Product Information
2. **get_customers** - 获取客户信息 / Get Customer Information  
3. **get_orders** - 获取订单信息 / Get Order Information
4. **generate_report** - 生成业务报表 / Generate Business Reports

## 📋 传统REST API接口 / Traditional REST API Endpoints

### 商品接口 / Product APIs
- `GET /api/products` - 商品查询 / Product Query
- `POST /api/products` - 商品创建 / Product Create
- `PUT /api/products/{id}` - 商品更新 / Product Update

### 客户接口 / Customer APIs
- `GET /api/customers` - 客户查询 / Customer Query
- `POST /api/customers` - 客户创建 / Customer Create
- `PUT /api/customers/{id}` - 客户更新 / Customer Update

### 订单接口 / Order APIs
- `GET /api/orders` - 订单查询 / Order Query
- `POST /api/orders` - 订单创建 / Order Create
- `PUT /api/orders/{id}` - 订单更新 / Order Update

### 报表接口 / Report APIs
- `GET /api/reports/transactions` - 交易统计报表 / Transaction Report

## 🚀 快速开始 / Quick Start

### 前置要求 / Prerequisites
- **JDK 17** 或更高版本 / JDK 17 or higher
- **Maven 3.6+**
- **Git**

### 安装和运行 / Installation and Running

1. **克隆项目** / Clone the project
```bash
git clone <repository-url>
cd spring-boot-mcp
```

2. **编译项目** / Build the project
```bash
mvn clean compile
```

3. **运行应用** / Run the application
```bash
mvn spring-boot:run
```

4. **访问应用** / Access the application
- 应用地址 / Application URL: http://localhost:8088
- MCP服务发现 / MCP Server Discovery: http://localhost:8088/mcp
- H2数据库控制台 / H2 Console: http://localhost:8088/h2-console
  - JDBC URL: `jdbc:h2:file:./data/testdb`
  - 用户名 / Username: `sa`
  - 密码 / Password: (空 / empty)

## 🤖 AI平台集成 / AI Platform Integration

### Dify集成 / Dify Integration
1. 在Dify中添加MCP服务器
2. 服务器地址: `http://你的IP:8088/mcp`
3. 协议类型: StreamableHTTP
4. Dify将自动发现可用工具

### CherryStudio集成 / CherryStudio Integration
1. 在CherryStudio中配置MCP服务器
2. 端点URL: `http://你的IP:8088/mcp`
3. 支持实时流式数据传输

### 使用示例 / Usage Examples

**通过AI平台使用自然语言查询：**
- "显示所有产品信息"
- "查找VIP客户列表"
- "生成本月销售报表"
- "查看待处理的订单"

## 📊 数据模型 / Data Models

### Product (商品)
- id: 商品ID / Product ID
- name: 商品名称 / Product Name
- description: 商品描述 / Description
- price: 价格 / Price
- stockQuantity: 库存数量 / Stock Quantity
- category: 类别 / Category
- status: 状态 (ACTIVE, INACTIVE, DISCONTINUED)

### Customer (客户)
- id: 客户ID / Customer ID
- name: 客户姓名 / Customer Name
- email: 邮箱 / Email
- phone: 电话 / Phone
- address: 地址 / Address
- customerType: 客户类型 (INDIVIDUAL, BUSINESS, VIP)
- status: 状态 (ACTIVE, INACTIVE, SUSPENDED)

### Order (订单)
- id: 订单ID / Order ID
- orderNumber: 订单编号 / Order Number
- customer: 客户信息 / Customer Information
- orderItems: 订单项目 / Order Items
- totalAmount: 总金额 / Total Amount
- status: 订单状态 (PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED)
- paymentStatus: 支付状态 (PENDING, PAID, FAILED, REFUNDED)
- orderDate: 订单日期 / Order Date
- shippingAddress: 收货地址 / Shipping Address

## 🏗️ 项目结构 / Project Structure

```
src/main/java/com/example/
├── SpringBootMcpApplication.java          # 主启动类 / Main Application Class
├── config/
│   └── DataInitializer.java               # 数据初始化器 / Data Initializer
├── controller/                            # 控制器层 / Controller Layer
│   ├── ProductController.java             # 商品控制器 / Product Controller
│   ├── CustomerController.java            # 客户控制器 / Customer Controller
│   ├── OrderController.java               # 订单控制器 / Order Controller
│   ├── TransactionReportController.java   # 报表控制器 / Report Controller
│   └── UniversalMcpController.java        # MCP控制器 / MCP Controller
├── dto/                                   # 数据传输对象 / Data Transfer Objects
│   └── TransactionReportDto.java          # 交易报表DTO / Transaction Report DTO
├── entity/                                # 实体类 / Entity Classes
│   ├── Product.java                       # 商品实体 / Product Entity
│   ├── Customer.java                      # 客户实体 / Customer Entity
│   ├── Order.java                         # 订单实体 / Order Entity
│   └── OrderItem.java                     # 订单项目实体 / Order Item Entity
├── repository/                            # 数据访问层 / Repository Layer
│   ├── ProductRepository.java             # 商品数据访问 / Product Repository
│   ├── CustomerRepository.java            # 客户数据访问 / Customer Repository
│   ├── OrderRepository.java               # 订单数据访问 / Order Repository
│   └── OrderItemRepository.java           # 订单项目数据访问 / Order Item Repository
└── service/                               # 业务逻辑层 / Service Layer
    ├── ProductService.java                # 商品服务 / Product Service
    ├── CustomerService.java               # 客户服务 / Customer Service
    ├── OrderService.java                  # 订单服务 / Order Service
    └── TransactionReportService.java      # 报表服务 / Report Service
```

## ⚙️ 配置说明 / Configuration

### 数据库配置 / Database Configuration
项目默认使用H2文件数据库，数据持久化存储在 `./data/testdb.mv.db` 文件中。

The project uses H2 file database by default, with persistent data stored in `./data/testdb.mv.db` file.

### 网络配置 / Network Configuration
- 服务器地址: `0.0.0.0` (监听所有网络接口)
- 端口: `8088`
- 支持跨域访问 / CORS enabled

### MCP协议配置 / MCP Protocol Configuration
- 协议版本: `2025-03-26`
- 传输方式: StreamableHTTP
- 消息格式: JSON-RPC 2.0
- 支持通知和流式传输

## 🔧 API使用示例 / API Usage Examples

### 1. 商品查询 / Product Query
```bash
# 获取所有商品 / Get all products
curl http://localhost:8088/api/products

# 根据名称搜索商品 / Search products by name
curl "http://localhost:8088/api/products?name=iPhone"

# 根据类别筛选商品 / Filter products by category
curl "http://localhost:8088/api/products?category=Electronics"
```

### 2. 创建商品 / Create Product
```bash
curl -X POST http://localhost:8088/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Product",
    "description": "A test product",
    "price": 99.99,
    "stockQuantity": 100,
    "category": "Test"
  }'
```

### 3. MCP协议测试 / MCP Protocol Test
```bash
# 服务器发现 / Server Discovery
curl http://localhost:8088/mcp

# 连接测试 / Connection Test
curl http://localhost:8088/mcp/test
```

## 🐛 故障排除 / Troubleshooting

### 常见问题 / Common Issues

1. **端口被占用** / Port Already in Use
   - 检查端口8088是否被其他应用占用
   - 修改 `application.yml` 中的端口配置

2. **数据库连接失败** / Database Connection Failed
   - 确保 `./data` 目录存在且可写
   - 检查H2数据库文件权限

3. **MCP连接失败** / MCP Connection Failed
   - 确认服务器地址配置正确
   - 检查网络连接和防火墙设置
   - 查看服务器日志获取详细错误信息

4. **Java版本问题** / Java Version Issue
   - 确保使用JDK 17或更高版本
   - 检查JAVA_HOME环境变量

### 日志查看 / Log Viewing
应用启动后，查看控制台日志获取详细的运行信息和错误提示。

After application startup, check console logs for detailed runtime information and error messages.

## 🎉 特性亮点 / Feature Highlights

✅ **企业级架构** / Enterprise Architecture - 分层设计，易于维护和扩展
✅ **数据持久化** / Data Persistence - H2文件数据库，重启后数据不丢失
✅ **MCP协议支持** / MCP Protocol Support - 与主流AI平台无缝集成
✅ **多平台兼容** / Multi-platform Compatible - 支持Dify、CherryStudio等
✅ **实时数据流** / Real-time Streaming - 支持SSE流式数据传输
✅ **完整的CRUD操作** / Complete CRUD Operations - 支持所有基本数据操作
✅ **事务管理** / Transaction Management - 确保数据一致性
✅ **缓存支持** / Caching Support - 提高查询性能
✅ **数据验证** / Data Validation - 完整的输入验证机制
✅ **双语支持** / Bilingual Support - 中英文注释和文档

## 📄 许可证 / License

MIT License

## 📞 联系方式 / Contact

如有问题或建议，请通过以下方式联系：
For questions or suggestions, please contact:

- 项目地址 / Project Repository: [GitHub链接]
- 邮箱 / Email: [联系邮箱]

---

**注意**: 本项目使用H2文件数据库，数据会持久化保存。如需清空数据，请删除 `./data/testdb.mv.db` 文件后重启应用。

**Note**: This project uses H2 file database with persistent data storage. To clear data, delete the `./data/testdb.mv.db` file and restart the application.