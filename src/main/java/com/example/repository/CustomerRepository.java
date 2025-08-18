package com.example.repository;

import com.example.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Customer Repository Interface / 客户数据访问接口
 * 
 * Provides data access methods for Customer entity.
 * 为客户实体提供数据访问方法。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    /**
     * Find customer by email / 根据邮箱查找客户
     * 
     * @param email customer email / 客户邮箱
     * @return optional customer / 可选客户
     */
    Optional<Customer> findByEmail(String email);
    
    /**
     * Find customers by name containing keyword (case insensitive) / 根据姓名关键字查找客户（不区分大小写）
     * 
     * @param name keyword to search / 搜索关键字
     * @return list of customers / 客户列表
     */
    List<Customer> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find customers by phone / 根据电话查找客户
     * 
     * @param phone customer phone / 客户电话
     * @return list of customers / 客户列表
     */
    List<Customer> findByPhone(String phone);
    
    /**
     * Find customers by customer type / 根据客户类型查找客户
     * 
     * @param customerType customer type / 客户类型
     * @return list of customers / 客户列表
     */
    List<Customer> findByCustomerType(Customer.CustomerType customerType);
    
    /**
     * Find customers by status / 根据状态查找客户
     * 
     * @param status customer status / 客户状态
     * @return list of customers / 客户列表
     */
    List<Customer> findByStatus(Customer.CustomerStatus status);
    
    /**
     * Find customers created after specified date / 查找指定日期后创建的客户
     * 
     * @param date creation date / 创建日期
     * @return list of customers / 客户列表
     */
    List<Customer> findByCreatedAtAfter(LocalDateTime date);
    
    /**
     * Find customers created between dates / 查找在指定日期范围内创建的客户
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return list of customers / 客户列表
     */
    List<Customer> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find active customers with orders / 查找有订单的有效客户
     * 
     * @return list of customers / 客户列表
     */
    @Query("SELECT DISTINCT c FROM Customer c JOIN c.orders o WHERE c.status = 'ACTIVE'")
    List<Customer> findActiveCustomersWithOrders();
    
    /**
     * Find VIP customers / 查找VIP客户
     * 
     * @return list of VIP customers / VIP客户列表
     */
    @Query("SELECT c FROM Customer c WHERE c.customerType = 'VIP' AND c.status = 'ACTIVE'")
    List<Customer> findVipCustomers();
    
    /**
     * Count customers by type / 根据类型统计客户数量
     * 
     * @param customerType customer type / 客户类型
     * @return count of customers / 客户数量
     */
    long countByCustomerType(Customer.CustomerType customerType);
    
    /**
     * Count customers by status / 根据状态统计客户数量
     * 
     * @param status customer status / 客户状态
     * @return count of customers / 客户数量
     */
    long countByStatus(Customer.CustomerStatus status);
    
    /**
     * Find customers by address containing keyword / 根据地址关键字查找客户
     * 
     * @param address address keyword / 地址关键字
     * @return list of customers / 客户列表
     */
    List<Customer> findByAddressContainingIgnoreCase(String address);
    
    /**
     * Check if customer exists by email / 根据邮箱检查客户是否存在
     * 
     * @param email customer email / 客户邮箱
     * @return true if exists / 如果存在返回true
     */
    boolean existsByEmail(String email);
    
    /**
     * Find customers with most recent activity / 查找最近活跃的客户
     * 
     * @param limit maximum number of results / 最大结果数量
     * @return list of customers / 客户列表
     */
    @Query("SELECT c FROM Customer c ORDER BY c.updatedAt DESC")
    List<Customer> findRecentlyUpdatedCustomers(@Param("limit") int limit);
    
    /**
     * Search customers by multiple criteria / 根据多个条件搜索客户
     * 
     * @param name name keyword / 姓名关键字
     * @param email email keyword / 邮箱关键字
     * @param customerType customer type / 客户类型
     * @param status customer status / 客户状态
     * @return list of customers / 客户列表
     */
    @Query("SELECT c FROM Customer c WHERE " +
           "(:name IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:email IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
           "(:customerType IS NULL OR c.customerType = :customerType) AND " +
           "(:status IS NULL OR c.status = :status)")
    List<Customer> searchCustomers(@Param("name") String name,
                                  @Param("email") String email,
                                  @Param("customerType") Customer.CustomerType customerType,
                                  @Param("status") Customer.CustomerStatus status);
}
