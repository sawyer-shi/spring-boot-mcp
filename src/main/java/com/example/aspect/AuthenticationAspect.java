package com.example.aspect;

import com.example.annotation.RequireAuth;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Authentication Aspect / 鉴权切面
 * 
 * This aspect intercepts methods or classes annotated with @RequireAuth
 * and validates the API key before allowing access to the protected resources.
 * 
 * 此切面拦截带有@RequireAuth注解的方法或类，
 * 在允许访问受保护资源前验证API密钥。
 * 
 * Authentication Methods / 鉴权方式:
 * 1. Header: X-API-Key
 * 2. Query Parameter: apiKey
 * 3. Query Parameter: api_key
 * 
 * 1. 请求头: X-API-Key
 * 2. 查询参数: apiKey
 * 3. 查询参数: api_key
 * 
 * @author System
 * @since 1.0.0
 */
@Aspect
@Component
public class AuthenticationAspect {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationAspect.class);
    
    /**
     * Fixed API Key from configuration / 配置文件中的固定API密钥
     */
    @Value("${app.auth.api-key}")
    private String configuredApiKey;
    
    /**
     * Enable/Disable authentication / 启用/禁用鉴权
     */
    @Value("${app.auth.enabled:true}")
    private boolean authEnabled;
    
    /**
     * Around advice for methods with @RequireAuth annotation
     * 对带有@RequireAuth注解的方法的环绕通知
     */
    @Around("@annotation(requireAuth)")
    public Object authenticateMethod(ProceedingJoinPoint joinPoint, RequireAuth requireAuth) throws Throwable {
        return performAuthentication(joinPoint, requireAuth);
    }
    
    /**
     * Around advice for classes with @RequireAuth annotation
     * 对带有@RequireAuth注解的类的环绕通知
     */
    @Around("@within(requireAuth)")
    public Object authenticateClass(ProceedingJoinPoint joinPoint, RequireAuth requireAuth) throws Throwable {
        return performAuthentication(joinPoint, requireAuth);
    }
    
    /**
     * Perform authentication logic / 执行鉴权逻辑
     */
    private Object performAuthentication(ProceedingJoinPoint joinPoint, RequireAuth requireAuth) throws Throwable {
        // Skip authentication if disabled or explicitly skipped
        // 如果禁用鉴权或明确跳过则跳过鉴权
        if (!authEnabled || requireAuth.skip()) {
            logger.debug("Authentication skipped for method: {}", joinPoint.getSignature().getName());
            return joinPoint.proceed();
        }
        
        // Get current HTTP request / 获取当前HTTP请求
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            logger.warn("No HTTP request context found for authentication");
            return createAuthErrorResponse("No HTTP request context available");
        }
        
        HttpServletRequest request = attributes.getRequest();
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        logger.debug("Authenticating request for {}.{}", className, methodName);
        
        // Extract API key from request / 从请求中提取API密钥
        String providedApiKey = extractApiKey(request);
        
        if (providedApiKey == null || providedApiKey.trim().isEmpty()) {
            logger.warn("Authentication failed: No API key provided for {}.{}", className, methodName);
            return createAuthErrorResponse("API key is required. Please provide it via Authorization header or apiKey query parameter.");
        }
        
        // Validate API key / 验证API密钥
        if (!isValidApiKey(providedApiKey)) {
            logger.warn("Authentication failed: Invalid API key provided for {}.{}", className, methodName);
            return createAuthErrorResponse("Invalid API key provided.");
        }
        
        logger.info("Authentication successful for {}.{}", className, methodName);
        
        // Proceed with the original method / 继续执行原方法
        return joinPoint.proceed();
    }
    
    /**
     * Extract API key from HTTP request / 从HTTP请求中提取API密钥
     * 
     * Checks the following sources in order:
     * 按以下顺序检查来源:
     * 1. Authorization header (Bearer token format) / Authorization请求头（Bearer令牌格式）
     * 2. Authorization header (direct key format) / Authorization请求头（直接密钥格式）
     * 3. apiKey query parameter / apiKey查询参数
     * 4. api_key query parameter / api_key查询参数
     */
    private String extractApiKey(HttpServletRequest request) {
        // Check Authorization header first / 首先检查Authorization请求头
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && !authHeader.trim().isEmpty()) {
            String authValue = authHeader.trim();
            
            // Check for Bearer token format / 检查Bearer令牌格式
            if (authValue.toLowerCase().startsWith("bearer ")) {
                String token = authValue.substring(7).trim(); // Remove "Bearer " prefix
                if (!token.isEmpty()) {
                    logger.debug("API key found in Authorization header (Bearer format)");
                    return token;
                }
            }
            // Check for direct key format / 检查直接密钥格式
            else {
                logger.debug("API key found in Authorization header (direct format)");
                return authValue;
            }
        }
        
        // Fallback: Check query parameters / 备选方案：检查查询参数
        String apiKey = request.getParameter("apiKey");
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            logger.debug("API key found in apiKey query parameter");
            return apiKey.trim();
        }
        
        apiKey = request.getParameter("api_key");
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            logger.debug("API key found in api_key query parameter");
            return apiKey.trim();
        }
        
        logger.debug("No API key found in request");
        return null;
    }
    
    /**
     * Validate the provided API key / 验证提供的API密钥
     */
    private boolean isValidApiKey(String providedApiKey) {
        if (configuredApiKey == null || configuredApiKey.trim().isEmpty()) {
            logger.error("No API key configured in application.yml");
            return false;
        }
        
        return configuredApiKey.equals(providedApiKey);
    }
    
    /**
     * Create authentication error response / 创建鉴权错误响应
     */
    private ResponseEntity<Map<String, Object>> createAuthErrorResponse(String message) {
        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("error", "Authentication Failed");
        errorResponse.put("message", message);
        errorResponse.put("status", HttpStatus.UNAUTHORIZED.value());
        errorResponse.put("timestamp", java.time.Instant.now().toString());
        
        // Add usage instructions / 添加使用说明
        Map<String, Object> usage = new LinkedHashMap<>();
        usage.put("header_bearer", "Authorization: Bearer your-api-key");
        usage.put("header_direct", "Authorization: your-api-key");
        usage.put("query_param_1", "?apiKey=your-api-key");
        usage.put("query_param_2", "?api_key=your-api-key");
        errorResponse.put("usage", usage);
        
        logger.debug("Authentication error response: {}", errorResponse);
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header("Content-Type", "application/json; charset=utf-8")
                .body(errorResponse);
    }
}
