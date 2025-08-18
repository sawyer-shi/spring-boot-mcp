package com.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order Entity / 订单实体类
 * 
 * Represents an order in the system with all necessary attributes.
 * 表示系统中的订单及其所有必要属性。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@Entity
@Table(name = "orders")
public class Order {
    
    /**
     * Order ID / 订单ID
     * Primary key, auto-generated / 主键，自动生成
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Order Number / 订单编号
     * Unique identifier for the order / 订单的唯一标识符
     */
    @Column(name = "order_number", unique = true, nullable = false, length = 50)
    private String orderNumber;
    
    /**
     * Customer / 客户
     * Many-to-One relationship with Customer / 与客户的多对一关系
     */
    @JsonIgnore
    @NotNull(message = "Customer cannot be null")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    /**
     * Order Items / 订单项目
     * One-to-Many relationship with OrderItem / 与订单项目的一对多关系
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();
    
    /**
     * Total Amount / 总金额
     * Calculated from order items / 从订单项目计算得出
     */
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;
    
    /**
     * Order Status / 订单状态
     * PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED / 待处理、已确认、处理中、已发货、已交付、已取消
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status = OrderStatus.PENDING;
    
    /**
     * Payment Status / 支付状态
     * PENDING, PAID, FAILED, REFUNDED / 待支付、已支付、支付失败、已退款
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    
    /**
     * Order Date / 订单日期
     */
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;
    
    /**
     * Shipping Address / 收货地址
     */
    @Column(name = "shipping_address", length = 500)
    private String shippingAddress;
    
    /**
     * Notes / 备注
     */
    @Column(name = "notes", length = 1000)
    private String notes;
    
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
     * Order Status Enum / 订单状态枚举
     */
    public enum OrderStatus {
        PENDING,     // 待处理
        CONFIRMED,   // 已确认
        PROCESSING,  // 处理中
        SHIPPED,     // 已发货
        DELIVERED,   // 已交付
        CANCELLED    // 已取消
    }
    
    /**
     * Payment Status Enum / 支付状态枚举
     */
    public enum PaymentStatus {
        PENDING,  // 待支付
        PAID,     // 已支付
        FAILED,   // 支付失败
        REFUNDED  // 已退款
    }
    
    // Constructors / 构造函数
    public Order() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.orderDate = LocalDateTime.now();
        this.orderNumber = generateOrderNumber();
    }
    
    public Order(Customer customer, String shippingAddress) {
        this();
        this.customer = customer;
        this.shippingAddress = shippingAddress;
    }
    
    // JPA Lifecycle Callbacks / JPA 生命周期回调
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        calculateTotalAmount();
    }
    
    @PrePersist
    public void prePersist() {
        if (this.orderNumber == null) {
            this.orderNumber = generateOrderNumber();
        }
        calculateTotalAmount();
    }
    
    /**
     * Generate unique order number / 生成唯一订单编号
     */
    private String generateOrderNumber() {
        return "ORD" + System.currentTimeMillis() + "_" + Math.abs(this.hashCode());
    }
    
    /**
     * Calculate total amount from order items / 从订单项目计算总金额
     */
    public void calculateTotalAmount() {
        this.totalAmount = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    // Getters and Setters / 获取器和设置器
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getOrderNumber() {
        return orderNumber;
    }
    
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
    
    public Customer getCustomer() {
        return customer;
    }
    
    public void setCustomer(Customer customer) {
        this.customer = customer;
        this.updatedAt = LocalDateTime.now();
    }
    
    public List<OrderItem> getOrderItems() {
        return orderItems;
    }
    
    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
        calculateTotalAmount();
        this.updatedAt = LocalDateTime.now();
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public OrderStatus getStatus() {
        return status;
    }
    
    public void setStatus(OrderStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    
    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }
    
    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
        this.updatedAt = LocalDateTime.now();
    }
    
    public LocalDateTime getOrderDate() {
        return orderDate;
    }
    
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
    
    public String getShippingAddress() {
        return shippingAddress;
    }
    
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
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
    
    // Utility methods / 工具方法
    public void addOrderItem(OrderItem orderItem) {
        orderItems.add(orderItem);
        orderItem.setOrder(this);
        calculateTotalAmount();
    }
    
    public void removeOrderItem(OrderItem orderItem) {
        orderItems.remove(orderItem);
        orderItem.setOrder(null);
        calculateTotalAmount();
    }
    
    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", orderNumber='" + orderNumber + '\'' +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                ", paymentStatus=" + paymentStatus +
                ", orderDate=" + orderDate +
                ", shippingAddress='" + shippingAddress + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
