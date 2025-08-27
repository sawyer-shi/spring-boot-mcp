package com.example.controller;

import com.example.annotation.RequireAuth;
import com.example.entity.Product;
import com.example.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Product Controller / 商品控制器
 * 
 * Handles HTTP requests for Product operations.
 * 处理商品操作的HTTP请求。
 * 
 * Provides 3 endpoints: Query, Create, Update
 * 提供3个端点：查询、创建、更新
 * 
 * @RequireAuth Applied to secure all product operations
 * @RequireAuth 应用于保护所有商品操作
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@RequireAuth("Product Management Access")
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {
    
    private final ProductService productService;
    
    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    
    /**
     * 1. Product Query API / 商品查询接口
     * 
     * Get all products or search by various criteria
     * 获取所有商品或根据各种条件搜索
     * 
     * @param id product ID (optional) / 商品ID（可选）
     * @param name search by name (optional) / 按名称搜索（可选）
     * @param category filter by category (optional) / 按类别筛选（可选）
     * @param status filter by status (optional) / 按状态筛选（可选）
     * @param minPrice minimum price filter (optional) / 最低价格筛选（可选）
     * @param maxPrice maximum price filter (optional) / 最高价格筛选（可选）
     * @return list of products / 商品列表
     */
    @GetMapping
    public ResponseEntity<List<Product>> queryProducts(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Product.ProductStatus status,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        
        try {
            List<Product> products;
            
            if (id != null) {
                // Query by ID / 根据ID查询
                Optional<Product> product = productService.getProductById(id);
                products = product.map(List::of).orElse(List.of());
            } else if (name != null) {
                // Search by name / 根据名称搜索
                products = productService.searchProductsByName(name);
            } else if (category != null) {
                // Filter by category / 根据类别筛选
                products = productService.getProductsByCategory(category);
            } else if (status != null) {
                // Filter by status / 根据状态筛选
                products = productService.getProductsByStatus(status);
            } else if (minPrice != null && maxPrice != null) {
                // Filter by price range / 根据价格范围筛选
                products = productService.getProductsByPriceRange(minPrice, maxPrice);
            } else {
                // Get all products / 获取所有商品
                products = productService.getAllProducts();
            }
            
            return ResponseEntity.ok(products);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get product by ID / 根据ID获取商品
     * 
     * @param id product ID / 商品ID
     * @return product or 404 if not found / 商品或404未找到
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        try {
            Optional<Product> product = productService.getProductById(id);
            return product.map(ResponseEntity::ok)
                          .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 2. Product Create API / 商品创建接口
     * 
     * Create a new product
     * 创建新商品
     * 
     * @param product product data to create / 要创建的商品数据
     * @return created product / 创建的商品
     */
    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        try {
            Product createdProduct = productService.createProduct(product);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 3. Product Update API / 商品更新接口
     * 
     * Update an existing product
     * 更新现有商品
     * 
     * @param id product ID / 商品ID
     * @param productDetails updated product data / 更新的商品数据
     * @return updated product / 更新的商品
     */
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, 
                                               @Valid @RequestBody Product productDetails) {
        try {
            Product updatedProduct = productService.updateProduct(id, productDetails);
            return ResponseEntity.ok(updatedProduct);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Update product stock / 更新商品库存
     * 
     * @param id product ID / 商品ID
     * @param stockQuantity new stock quantity / 新库存数量
     * @return updated product / 更新的商品
     */
    @PatchMapping("/{id}/stock")
    public ResponseEntity<Product> updateProductStock(@PathVariable Long id, 
                                                    @RequestParam Integer stockQuantity) {
        try {
            Product updatedProduct = productService.updateProductStock(id, stockQuantity);
            return ResponseEntity.ok(updatedProduct);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get all product categories / 获取所有商品类别
     * 
     * @return list of categories / 类别列表
     */
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        try {
            List<String> categories = productService.getAllCategories();
            return ResponseEntity.ok(categories);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get low stock products / 获取低库存商品
     * 
     * @param threshold stock threshold (default 10) / 库存阈值（默认10）
     * @return list of low stock products / 低库存商品列表
     */
    @GetMapping("/low-stock")
    public ResponseEntity<List<Product>> getLowStockProducts(@RequestParam(defaultValue = "10") Integer threshold) {
        try {
            List<Product> products = productService.getLowStockProducts(threshold);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Delete product / 删除商品
     * 
     * @param id product ID / 商品ID
     * @return success response / 成功响应
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
