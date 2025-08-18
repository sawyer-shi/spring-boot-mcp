package com.example.config;

import com.example.entity.Customer;
import com.example.entity.Order;
import com.example.entity.OrderItem;
import com.example.entity.Product;
import com.example.service.CustomerService;
import com.example.service.OrderService;
import com.example.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * Data Initializer / 数据初始化器
 * 
 * Initializes sample data for testing the application.
 * 初始化示例数据用于测试应用程序。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private final ProductService productService;
    private final CustomerService customerService;
    private final OrderService orderService;
    
    @Autowired
    public DataInitializer(ProductService productService, 
                          CustomerService customerService,
                          OrderService orderService) {
        this.productService = productService;
        this.customerService = customerService;
        this.orderService = orderService;
    }
    
    @Override
    public void run(String... args) throws Exception {
        initializeData();
    }
    
    /**
     * Initialize sample data / 初始化示例数据
     */
    private void initializeData() {
        try {
            System.out.println("Initializing sample data...");
            
            // Create sample products / 创建示例商品
            createSampleProducts();
            
            // Create sample customers / 创建示例客户
            createSampleCustomers();
            
            // Create sample orders / 创建示例订单
            createSampleOrders();
            
            System.out.println("Sample data initialization completed!");
            
        } catch (Exception e) {
            System.err.println("Error during data initialization: " + e.getMessage());
        }
    }
    
    /**
     * Create sample products / 创建示例商品
     */
    private void createSampleProducts() {
        Product[] products = {
            new Product("iPhone 15 Pro", "Latest Apple smartphone with advanced features", 
                       new BigDecimal("999.99"), 50, "Electronics"),
            new Product("Samsung Galaxy S24", "High-end Android smartphone", 
                       new BigDecimal("899.99"), 30, "Electronics"),
            new Product("MacBook Air M3", "Lightweight laptop with M3 chip", 
                       new BigDecimal("1299.99"), 25, "Computers"),
            new Product("Dell XPS 13", "Premium Windows laptop", 
                       new BigDecimal("1199.99"), 20, "Computers"),
            new Product("Sony WH-1000XM5", "Noise-canceling wireless headphones", 
                       new BigDecimal("399.99"), 100, "Audio"),
            new Product("AirPods Pro", "Apple wireless earbuds with ANC", 
                       new BigDecimal("249.99"), 75, "Audio"),
            new Product("Nike Air Max", "Comfortable running shoes", 
                       new BigDecimal("129.99"), 200, "Footwear"),
            new Product("Adidas Ultraboost", "High-performance running shoes", 
                       new BigDecimal("149.99"), 150, "Footwear"),
            new Product("The Great Gatsby", "Classic American novel", 
                       new BigDecimal("12.99"), 500, "Books"),
            new Product("Python Programming Guide", "Comprehensive Python tutorial", 
                       new BigDecimal("39.99"), 80, "Books")
        };
        
        for (Product product : products) {
            try {
                productService.createProduct(product);
            } catch (Exception e) {
                System.out.println("Product already exists: " + product.getName());
            }
        }
    }
    
    /**
     * Create sample customers / 创建示例客户
     */
    private void createSampleCustomers() {
        Customer[] customers = {
            new Customer("John Smith", "john.smith@email.com", "+1-555-0101", "123 Main St, New York, NY"),
            new Customer("Jane Doe", "jane.doe@email.com", "+1-555-0102", "456 Oak Ave, Los Angeles, CA"),
            new Customer("Bob Johnson", "bob.johnson@email.com", "+1-555-0103", "789 Pine St, Chicago, IL"),
            new Customer("Alice Brown", "alice.brown@email.com", "+1-555-0104", "321 Elm St, Houston, TX"),
            new Customer("Charlie Wilson", "charlie.wilson@email.com", "+1-555-0105", "654 Maple Ave, Phoenix, AZ")
        };
        
        // Set customer types / 设置客户类型
        customers[0].setCustomerType(Customer.CustomerType.VIP);
        customers[1].setCustomerType(Customer.CustomerType.BUSINESS);
        customers[2].setCustomerType(Customer.CustomerType.INDIVIDUAL);
        customers[3].setCustomerType(Customer.CustomerType.VIP);
        customers[4].setCustomerType(Customer.CustomerType.INDIVIDUAL);
        
        for (Customer customer : customers) {
            try {
                customerService.createCustomer(customer);
            } catch (Exception e) {
                System.out.println("Customer already exists: " + customer.getEmail());
            }
        }
    }
    
    /**
     * Create sample orders / 创建示例订单
     */
    private void createSampleOrders() {
        try {
            // Get some products and customers for orders / 获取一些商品和客户用于订单
            var products = productService.getAllProducts();
            var customers = customerService.getAllCustomers();
            
            if (products.isEmpty() || customers.isEmpty()) {
                System.out.println("No products or customers available for creating orders");
                return;
            }
            
            // Create order 1 / 创建订单1
            Order order1 = new Order();
            order1.setOrderNumber("ORD001_SAMPLE");
            order1.setCustomer(customers.get(0));
            order1.setShippingAddress("123 Main St, New York, NY");
            order1.setStatus(Order.OrderStatus.DELIVERED);
            order1.setPaymentStatus(Order.PaymentStatus.PAID);
            order1.setOrderDate(LocalDateTime.now().minusDays(5));
            
            OrderItem item1 = new OrderItem();
            item1.setProduct(products.get(0)); // iPhone 15 Pro
            item1.setQuantity(1);
            item1.setUnitPrice(products.get(0).getPrice());
            
            OrderItem item2 = new OrderItem();
            item2.setProduct(products.get(4)); // Sony headphones
            item2.setQuantity(1);
            item2.setUnitPrice(products.get(4).getPrice());
            
            order1.setOrderItems(Arrays.asList(item1, item2));
            
            // Create order 2 / 创建订单2
            Order order2 = new Order();
            order2.setOrderNumber("ORD002_SAMPLE");
            order2.setCustomer(customers.get(1));
            order2.setShippingAddress("456 Oak Ave, Los Angeles, CA");
            order2.setStatus(Order.OrderStatus.PROCESSING);
            order2.setPaymentStatus(Order.PaymentStatus.PAID);
            order2.setOrderDate(LocalDateTime.now().minusDays(2));
            
            OrderItem item3 = new OrderItem();
            item3.setProduct(products.get(2)); // MacBook Air
            item3.setQuantity(1);
            item3.setUnitPrice(products.get(2).getPrice());
            
            order2.setOrderItems(Arrays.asList(item3));
            
            // Create order 3 / 创建订单3
            Order order3 = new Order();
            order3.setOrderNumber("ORD003_SAMPLE");
            order3.setCustomer(customers.get(2));
            order3.setShippingAddress("789 Pine St, Chicago, IL");
            order3.setStatus(Order.OrderStatus.PENDING);
            order3.setPaymentStatus(Order.PaymentStatus.PENDING);
            order3.setOrderDate(LocalDateTime.now().minusHours(6));
            
            OrderItem item4 = new OrderItem();
            item4.setProduct(products.get(6)); // Nike shoes
            item4.setQuantity(2);
            item4.setUnitPrice(products.get(6).getPrice());
            
            OrderItem item5 = new OrderItem();
            item5.setProduct(products.get(8)); // Book
            item5.setQuantity(3);
            item5.setUnitPrice(products.get(8).getPrice());
            
            order3.setOrderItems(Arrays.asList(item4, item5));
            
            // Save orders / 保存订单
            orderService.createOrder(order1);
            orderService.createOrder(order2);
            orderService.createOrder(order3);
            
        } catch (Exception e) {
            System.err.println("Error creating sample orders: " + e.getMessage());
        }
    }
}
