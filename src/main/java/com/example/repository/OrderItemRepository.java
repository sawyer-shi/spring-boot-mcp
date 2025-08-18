package com.example.repository;

import com.example.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Order Item Repository Interface / 订单项目数据访问接口
 * 
 * Provides data access methods for OrderItem entity.
 * 为订单项目实体提供数据访问方法。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    /**
     * Find order items by order ID / 根据订单ID查找订单项目
     * 
     * @param orderId order ID / 订单ID
     * @return list of order items / 订单项目列表
     */
    List<OrderItem> findByOrderId(Long orderId);
    
    /**
     * Find order items by product ID / 根据商品ID查找订单项目
     * 
     * @param productId product ID / 商品ID
     * @return list of order items / 订单项目列表
     */
    List<OrderItem> findByProductId(Long productId);
    
    /**
     * Find order items by order ID and product ID / 根据订单ID和商品ID查找订单项目
     * 
     * @param orderId order ID / 订单ID
     * @param productId product ID / 商品ID
     * @return list of order items / 订单项目列表
     */
    List<OrderItem> findByOrderIdAndProductId(Long orderId, Long productId);
    
    /**
     * Get total quantity sold for a product / 获取商品的总销售数量
     * 
     * @param productId product ID / 商品ID
     * @return total quantity sold / 总销售数量
     */
    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi WHERE oi.product.id = :productId")
    Long getTotalQuantitySoldByProduct(@Param("productId") Long productId);
    
    /**
     * Get total revenue for a product / 获取商品的总收入
     * 
     * @param productId product ID / 商品ID
     * @return total revenue / 总收入
     */
    @Query("SELECT COALESCE(SUM(oi.subtotal), 0) FROM OrderItem oi WHERE oi.product.id = :productId")
    BigDecimal getTotalRevenueByProduct(@Param("productId") Long productId);
    
    /**
     * Find top selling products / 查找最畅销的商品
     * 
     * @param limit maximum number of results / 最大结果数量
     * @return list of order items / 订单项目列表
     */
    @Query("SELECT oi FROM OrderItem oi GROUP BY oi.product ORDER BY SUM(oi.quantity) DESC")
    List<OrderItem> findTopSellingProducts(@Param("limit") int limit);
    
    /**
     * Get product sales statistics / 获取商品销售统计
     * 
     * @return list of order items with sales data / 包含销售数据的订单项目列表
     */
    @Query("SELECT oi.product.id, oi.product.name, SUM(oi.quantity), SUM(oi.subtotal) " +
           "FROM OrderItem oi GROUP BY oi.product.id, oi.product.name")
    List<Object[]> getProductSalesStatistics();
    
    /**
     * Count order items by product / 根据商品统计订单项目数量
     * 
     * @param productId product ID / 商品ID
     * @return count of order items / 订单项目数量
     */
    long countByProductId(Long productId);
    
    /**
     * Find order items with subtotal greater than specified value / 查找小计大于指定值的订单项目
     * 
     * @param subtotal minimum subtotal / 最小小计
     * @return list of order items / 订单项目列表
     */
    List<OrderItem> findBySubtotalGreaterThan(BigDecimal subtotal);
}
