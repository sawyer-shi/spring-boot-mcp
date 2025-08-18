package com.example.repository;

import com.example.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Product Repository Interface / 商品数据访问接口
 * 
 * Provides data access methods for Product entity.
 * 为商品实体提供数据访问方法。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    /**
     * Find products by name containing keyword (case insensitive) / 根据名称关键字查找商品（不区分大小写）
     * 
     * @param name keyword to search / 搜索关键字
     * @return list of products / 商品列表
     */
    List<Product> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find products by category / 根据类别查找商品
     * 
     * @param category product category / 商品类别
     * @return list of products / 商品列表
     */
    List<Product> findByCategory(String category);
    
    /**
     * Find products by status / 根据状态查找商品
     * 
     * @param status product status / 商品状态
     * @return list of products / 商品列表
     */
    List<Product> findByStatus(Product.ProductStatus status);
    
    /**
     * Find products by price range / 根据价格范围查找商品
     * 
     * @param minPrice minimum price / 最低价格
     * @param maxPrice maximum price / 最高价格
     * @return list of products / 商品列表
     */
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    /**
     * Find products with stock quantity greater than specified value / 查找库存数量大于指定值的商品
     * 
     * @param stockQuantity minimum stock quantity / 最小库存数量
     * @return list of products / 商品列表
     */
    List<Product> findByStockQuantityGreaterThan(Integer stockQuantity);
    
    /**
     * Find products with low stock (stock quantity less than or equal to specified value) / 查找低库存商品
     * 
     * @param stockQuantity maximum stock quantity for low stock / 低库存的最大数量
     * @return list of products / 商品列表
     */
    List<Product> findByStockQuantityLessThanEqual(Integer stockQuantity);
    
    /**
     * Find active products by category / 根据类别查找有效商品
     * 
     * @param category product category / 商品类别
     * @return list of active products / 有效商品列表
     */
    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.status = 'ACTIVE'")
    List<Product> findActiveByCategoryProducts(@Param("category") String category);
    
    /**
     * Get all distinct categories / 获取所有不同的类别
     * 
     * @return list of categories / 类别列表
     */
    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.category IS NOT NULL ORDER BY p.category")
    List<String> findAllCategories();
    
    /**
     * Count products by status / 根据状态统计商品数量
     * 
     * @param status product status / 商品状态
     * @return count of products / 商品数量
     */
    long countByStatus(Product.ProductStatus status);
    
    /**
     * Find products by name and category / 根据名称和类别查找商品
     * 
     * @param name product name keyword / 商品名称关键字
     * @param category product category / 商品类别
     * @return list of products / 商品列表
     */
    List<Product> findByNameContainingIgnoreCaseAndCategory(String name, String category);
    
    /**
     * Check if product exists by name / 根据名称检查商品是否存在
     * 
     * @param name product name / 商品名称
     * @return true if exists / 如果存在返回true
     */
    boolean existsByName(String name);
    
    /**
     * Find product by name (exact match) / 根据名称查找商品（精确匹配）
     * 
     * @param name product name / 商品名称
     * @return optional product / 可选商品
     */
    Optional<Product> findByName(String name);
}
