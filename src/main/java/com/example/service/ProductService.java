package com.example.service;

import com.example.entity.Product;
import com.example.entity.Product.ProductStatus;
import com.example.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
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
        
        // Update product fields (only non-null values) / 更新商品字段（仅非空值）
        if (productDetails.getName() != null) {
            product.setName(productDetails.getName());
        }
        if (productDetails.getDescription() != null) {
            product.setDescription(productDetails.getDescription());
        }
        if (productDetails.getPrice() != null) {
            product.setPrice(productDetails.getPrice());
        }
        if (productDetails.getStockQuantity() != null) {
            product.setStockQuantity(productDetails.getStockQuantity());
        }
        if (productDetails.getCategory() != null) {
            product.setCategory(productDetails.getCategory());
        }
        if (productDetails.getStatus() != null) {
            product.setStatus(productDetails.getStatus());
        }
        
        return productRepository.save(product);
    }
    
    /**
     * Update product fields from parameters map / 从参数映射更新商品字段
     * 
     * @param id product ID / 商品ID
     * @param fields map of fields to update / 要更新的字段映射
     * @return updated product / 更新的商品
     * @throws RuntimeException if product not found / 如果商品未找到
     */
    @CacheEvict(value = "products", key = "#id")
    public Product updateProductFields(Long id, Map<String, Object> fields) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        // Update only provided fields / 只更新提供的字段
        if (fields.get("name") != null) {
            product.setName((String) fields.get("name"));
        }
        if (fields.get("description") != null) {
            product.setDescription((String) fields.get("description"));
        }
        if (fields.get("price") != null) {
            try {
                product.setPrice(new java.math.BigDecimal((String) fields.get("price")));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid price format: " + fields.get("price"));
            }
        }
        if (fields.get("stockQuantity") != null) {
            try {
                product.setStockQuantity(Integer.valueOf((String) fields.get("stockQuantity")));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid stock quantity format: " + fields.get("stockQuantity"));
            }
        }
        if (fields.get("category") != null) {
            product.setCategory((String) fields.get("category"));
        }
        if (fields.get("status") != null) {
            try {
                product.setStatus(ProductStatus.valueOf(((String) fields.get("status")).toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid status. Valid values: ACTIVE, INACTIVE, DISCONTINUED");
            }
        }
        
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
    
    /**
     * Query products with dynamic parameters / 使用动态参数查询商品
     * 
     * @param queryParams map of query parameters / 查询参数映射
     * @return list of products matching criteria / 符合条件的商品列表
     */
    @Transactional(readOnly = true)
    public List<Product> queryProducts(Map<String, Object> queryParams) {
        if (queryParams == null || queryParams.isEmpty()) {
            return getAllProducts();
        }
        
        // Extract parameters / 提取参数
        Long id = queryParams.get("id") != null ? Long.valueOf(queryParams.get("id").toString()) : null;
        String name = (String) queryParams.get("name");
        String description = (String) queryParams.get("description");
        String category = (String) queryParams.get("category");
        String statusStr = (String) queryParams.get("status");
        String priceStr = (String) queryParams.get("price");
        String minPriceStr = (String) queryParams.get("minPrice");
        String maxPriceStr = (String) queryParams.get("maxPrice");
        String stockQuantityStr = (String) queryParams.get("stockQuantity");
        String maxStockStr = (String) queryParams.get("maxStock");
        
        // Convert enum strings / 转换枚举字符串
        Product.ProductStatus status = null;
        if (statusStr != null) {
            try {
                status = Product.ProductStatus.valueOf(statusStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Invalid enum value, ignore / 无效枚举值，忽略
            }
        }
        
        // If ID is provided, return specific product / 如果提供了ID，返回特定商品
        if (id != null) {
            Optional<Product> product = getProductById(id);
            return product.map(List::of).orElse(List.of());
        }
        
        // Handle price range queries / 处理价格范围查询
        if (minPriceStr != null && maxPriceStr != null) {
            try {
                BigDecimal minPrice = new BigDecimal(minPriceStr);
                BigDecimal maxPrice = new BigDecimal(maxPriceStr);
                return getProductsByPriceRange(minPrice, maxPrice);
            } catch (NumberFormatException e) {
                // Invalid price format, ignore / 无效价格格式，忽略
            }
        }
        
        // Handle low stock query / 处理低库存查询
        if (maxStockStr != null) {
            try {
                Integer maxStock = Integer.valueOf(maxStockStr);
                return getLowStockProducts(maxStock);
            } catch (NumberFormatException e) {
                // Invalid stock format, ignore / 无效库存格式，忽略
            }
        }
        
        // Handle individual field queries / 处理单个字段查询
        if (name != null) {
            return searchProductsByName(name);
        }
        
        if (category != null) {
            return getProductsByCategory(category);
        }
        
        if (status != null) {
            return getProductsByStatus(status);
        }
        
        // Return all if no specific criteria / 如果没有特定条件则返回全部
        return getAllProducts();
    }
}
