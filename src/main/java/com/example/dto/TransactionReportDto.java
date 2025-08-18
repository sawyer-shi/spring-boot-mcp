package com.example.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction Report Data Transfer Object / 交易报表数据传输对象
 * 
 * Wide table DTO containing combined data from Product, Customer, and Order entities.
 * 宽表DTO，包含商品、客户和订单实体的组合数据。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
public class TransactionReportDto {
    
    // Order information / 订单信息
    private Long orderId;
    private String orderNumber;
    private LocalDateTime orderDate;
    private BigDecimal orderTotalAmount;
    private String orderStatus;
    private String paymentStatus;
    
    // Customer information / 客户信息
    private Long customerId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String customerType;
    private String customerStatus;
    
    // Product information / 商品信息
    private Long productId;
    private String productName;
    private String productCategory;
    private BigDecimal productPrice;
    
    // Order item information / 订单项目信息
    private Integer orderQuantity;
    private BigDecimal orderUnitPrice;
    private BigDecimal orderItemSubtotal;
    
    // Constructors / 构造函数
    public TransactionReportDto() {
    }
    
    public TransactionReportDto(Long orderId, String orderNumber, LocalDateTime orderDate, 
                               BigDecimal orderTotalAmount, String orderStatus, String paymentStatus,
                               Long customerId, String customerName, String customerEmail, 
                               String customerPhone, String customerType, String customerStatus,
                               Long productId, String productName, String productCategory, 
                               BigDecimal productPrice, Integer orderQuantity, 
                               BigDecimal orderUnitPrice, BigDecimal orderItemSubtotal) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.orderDate = orderDate;
        this.orderTotalAmount = orderTotalAmount;
        this.orderStatus = orderStatus;
        this.paymentStatus = paymentStatus;
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.customerType = customerType;
        this.customerStatus = customerStatus;
        this.productId = productId;
        this.productName = productName;
        this.productCategory = productCategory;
        this.productPrice = productPrice;
        this.orderQuantity = orderQuantity;
        this.orderUnitPrice = orderUnitPrice;
        this.orderItemSubtotal = orderItemSubtotal;
    }
    
    // Getters and Setters / 获取器和设置器
    public Long getOrderId() {
        return orderId;
    }
    
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
    
    public String getOrderNumber() {
        return orderNumber;
    }
    
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
    
    public LocalDateTime getOrderDate() {
        return orderDate;
    }
    
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
    
    public BigDecimal getOrderTotalAmount() {
        return orderTotalAmount;
    }
    
    public void setOrderTotalAmount(BigDecimal orderTotalAmount) {
        this.orderTotalAmount = orderTotalAmount;
    }
    
    public String getOrderStatus() {
        return orderStatus;
    }
    
    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }
    
    public String getPaymentStatus() {
        return paymentStatus;
    }
    
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    
    public Long getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public String getCustomerEmail() {
        return customerEmail;
    }
    
    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }
    
    public String getCustomerPhone() {
        return customerPhone;
    }
    
    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }
    
    public String getCustomerType() {
        return customerType;
    }
    
    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }
    
    public String getCustomerStatus() {
        return customerStatus;
    }
    
    public void setCustomerStatus(String customerStatus) {
        this.customerStatus = customerStatus;
    }
    
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public String getProductCategory() {
        return productCategory;
    }
    
    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }
    
    public BigDecimal getProductPrice() {
        return productPrice;
    }
    
    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
    }
    
    public Integer getOrderQuantity() {
        return orderQuantity;
    }
    
    public void setOrderQuantity(Integer orderQuantity) {
        this.orderQuantity = orderQuantity;
    }
    
    public BigDecimal getOrderUnitPrice() {
        return orderUnitPrice;
    }
    
    public void setOrderUnitPrice(BigDecimal orderUnitPrice) {
        this.orderUnitPrice = orderUnitPrice;
    }
    
    public BigDecimal getOrderItemSubtotal() {
        return orderItemSubtotal;
    }
    
    public void setOrderItemSubtotal(BigDecimal orderItemSubtotal) {
        this.orderItemSubtotal = orderItemSubtotal;
    }
    
    @Override
    public String toString() {
        return "TransactionReportDto{" +
                "orderId=" + orderId +
                ", orderNumber='" + orderNumber + '\'' +
                ", orderDate=" + orderDate +
                ", orderTotalAmount=" + orderTotalAmount +
                ", orderStatus='" + orderStatus + '\'' +
                ", paymentStatus='" + paymentStatus + '\'' +
                ", customerId=" + customerId +
                ", customerName='" + customerName + '\'' +
                ", customerEmail='" + customerEmail + '\'' +
                ", customerPhone='" + customerPhone + '\'' +
                ", customerType='" + customerType + '\'' +
                ", customerStatus='" + customerStatus + '\'' +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", productCategory='" + productCategory + '\'' +
                ", productPrice=" + productPrice +
                ", orderQuantity=" + orderQuantity +
                ", orderUnitPrice=" + orderUnitPrice +
                ", orderItemSubtotal=" + orderItemSubtotal +
                '}';
    }
}
