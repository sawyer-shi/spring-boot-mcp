# API测试示例 / API Test Examples

## 基础信息 / Basic Information
- 应用地址 / Application URL: http://localhost:8088
- H2控制台 / H2 Console: http://localhost:8088/h2-console

## 1. 商品API测试 / Product API Tests

### 查询所有商品 / Get All Products
```bash
curl http://localhost:8088/api/products
```

### 根据名称搜索商品 / Search Products by Name
```bash
curl "http://localhost:8088/api/products?name=iPhone"
```

### 根据类别筛选 / Filter by Category
```bash
curl "http://localhost:8088/api/products?category=Electronics"
```

### 创建新商品 / Create New Product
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

## 2. 客户API测试 / Customer API Tests

### 查询所有客户 / Get All Customers
```bash
curl http://localhost:8088/api/customers
```

### 获取VIP客户 / Get VIP Customers
```bash
curl http://localhost:8088/api/customers/vip
```

### 创建新客户 / Create New Customer
```bash
curl -X POST http://localhost:8088/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Customer",
    "email": "test@example.com",
    "phone": "+1-555-0123",
    "address": "123 Test St",
    "customerType": "INDIVIDUAL"
  }'
```

## 3. 订单API测试 / Order API Tests

### 查询所有订单 / Get All Orders
```bash
curl http://localhost:8088/api/orders
```

### 根据状态筛选订单 / Filter Orders by Status
```bash
curl "http://localhost:8088/api/orders?status=PENDING"
```

### 创建新订单 / Create New Order
```bash
curl -X POST http://localhost:8088/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customer": {"id": 1},
    "shippingAddress": "123 Test Address",
    "orderItems": [
      {
        "product": {"id": 1},
        "quantity": 2
      }
    ]
  }'
```

## 4. 交易统计报表API测试 / Transaction Report API Tests

### 获取综合交易报表 / Get Comprehensive Transaction Report
```bash
curl "http://localhost:8088/api/reports/transactions?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59"
```

### 获取类别销售统计 / Get Sales by Category
```bash
curl "http://localhost:8088/api/reports/sales-by-category?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59"
```

### 获取客户销售统计 / Get Sales by Customer
```bash
curl "http://localhost:8088/api/reports/sales-by-customer?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59"
```

### 获取最畅销商品 / Get Top Selling Products
```bash
curl "http://localhost:8088/api/reports/top-products?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59&limit=5"
```

### 获取月度销售趋势 / Get Monthly Sales Trend
```bash
curl "http://localhost:8088/api/reports/monthly-trend?year=2024"
```

## 5. 浏览器测试 / Browser Testing

您也可以直接在浏览器中访问GET接口：

- 所有商品: http://localhost:8088/api/products
- 所有客户: http://localhost:8088/api/customers
- 所有订单: http://localhost:8088/api/orders
- VIP客户: http://localhost:8088/api/customers/vip
- 商品类别: http://localhost:8088/api/products/categories

## 6. H2数据库查询示例 / H2 Database Query Examples

连接到H2控制台后，您可以执行以下SQL查询：

```sql
-- 查看所有表 / View all tables
SHOW TABLES;

-- 查看商品数据 / View product data
SELECT * FROM PRODUCTS;

-- 查看客户数据 / View customer data
SELECT * FROM CUSTOMERS;

-- 查看订单数据 / View order data
SELECT * FROM ORDERS;

-- 查看订单项目数据 / View order items data
SELECT * FROM ORDER_ITEMS;

-- 综合查询示例 / Comprehensive query example
SELECT 
    o.order_number,
    c.name as customer_name,
    p.name as product_name,
    oi.quantity,
    oi.subtotal
FROM orders o
JOIN customers c ON o.customer_id = c.id
JOIN order_items oi ON o.id = oi.order_id
JOIN products p ON oi.product_id = p.id;
```

## 注意事项 / Notes

1. **数据初始化**: 应用启动时会自动创建示例数据
2. **内存数据库**: 当前使用内存数据库，重启后数据会重置
3. **API响应**: 所有API都返回JSON格式数据
4. **错误处理**: API包含完整的错误处理和状态码
5. **缓存**: 部分查询接口使用了缓存来提高性能
