# Spring Boot MCP Application

一个标准的Spring Boot 3.x应用程序，提供商品、客户、订单管理和交易统计报表功能。

A standard Spring Boot 3.x application providing Product, Customer, Order management and Transaction Reports functionality.

## 项目概述 / Project Overview

本项目是一个基于Spring Boot 3.x和JDK 17构建的企业级应用程序，使用H2内存数据库作为本地缓存数据库。项目提供了完整的商品、客户、订单管理功能，以及强大的交易统计报表系统。

This project is an enterprise-level application built with Spring Boot 3.x and JDK 17, using H2 in-memory database as local cache database. It provides complete Product, Customer, Order management functionality, along with powerful transaction reporting system.

## 技术栈 / Technology Stack

- **框架 / Framework**: Spring Boot 3.2.0
- **Java版本 / Java Version**: JDK 17
- **数据库 / Database**: H2 In-Memory Database (本地缓存数据库)
- **ORM**: Spring Data JPA + Hibernate
- **缓存 / Caching**: Spring Cache (Simple Cache Provider)
- **构建工具 / Build Tool**: Maven
- **端口 / Port**: 8088

## 核心功能 / Core Features

### 1. 商品管理 / Product Management
- 商品查询 (支持多条件搜索) / Product Query (Multi-criteria search support)
- 商品创建 / Product Creation
- 商品更新 / Product Update
- 库存管理 / Inventory Management
- 类别管理 / Category Management

### 2. 客户管理 / Customer Management
- 客户查询 (支持多条件搜索) / Customer Query (Multi-criteria search support)
- 客户创建 / Customer Creation
- 客户更新 / Customer Update
- 客户类型管理 (个人/企业/VIP) / Customer Type Management (Individual/Business/VIP)
- 客户状态管理 / Customer Status Management

### 3. 订单管理 / Order Management
- 订单查询 (支持多条件搜索) / Order Query (Multi-criteria search support)
- 订单创建 / Order Creation
- 订单更新 / Order Update
- 订单状态管理 / Order Status Management
- 支付状态管理 / Payment Status Management
- 库存自动扣减 / Automatic Inventory Deduction

### 4. 交易统计报表 / Transaction Reports
- 综合交易报表 (宽表查询) / Comprehensive Transaction Report (Wide Table Query)
- 按类别销售统计 / Sales Statistics by Category
- 按客户销售统计 / Sales Statistics by Customer
- 最畅销商品统计 / Top Selling Products Statistics
- 月度销售趋势 / Monthly Sales Trend
- 订单状态分布 / Order Status Distribution
- 支付状态分布 / Payment Status Distribution

## API接口列表 / API Endpoints

### 商品接口 / Product APIs
1. **商品查询** / Product Query: `GET /api/products`
2. **商品创建** / Product Create: `POST /api/products`
3. **商品更新** / Product Update: `PUT /api/products/{id}`

### 客户接口 / Customer APIs
4. **客户查询** / Customer Query: `GET /api/customers`
5. **客户创建** / Customer Create: `POST /api/customers`
6. **客户更新** / Customer Update: `PUT /api/customers/{id}`

### 订单接口 / Order APIs
7. **订单查询** / Order Query: `GET /api/orders`
8. **订单创建** / Order Create: `POST /api/orders`
9. **订单更新** / Order Update: `PUT /api/orders/{id}`

### 报表接口 / Report APIs
10. **交易统计报表查询** / Transaction Report Query: `GET /api/reports/transactions`

## 快速开始 / Quick Start

### 前置要求 / Prerequisites
- JDK 17 或更高版本 / JDK 17 or higher
- Maven 3.6+ 
- Git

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
- H2数据库控制台 / H2 Console: http://localhost:8088/h2-console
  - JDBC URL: `jdbc:h2:mem:testdb`
  - 用户名 / Username: `sa`
  - 密码 / Password: (空 / empty)

## API使用示例 / API Usage Examples

### 1. 商品查询 / Product Query
```bash
# 获取所有商品 / Get all products
curl http://localhost:8088/api/products

# 根据名称搜索商品 / Search products by name
curl "http://localhost:8088/api/products?name=iPhone"

# 根据类别筛选商品 / Filter products by category
curl "http://localhost:8088/api/products?category=Electronics"

# 根据价格范围筛选 / Filter by price range
curl "http://localhost:8088/api/products?minPrice=100&maxPrice=1000"
```

