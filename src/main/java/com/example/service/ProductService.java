package com.example.service;

import com.example.entity.Product;
import com.example.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Product Service / 商品服务类
 * 
 * Handles business logic for Product operations.
 * 处理商品操作的业务逻辑。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@Service
@Transactional
public class ProductService {
    
    private final ProductRepository productRepository;
    
    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    /**
     * Get all products / 获取所有商品
     * 
     * @return list of all products / 所有商品列表
     */
    @Cacheable(value = "products", key = "'all'")
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    /**
     * Get product by ID / 根据ID获取商品
     * 
     * @param id product ID / 商品ID
     * @return optional product / 可选商品
     */
    @Cacheable(value = "products", key = "#id")
    @Transactional(readOnly = true)
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }
    
    /**
     * Create new product / 创建新商品
     * 
     * @param product product to create / 要创建的商品
     * @return created product / 创建的商品
     * @throws IllegalArgumentException if product name already exists / 如果商品名称已存在
     */
    @CacheEvict(value = "products", allEntries = true)
    public Product createProduct(Product product) {
        if (productRepository.existsByName(product.getName())) {
            throw new IllegalArgumentException("Product with name '" + product.getName() + "' already exists");
        }
        
        return productRepository.save(product);
    }
    
    /**
     * Update existing product / 更新现有商品
     * 
     * @param id product ID / 商品ID
     * @param productDetails updated product details / 更新的商品详情
     * @return updated product / 更新的商品
     * @throws RuntimeException if product not found / 如果商品未找到
     */
    @CacheEvict(value = "products", key = "#id")
    public Product updateProduct(Long id, Product productDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        // Update product fields / 更新商品字段
        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setStockQuantity(productDetails.getStockQuantity());
        product.setCategory(productDetails.getCategory());
        product.setStatus(productDetails.getStatus());
        
        return productRepository.save(product);
    }
    
    /**
     * Delete product / 删除商品
     * 
     * @param id product ID / 商品ID
     * @throws RuntimeException if product not found / 如果商品未找到
     */
    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }
    
    /**
     * Search products by name / 根据名称搜索商品
     * 
     * @param name search keyword / 搜索关键字
     * @return list of matching products / 匹配的商品列表
     */
    @Transactional(readOnly = true)
    public List<Product> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }
    
    /**
     * Get products by category / 根据类别获取商品
     * 
     * @param category product category / 商品类别
     * @return list of products in category / 该类别的商品列表
     */
    @Cacheable(value = "products", key = "'category_' + #category")
    @Transactional(readOnly = true)
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }
    
    /**
     * Get products by status / 根据状态获取商品
     * 
     * @param status product status / 商品状态
     * @return list of products with status / 具有该状态的商品列表
     */
    @Transactional(readOnly = true)
    public List<Product> getProductsByStatus(Product.ProductStatus status) {
        return productRepository.findByStatus(status);
    }
    
    /**
     * Get products by price range / 根据价格范围获取商品
     * 
     * @param minPrice minimum price / 最低价格
     * @param maxPrice maximum price / 最高价格
     * @return list of products in price range / 价格范围内的商品列表
     */
    @Transactional(readOnly = true)
    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }
    
    /**
     * Get low stock products / 获取低库存商品
     * 
     * @param threshold stock threshold / 库存阈值
     * @return list of low stock products / 低库存商品列表
     */
    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts(Integer threshold) {
        return productRepository.findByStockQuantityLessThanEqual(threshold);
    }
    
    /**
     * Get all product categories / 获取所有商品类别
     * 
     * @return list of categories / 类别列表
     */
    @Cacheable(value = "categories")
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return productRepository.findAllCategories();
    }
    
    /**
     * Update product stock / 更新商品库存
     * 
     * @param id product ID / 商品ID
     * @param quantity new stock quantity / 新库存数量
     * @return updated product / 更新的商品
     * @throws RuntimeException if product not found / 如果商品未找到
     */
    @CacheEvict(value = "products", key = "#id")
    public Product updateProductStock(Long id, Integer quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        product.setStockQuantity(quantity);
        return productRepository.save(product);
    }
    
    /**
     * Check if product exists / 检查商品是否存在
     * 
     * @param id product ID / 商品ID
     * @return true if exists / 如果存在返回true
     */
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return productRepository.existsById(id);
    }
    
    /**
     * Get product count by status / 根据状态获取商品数量
     * 
     * @param status product status / 商品状态
     * @return count of products / 商品数量
     */
    @Transactional(readOnly = true)
    public long getProductCountByStatus(Product.ProductStatus status) {
        return productRepository.countByStatus(status);
    }
}
