package com.example.config;

import com.example.entity.Customer;
import com.example.entity.Product;
import com.example.entity.Order;
import com.example.entity.OrderItem;
import com.example.service.CustomerService;
import com.example.service.ProductService;
import com.example.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Data Initializer / 数据初始化器
 * 
 * Initializes sample data when the application starts (only if database is empty).
 * 应用启动时初始化示例数据（仅当数据库为空时）。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private final CustomerService customerService;
    private final ProductService productService;
    private final OrderService orderService;
    
    @Autowired
    public DataInitializer(CustomerService customerService, 
                          ProductService productService, 
                          OrderService orderService) {
        this.customerService = customerService;
        this.productService = productService;
        this.orderService = orderService;
    }
    
    @Override
    public void run(String... args) throws Exception {
        // Check if data already exists / 检查数据是否已存在
        if (customerService.getAllCustomers().isEmpty()) {
            System.out.println("===========================================");
            System.out.println("Initializing sample data...");
            System.out.println("正在初始化示例数据...");
            
            // Create sample customers / 创建示例客户
            Customer customer1 = new Customer("张三", "zhangsan@example.com", "13800138001", "北京市朝阳区");
            customer1.setCustomerType(Customer.CustomerType.INDIVIDUAL);
            customer1.setStatus(Customer.CustomerStatus.ACTIVE);
            customer1 = customerService.createCustomer(customer1);
            
            Customer customer2 = new Customer("李四科技有限公司", "lisi@company.com", "13800138002", "上海市浦东新区");
            customer2.setCustomerType(Customer.CustomerType.BUSINESS);
            customer2.setStatus(Customer.CustomerStatus.ACTIVE);
            customer2 = customerService.createCustomer(customer2);
            
            Customer customer3 = new Customer("王五", "wangwu@vip.com", "13800138003", "深圳市南山区");
            customer3.setCustomerType(Customer.CustomerType.VIP);
            customer3.setStatus(Customer.CustomerStatus.ACTIVE);
            customer3 = customerService.createCustomer(customer3);
            
            // Create sample products / 创建示例商品
            Product product1 = new Product("iPhone 15 Pro", "最新款苹果手机", new BigDecimal("8999.00"), 50, "电子产品");
            product1.setStatus(Product.ProductStatus.ACTIVE);
            product1 = productService.createProduct(product1);
            
            Product product2 = new Product("MacBook Air M3", "轻薄笔记本电脑", new BigDecimal("9999.00"), 30, "电子产品");
            product2.setStatus(Product.ProductStatus.ACTIVE);
            product2 = productService.createProduct(product2);
            
            Product product3 = new Product("AirPods Pro 2", "主动降噪无线耳机", new BigDecimal("1899.00"), 100, "电子产品");
            product3.setStatus(Product.ProductStatus.ACTIVE);
            product3 = productService.createProduct(product3);
            
            Product product4 = new Product("iPad Pro 12.9", "专业平板电脑", new BigDecimal("7999.00"), 20, "电子产品");
            product4.setStatus(Product.ProductStatus.ACTIVE);
            product4 = productService.createProduct(product4);
            
            // Create sample orders / 创建示例订单
            Order order1 = new Order(customer1, "北京市朝阳区建国路1号");
            order1.setNotes("请在工作日送货");
            
            OrderItem item1 = new OrderItem();
            item1.setProduct(product1);
            item1.setQuantity(1);
            item1.setUnitPrice(product1.getPrice());
            order1.addOrderItem(item1);
            
            OrderItem item2 = new OrderItem();
            item2.setProduct(product3);
            item2.setQuantity(2);
            item2.setUnitPrice(product3.getPrice());
            order1.addOrderItem(item2);
            
            order1 = orderService.createOrder(order1);
            
            Order order2 = new Order(customer2, "上海市浦东新区张江高科技园区");
            order2.setNotes("批量采购，请提供发票");
            
            OrderItem item3 = new OrderItem();
            item3.setProduct(product2);
            item3.setQuantity(5);
            item3.setUnitPrice(product2.getPrice());
            order2.addOrderItem(item3);
            
            order2 = orderService.createOrder(order2);
            
            System.out.println("Sample data initialized successfully!");
            System.out.println("示例数据初始化成功！");
            System.out.println("- Customers: " + customerService.getAllCustomers().size());
            System.out.println("- Products: " + productService.getAllProducts().size());
            System.out.println("- Orders: " + orderService.getAllOrders().size());
            System.out.println("===========================================");
        } else {
            System.out.println("===========================================");
            System.out.println("Data already exists, skipping initialization");
            System.out.println("数据已存在，跳过初始化");
            System.out.println("- Customers: " + customerService.getAllCustomers().size());
            System.out.println("- Products: " + productService.getAllProducts().size());
            System.out.println("- Orders: " + orderService.getAllOrders().size());
            System.out.println("===========================================");
        }
    }
}