### 2. 商品创建 / Product Creation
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

### 3. 客户查询 / Customer Query
```bash
# 获取所有客户 / Get all customers
curl http://localhost:8088/api/customers

# 根据名称搜索客户 / Search customers by name
curl "http://localhost:8088/api/customers?name=John"

# 获取VIP客户 / Get VIP customers
curl http://localhost:8088/api/customers/vip
```

### 4. 客户创建 / Customer Creation
```bash
curl -X POST http://localhost:8088/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Customer",
    "email": "test@example.com",
    "phone": "+1-555-0123",
    "address": "123 Test St"
  }'
```

### 5. 订单查询 / Order Query
```bash
# 获取所有订单 / Get all orders
curl http://localhost:8088/api/orders

# 根据客户ID查询订单 / Query orders by customer ID
curl "http://localhost:8088/api/orders?customerId=1"

# 根据状态筛选订单 / Filter orders by status
curl "http://localhost:8088/api/orders?status=PENDING"
```

### 6. 交易统计报表 / Transaction Report
```bash
# 获取交易统计报表 / Get transaction report
curl "http://localhost:8088/api/reports/transactions?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59"

# 获取类别销售统计 / Get sales by category
curl "http://localhost:8088/api/reports/sales-by-category?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59"

# 获取最畅销商品 / Get top selling products
curl "http://localhost:8088/api/reports/top-products?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59&limit=5"
```

## 数据模型 / Data Models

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

## 项目结构 / Project Structure

```
src/main/java/com/example/
├── SpringBootMcpApplication.java          # 主启动类 / Main Application Class
├── config/
│   └── DataInitializer.java               # 数据初始化器 / Data Initializer
├── controller/                            # 控制器层 / Controller Layer
│   ├── ProductController.java             # 商品控制器 / Product Controller
│   ├── CustomerController.java            # 客户控制器 / Customer Controller
│   ├── OrderController.java               # 订单控制器 / Order Controller
│   └── TransactionReportController.java   # 报表控制器 / Report Controller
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

## 特性说明 / Features Description

### 1. 本地缓存数据库 / Local Cache Database
- 使用H2内存数据库，应用启动时自动创建表结构
- 预填充示例数据，方便测试和演示
- 支持通过H2控制台直接查看和操作数据

### 2. 宽表查询 / Wide Table Query
- 交易统计报表使用原生SQL进行宽表查询
- 一次查询获取商品、客户、订单的完整关联信息
- 支持复杂的数据分析和统计功能

### 3. 缓存支持 / Caching Support
- 使用Spring Cache对频繁查询的数据进行缓存
- 提高应用性能，减少数据库访问

### 4. 数据验证 / Data Validation
- 使用Bean Validation进行数据校验
- 确保数据完整性和一致性

### 5. 事务管理 / Transaction Management
- 使用Spring事务管理确保数据一致性
- 订单创建时自动扣减库存，订单取消时自动恢复库存

## 开发说明 / Development Notes

### 添加新功能 / Adding New Features
1. 在相应的层次添加新的类或方法
2. 遵循现有的命名约定和代码结构
3. 添加适当的注释（支持中英文）
4. 更新README文档

### 测试 / Testing
- 应用启动后会自动创建示例数据
- 可以通过H2控制台查看数据库状态
- 使用curl或Postman测试API接口

### 故障排除 / Troubleshooting
- 检查Java版本是否为JDK 17+
- 确保端口8088未被占用
- 查看控制台日志获取详细错误信息

## 许可证 / License

MIT License

## 联系方式 / Contact

如有问题或建议，请通过以下方式联系：
For questions or suggestions, please contact:

- 项目地址 / Project Repository: [GitHub链接]
- 邮箱 / Email: [联系邮箱]

---

**注意**: 本项目使用H2内存数据库，应用重启后数据会重置。如需持久化数据，请修改配置使用文件数据库或其他持久化数据库。

**Note**: This project uses H2 in-memory database. Data will be reset after application restart. For data persistence, please modify configuration to use file-based database or other persistent databases.
