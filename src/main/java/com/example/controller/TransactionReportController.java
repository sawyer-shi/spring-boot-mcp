package com.example.controller;

import com.example.annotation.RequireAuth;
import com.example.dto.TransactionReportDto;
import com.example.service.TransactionReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Transaction Report Controller / 交易统计报表控制器
 * 
 * Handles HTTP requests for Transaction Report operations.
 * 处理交易统计报表操作的HTTP请求。
 * 
 * Provides 1 endpoint: Transaction Statistics Report Query
 * 提供1个端点：交易统计报表查询
 * 
 * @RequireAuth Applied to secure all report operations
 * @RequireAuth 应用于保护所有报表操作
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@RequireAuth("Report Access")
@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class TransactionReportController {
    
    private final TransactionReportService transactionReportService;
    
    @Autowired
    public TransactionReportController(TransactionReportService transactionReportService) {
        this.transactionReportService = transactionReportService;
    }
    
    /**
     * 10. Transaction Statistics Report Query API / 交易统计报表查询接口
     * 
     * Get comprehensive transaction report with wide table query
     * 获取综合交易报表，使用宽表查询
     * 
     * This endpoint provides a wide table query that joins Product, Customer, and Order data
     * 此端点提供宽表查询，连接商品、客户和订单数据
     * 
     * @param startDate start date for report (ISO format) / 报表开始日期（ISO格式）
     * @param endDate end date for report (ISO format) / 报表结束日期（ISO格式）
     * @return comprehensive transaction report / 综合交易报表
     */
    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionReportDto>> getTransactionReport(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        try {
            LocalDateTime start = LocalDateTime.parse(startDate);
            LocalDateTime end = LocalDateTime.parse(endDate);
            
            List<TransactionReportDto> report = transactionReportService.getTransactionReport(start, end);
            return ResponseEntity.ok(report);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Get sales summary by category / 根据类别获取销售汇总
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return category sales summary / 类别销售汇总
     */
    @GetMapping("/sales-by-category")
    public ResponseEntity<List<Object[]>> getSalesByCategory(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        try {
            LocalDateTime start = LocalDateTime.parse(startDate);
            LocalDateTime end = LocalDateTime.parse(endDate);
            
            List<Object[]> report = transactionReportService.getSalesByCategory(start, end);
            return ResponseEntity.ok(report);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Get customer sales summary / 获取客户销售汇总
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return customer sales summary / 客户销售汇总
     */
    @GetMapping("/sales-by-customer")
    public ResponseEntity<List<Object[]>> getSalesByCustomer(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        try {
            LocalDateTime start = LocalDateTime.parse(startDate);
            LocalDateTime end = LocalDateTime.parse(endDate);
            
            List<Object[]> report = transactionReportService.getSalesByCustomer(start, end);
            return ResponseEntity.ok(report);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Get top selling products / 获取最畅销商品
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @param limit maximum number of results (default 10) / 最大结果数量（默认10）
     * @return top selling products / 最畅销商品
     */
    @GetMapping("/top-products")
    public ResponseEntity<List<Object[]>> getTopSellingProducts(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(defaultValue = "10") int limit) {
        
        try {
            LocalDateTime start = LocalDateTime.parse(startDate);
            LocalDateTime end = LocalDateTime.parse(endDate);
            
            List<Object[]> report = transactionReportService.getTopSellingProducts(start, end, limit);
            return ResponseEntity.ok(report);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Get monthly sales trend / 获取月度销售趋势
     * 
     * @param year year / 年份
     * @return monthly sales data / 月度销售数据
     */
    @GetMapping("/monthly-trend")
    public ResponseEntity<List<Object[]>> getMonthlySalesTrend(@RequestParam int year) {
        
        try {
            List<Object[]> report = transactionReportService.getMonthlySalesTrend(year);
            return ResponseEntity.ok(report);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Get order status distribution / 获取订单状态分布
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return order status distribution / 订单状态分布
     */
    @GetMapping("/order-status-distribution")
    public ResponseEntity<List<Object[]>> getOrderStatusDistribution(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        try {
            LocalDateTime start = LocalDateTime.parse(startDate);
            LocalDateTime end = LocalDateTime.parse(endDate);
            
            List<Object[]> report = transactionReportService.getOrderStatusDistribution(start, end);
            return ResponseEntity.ok(report);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Get payment status distribution / 获取支付状态分布
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return payment status distribution / 支付状态分布
     */
    @GetMapping("/payment-status-distribution")
    public ResponseEntity<List<Object[]>> getPaymentStatusDistribution(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        try {
            LocalDateTime start = LocalDateTime.parse(startDate);
            LocalDateTime end = LocalDateTime.parse(endDate);
            
            List<Object[]> report = transactionReportService.getPaymentStatusDistribution(start, end);
            return ResponseEntity.ok(report);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
