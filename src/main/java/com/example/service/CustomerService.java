package com.example.service;

import com.example.entity.Customer;
import com.example.entity.Customer.CustomerType;
import com.example.entity.Customer.CustomerStatus;
import com.example.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Customer Service / 客户服务类
 * 
 * Handles business logic for Customer operations.
 * 处理客户操作的业务逻辑。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@Service
@Transactional
public class CustomerService {
    
    private final CustomerRepository customerRepository;
    
    @Autowired
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    /**
     * Get all customers / 获取所有客户
     * 
     * @return list of all customers / 所有客户列表
     */
    @Cacheable(value = "customers", key = "'all'")
    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    
    /**
     * Get customer by ID / 根据ID获取客户
     * 
     * @param id customer ID / 客户ID
     * @return optional customer / 可选客户
     */
    @Cacheable(value = "customers", key = "#id")
    @Transactional(readOnly = true)
    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }
    
    /**
     * Create new customer / 创建新客户
     * 
     * @param customer customer to create / 要创建的客户
     * @return created customer / 创建的客户
     * @throws IllegalArgumentException if email already exists / 如果邮箱已存在
     */
    @CacheEvict(value = "customers", allEntries = true)
    public Customer createCustomer(Customer customer) {
        if (customer.getEmail() != null && customerRepository.existsByEmail(customer.getEmail())) {
            throw new IllegalArgumentException("Customer with email '" + customer.getEmail() + "' already exists");
        }
        
        return customerRepository.save(customer);
    }
    
    /**
     * Update existing customer / 更新现有客户
     * 
     * @param id customer ID / 客户ID
     * @param customerDetails updated customer details / 更新的客户详情
     * @return updated customer / 更新的客户
     * @throws RuntimeException if customer not found / 如果客户未找到
     */
    @CacheEvict(value = "customers", key = "#id")
    public Customer updateCustomer(Long id, Customer customerDetails) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        
        // Check if email is being changed and if new email already exists / 检查邮箱是否被更改以及新邮箱是否已存在
        if (customerDetails.getEmail() != null && 
            !customerDetails.getEmail().equals(customer.getEmail()) &&
            customerRepository.existsByEmail(customerDetails.getEmail())) {
            throw new IllegalArgumentException("Customer with email '" + customerDetails.getEmail() + "' already exists");
        }
        
        // Update customer fields (only non-null values) / 更新客户字段（仅非空值）
        if (customerDetails.getName() != null) {
            customer.setName(customerDetails.getName());
        }
        if (customerDetails.getEmail() != null) {
            customer.setEmail(customerDetails.getEmail());
        }
        if (customerDetails.getPhone() != null) {
            customer.setPhone(customerDetails.getPhone());
        }
        if (customerDetails.getAddress() != null) {
            customer.setAddress(customerDetails.getAddress());
        }
        if (customerDetails.getCustomerType() != null) {
            customer.setCustomerType(customerDetails.getCustomerType());
        }
        if (customerDetails.getStatus() != null) {
            customer.setStatus(customerDetails.getStatus());
        }
        
        return customerRepository.save(customer);
    }
    
    /**
     * Update customer fields from parameters map / 从参数映射更新客户字段
     * 
     * @param id customer ID / 客户ID
     * @param fields map of fields to update / 要更新的字段映射
     * @return updated customer / 更新的客户
     * @throws RuntimeException if customer not found / 如果客户未找到
     */
    @CacheEvict(value = "customers", key = "#id")
    public Customer updateCustomerFields(Long id, Map<String, Object> fields) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        
        // Check if email is being changed and if new email already exists / 检查邮箱是否被更改以及新邮箱是否已存在
        if (fields.get("email") != null && 
            !((String) fields.get("email")).equals(customer.getEmail()) &&
            customerRepository.existsByEmail((String) fields.get("email"))) {
            throw new IllegalArgumentException("Customer with email '" + fields.get("email") + "' already exists");
        }
        
        // Update only provided fields / 只更新提供的字段
        if (fields.get("name") != null) {
            customer.setName((String) fields.get("name"));
        }
        if (fields.get("email") != null) {
            customer.setEmail((String) fields.get("email"));
        }
        if (fields.get("phone") != null) {
            customer.setPhone((String) fields.get("phone"));
        }
        if (fields.get("address") != null) {
            customer.setAddress((String) fields.get("address"));
        }
        if (fields.get("customerType") != null) {
            try {
                customer.setCustomerType(CustomerType.valueOf(((String) fields.get("customerType")).toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid customer type. Valid values: INDIVIDUAL, BUSINESS, VIP");
            }
        }
        if (fields.get("status") != null) {
            try {
                customer.setStatus(CustomerStatus.valueOf(((String) fields.get("status")).toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid status. Valid values: ACTIVE, INACTIVE, SUSPENDED");
            }
        }
        
        return customerRepository.save(customer);
    }
    
    /**
     * Delete customer / 删除客户
     * 
     * @param id customer ID / 客户ID
     * @throws RuntimeException if customer not found / 如果客户未找到
     */
    @CacheEvict(value = "customers", key = "#id")
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new RuntimeException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
    }
    
    /**
     * Search customers by name / 根据姓名搜索客户
     * 
     * @param name search keyword / 搜索关键字
     * @return list of matching customers / 匹配的客户列表
     */
    @Transactional(readOnly = true)
    public List<Customer> searchCustomersByName(String name) {
        return customerRepository.findByNameContainingIgnoreCase(name);
    }
    
    /**
     * Get customer by email / 根据邮箱获取客户
     * 
     * @param email customer email / 客户邮箱
     * @return optional customer / 可选客户
     */
    @Transactional(readOnly = true)
    public Optional<Customer> getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }
    
    /**
     * Get customers by phone / 根据电话获取客户
     * 
     * @param phone customer phone / 客户电话
     * @return list of customers / 客户列表
     */
    @Transactional(readOnly = true)
    public List<Customer> getCustomersByPhone(String phone) {
        return customerRepository.findByPhone(phone);
    }
    
    /**
     * Get customers by type / 根据类型获取客户
     * 
     * @param customerType customer type / 客户类型
     * @return list of customers / 客户列表
     */
    @Cacheable(value = "customers", key = "'type_' + #customerType")
    @Transactional(readOnly = true)
    public List<Customer> getCustomersByType(Customer.CustomerType customerType) {
        return customerRepository.findByCustomerType(customerType);
    }
    
    /**
     * Get customers by status / 根据状态获取客户
     * 
     * @param status customer status / 客户状态
     * @return list of customers / 客户列表
     */
    @Transactional(readOnly = true)
    public List<Customer> getCustomersByStatus(Customer.CustomerStatus status) {
        return customerRepository.findByStatus(status);
    }
    
    /**
     * Get VIP customers / 获取VIP客户
     * 
     * @return list of VIP customers / VIP客户列表
     */
    @Cacheable(value = "customers", key = "'vip'")
    @Transactional(readOnly = true)
    public List<Customer> getVipCustomers() {
        return customerRepository.findVipCustomers();
    }
    
    /**
     * Get active customers with orders / 获取有订单的有效客户
     * 
     * @return list of active customers with orders / 有订单的有效客户列表
     */
    @Transactional(readOnly = true)
    public List<Customer> getActiveCustomersWithOrders() {
        return customerRepository.findActiveCustomersWithOrders();
    }
    
    /**
     * Get customers created in date range / 获取在指定日期范围内创建的客户
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return list of customers / 客户列表
     */
    @Transactional(readOnly = true)
    public List<Customer> getCustomersCreatedBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return customerRepository.findByCreatedAtBetween(startDate, endDate);
    }
    
    /**
     * Search customers by multiple criteria / 根据多个条件搜索客户
     * 
     * @param name name keyword / 姓名关键字
     * @param email email keyword / 邮箱关键字
     * @param customerType customer type / 客户类型
     * @param status customer status / 客户状态
     * @return list of customers / 客户列表
     */
    @Transactional(readOnly = true)
    public List<Customer> searchCustomers(String name, String email, Customer.CustomerType customerType, Customer.CustomerStatus status) {
        return customerRepository.searchCustomers(name, email, customerType, status);
    }
    
    /**
     * Update customer status / 更新客户状态
     * 
     * @param id customer ID / 客户ID
     * @param status new status / 新状态
     * @return updated customer / 更新的客户
     * @throws RuntimeException if customer not found / 如果客户未找到
     */
    @CacheEvict(value = "customers", key = "#id")
    public Customer updateCustomerStatus(Long id, Customer.CustomerStatus status) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        
        customer.setStatus(status);
        return customerRepository.save(customer);
    }
    
    /**
     * Check if customer exists / 检查客户是否存在
     * 
     * @param id customer ID / 客户ID
     * @return true if exists / 如果存在返回true
     */
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return customerRepository.existsById(id);
    }
    
    /**
     * Get customer count by type / 根据类型获取客户数量
     * 
     * @param customerType customer type / 客户类型
     * @return count of customers / 客户数量
     */
    @Transactional(readOnly = true)
    public long getCustomerCountByType(Customer.CustomerType customerType) {
        return customerRepository.countByCustomerType(customerType);
    }
    
    /**
     * Get customer count by status / 根据状态获取客户数量
     * 
     * @param status customer status / 客户状态
     * @return count of customers / 客户数量
     */
    @Transactional(readOnly = true)
    public long getCustomerCountByStatus(Customer.CustomerStatus status) {
        return customerRepository.countByStatus(status);
    }
    
    /**
     * Query customers with dynamic parameters / 使用动态参数查询客户
     * 
     * @param queryParams map of query parameters / 查询参数映射
     * @return list of customers matching criteria / 符合条件的客户列表
     */
    @Transactional(readOnly = true)
    public List<Customer> queryCustomers(Map<String, Object> queryParams) {
        if (queryParams == null || queryParams.isEmpty()) {
            return getAllCustomers();
        }
        
        // Build dynamic query based on parameters / 根据参数构建动态查询
        String name = (String) queryParams.get("name");
        String email = (String) queryParams.get("email");
        String phone = (String) queryParams.get("phone");
        String address = (String) queryParams.get("address");
        String customerTypeStr = (String) queryParams.get("customerType");
        String statusStr = (String) queryParams.get("status");
        Long id = queryParams.get("id") != null ? Long.valueOf(queryParams.get("id").toString()) : null;
        
        // Convert enum strings / 转换枚举字符串
        Customer.CustomerType customerType = null;
        if (customerTypeStr != null) {
            try {
                customerType = Customer.CustomerType.valueOf(customerTypeStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Invalid enum value, ignore / 无效枚举值，忽略
            }
        }
        
        Customer.CustomerStatus status = null;
        if (statusStr != null) {
            try {
                status = Customer.CustomerStatus.valueOf(statusStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Invalid enum value, ignore / 无效枚举值，忽略
            }
        }
        
        // If ID is provided, return specific customer / 如果提供了ID，返回特定客户
        if (id != null) {
            Optional<Customer> customer = getCustomerById(id);
            return customer.map(List::of).orElse(List.of());
        }
        
        // Use existing search method for complex queries / 使用现有搜索方法进行复杂查询
        if (name != null || email != null || customerType != null || status != null) {
            return searchCustomers(name, email, customerType, status);
        }
        
        // Handle individual field queries / 处理单个字段查询
        if (phone != null) {
            return getCustomersByPhone(phone);
        }
        
        // Return all if no specific criteria / 如果没有特定条件则返回全部
        return getAllCustomers();
    }
}
