package com.example.controller;

import com.example.annotation.RequireAuth;
import com.example.entity.Customer;
import com.example.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Customer Controller / 客户控制器
 * 
 * Handles HTTP requests for Customer operations.
 * 处理客户操作的HTTP请求。
 * 
 * Provides 3 endpoints: Query, Create, Update
 * 提供3个端点：查询、创建、更新
 * 
 * @RequireAuth Applied to secure all customer operations
 * @RequireAuth 应用于保护所有客户操作
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@RequireAuth("Customer Management Access")
@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {
    
    private final CustomerService customerService;
    
    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }
    
    /**
     * 4. Customer Query API / 客户查询接口
     * 
     * Get all customers or search by various criteria
     * 获取所有客户或根据各种条件搜索
     * 
     * @param id customer ID (optional) / 客户ID（可选）
     * @param name search by name (optional) / 按名称搜索（可选）
     * @param email search by email (optional) / 按邮箱搜索（可选）
     * @param phone search by phone (optional) / 按电话搜索（可选）
     * @param customerType filter by type (optional) / 按类型筛选（可选）
     * @param status filter by status (optional) / 按状态筛选（可选）
     * @return list of customers / 客户列表
     */
    @GetMapping
    public ResponseEntity<List<Customer>> queryCustomers(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Customer.CustomerType customerType,
            @RequestParam(required = false) Customer.CustomerStatus status) {
        
        try {
            List<Customer> customers;
            
            if (id != null) {
                // Query by ID / 根据ID查询
                Optional<Customer> customer = customerService.getCustomerById(id);
                customers = customer.map(List::of).orElse(List.of());
            } else if (name != null || email != null || customerType != null || status != null) {
                // Search by multiple criteria / 根据多个条件搜索
                customers = customerService.searchCustomers(name, email, customerType, status);
            } else if (phone != null) {
                // Search by phone / 根据电话搜索
                customers = customerService.getCustomersByPhone(phone);
            } else {
                // Get all customers / 获取所有客户
                customers = customerService.getAllCustomers();
            }
            
            return ResponseEntity.ok(customers);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get customer by ID / 根据ID获取客户
     * 
     * @param id customer ID / 客户ID
     * @return customer or 404 if not found / 客户或404未找到
     */
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        try {
            Optional<Customer> customer = customerService.getCustomerById(id);
            return customer.map(ResponseEntity::ok)
                          .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 5. Customer Create API / 客户创建接口
     * 
     * Create a new customer
     * 创建新客户
     * 
     * @param customer customer data to create / 要创建的客户数据
     * @return created customer / 创建的客户
     */
    @PostMapping
    public ResponseEntity<Customer> createCustomer(@Valid @RequestBody Customer customer) {
        try {
            Customer createdCustomer = customerService.createCustomer(customer);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdCustomer);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 6. Customer Update API / 客户更新接口
     * 
     * Update an existing customer
     * 更新现有客户
     * 
     * @param id customer ID / 客户ID
     * @param customerDetails updated customer data / 更新的客户数据
     * @return updated customer / 更新的客户
     */
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, 
                                                 @Valid @RequestBody Customer customerDetails) {
        try {
            Customer updatedCustomer = customerService.updateCustomer(id, customerDetails);
            return ResponseEntity.ok(updatedCustomer);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Update customer status / 更新客户状态
     * 
     * @param id customer ID / 客户ID
     * @param status new status / 新状态
     * @return updated customer / 更新的客户
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<Customer> updateCustomerStatus(@PathVariable Long id, 
                                                       @RequestParam Customer.CustomerStatus status) {
        try {
            Customer updatedCustomer = customerService.updateCustomerStatus(id, status);
            return ResponseEntity.ok(updatedCustomer);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get customers by type / 根据类型获取客户
     * 
     * @param customerType customer type / 客户类型
     * @return list of customers / 客户列表
     */
    @GetMapping("/by-type/{customerType}")
    public ResponseEntity<List<Customer>> getCustomersByType(@PathVariable Customer.CustomerType customerType) {
        try {
            List<Customer> customers = customerService.getCustomersByType(customerType);
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get VIP customers / 获取VIP客户
     * 
     * @return list of VIP customers / VIP客户列表
     */
    @GetMapping("/vip")
    public ResponseEntity<List<Customer>> getVipCustomers() {
        try {
            List<Customer> customers = customerService.getVipCustomers();
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get active customers with orders / 获取有订单的有效客户
     * 
     * @return list of active customers with orders / 有订单的有效客户列表
     */
    @GetMapping("/active-with-orders")
    public ResponseEntity<List<Customer>> getActiveCustomersWithOrders() {
        try {
            List<Customer> customers = customerService.getActiveCustomersWithOrders();
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get customers created in date range / 获取在指定日期范围内创建的客户
     * 
     * @param startDate start date (ISO format) / 开始日期（ISO格式）
     * @param endDate end date (ISO format) / 结束日期（ISO格式）
     * @return list of customers / 客户列表
     */
    @GetMapping("/by-date-range")
    public ResponseEntity<List<Customer>> getCustomersByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            LocalDateTime start = LocalDateTime.parse(startDate);
            LocalDateTime end = LocalDateTime.parse(endDate);
            List<Customer> customers = customerService.getCustomersCreatedBetween(start, end);
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Delete customer / 删除客户
     * 
     * @param id customer ID / 客户ID
     * @return success response / 成功响应
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        try {
            customerService.deleteCustomer(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
