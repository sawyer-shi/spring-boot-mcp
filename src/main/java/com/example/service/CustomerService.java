package com.example.service;

import com.example.entity.Customer;
import com.example.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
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
        
        // Update customer fields / 更新客户字段
        customer.setName(customerDetails.getName());
        customer.setEmail(customerDetails.getEmail());
        customer.setPhone(customerDetails.getPhone());
        customer.setAddress(customerDetails.getAddress());
        customer.setCustomerType(customerDetails.getCustomerType());
        customer.setStatus(customerDetails.getStatus());
        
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
}
