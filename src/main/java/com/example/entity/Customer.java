package com.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer Entity / 客户实体类
 * 
 * Represents a customer in the system with all necessary attributes.
 * 表示系统中的客户及其所有必要属性。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@Entity
@Table(name = "customers")
public class Customer {
    
    /**
     * Customer ID / 客户ID
     * Primary key, auto-generated / 主键，自动生成
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Customer Name / 客户姓名
     * Cannot be null or blank / 不能为空或空白
     */
    @NotBlank(message = "Customer name cannot be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    /**
     * Customer Email / 客户邮箱
     * Must be valid email format / 必须是有效的邮箱格式
     */
    @Email(message = "Email should be valid")
    @Column(name = "email", unique = true, length = 200)
    private String email;
    
    /**
     * Customer Phone / 客户电话
     */
    @Column(name = "phone", length = 20)
    private String phone;
    
    /**
     * Customer Address / 客户地址
     */
    @Column(name = "address", length = 500)
    private String address;
    
    /**
     * Customer Type / 客户类型
     * INDIVIDUAL, BUSINESS, VIP / 个人、企业、VIP
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type", nullable = false)
    private CustomerType customerType = CustomerType.INDIVIDUAL;
    
    /**
     * Customer Status / 客户状态
     * ACTIVE, INACTIVE, SUSPENDED / 有效、无效、暂停
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CustomerStatus status = CustomerStatus.ACTIVE;
    
    /**
     * Creation Time / 创建时间
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    /**
     * Last Update Time / 最后更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * Customer Orders / 客户订单
     * One-to-Many relationship with Order / 与订单的一对多关系
     */
    @JsonIgnore
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();
    
    /**
     * Customer Type Enum / 客户类型枚举
     */
    public enum CustomerType {
        INDIVIDUAL, // 个人
        BUSINESS,   // 企业
        VIP         // VIP
    }
    
    /**
     * Customer Status Enum / 客户状态枚举
     */
    public enum CustomerStatus {
        ACTIVE,    // 有效
        INACTIVE,  // 无效
        SUSPENDED  // 暂停
    }
    
    // Constructors / 构造函数
    public Customer() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public Customer(String name, String email, String phone, String address) {
        this();
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }
    
    // JPA Lifecycle Callbacks / JPA 生命周期回调
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters / 获取器和设置器
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
        this.updatedAt = LocalDateTime.now();
    }
    
    public CustomerType getCustomerType() {
        return customerType;
    }
    
    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
        this.updatedAt = LocalDateTime.now();
    }
    
    public CustomerStatus getStatus() {
        return status;
    }
    
    public void setStatus(CustomerStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public List<Order> getOrders() {
        return orders;
    }
    
    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }
    
    // Utility methods / 工具方法
    public void addOrder(Order order) {
        orders.add(order);
        order.setCustomer(this);
    }
    
    public void removeOrder(Order order) {
        orders.remove(order);
        order.setCustomer(null);
    }
    
    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", address='" + address + '\'' +
                ", customerType=" + customerType +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
