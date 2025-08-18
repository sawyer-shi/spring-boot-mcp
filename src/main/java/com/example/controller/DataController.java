package com.example.controller;

import com.example.config.DataInitializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Data Controller / 数据控制器
 * 
 * Provides manual data initialization endpoint.
 * 提供手动数据初始化端点。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/data")
@CrossOrigin(origins = "*")
public class DataController {
    
    private final DataInitializer dataInitializer;
    
    @Autowired
    public DataController(DataInitializer dataInitializer) {
        this.dataInitializer = dataInitializer;
    }
    
    /**
     * Manual data initialization / 手动数据初始化
     * 
     * @return success message / 成功消息
     */
    @PostMapping("/initialize")
    public ResponseEntity<String> initializeData() {
        try {
            dataInitializer.run();
            return ResponseEntity.ok("Data initialization completed successfully!");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Data initialization failed: " + e.getMessage());
        }
    }
    
    /**
     * Check data status / 检查数据状态
     * 
     * @return data status / 数据状态
     */
    @GetMapping("/status")
    public ResponseEntity<String> getDataStatus() {
        // This endpoint can be used to check if data exists
        // 此端点可用于检查数据是否存在
        return ResponseEntity.ok("Data status check endpoint is available. " +
                "Use /api/products, /api/customers, /api/orders to check actual data.");
    }
}
