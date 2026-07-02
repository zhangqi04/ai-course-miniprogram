package com.aicourse.interceptor;

import com.aicourse.common.constant.UserContext;
import com.aicourse.common.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 鉴权拦截器
 * <p>
 * 1. 从 Header 中读取 "Authorization: Bearer {token}"
 * 2. 用 JwtUtil 解析出 userId
 * 3. 写入 UserContext（ThreadLocal），供 Controller/Service 使用
 * 4. 请求结束后 UserContext.clear()，防止内存泄漏
 * <p>
 * 白名单（无需 Token）：POST /api/user/login
 * 配置见 WebMvcConfig.addInterceptors
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        String authHeader = request.getHeader(AUTH_HEADER);

        // Header 不存在或格式错误 -> 401
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith(BEARER_PREFIX)) {
            writeUnauthorized(response, "请先登录");
            return false;
        }

        String token = authHeader.substring(BEARER_PREFIX.length());

        // 解析 token（无效/过期时 JwtUtil 内部抛 BusinessException，这里直接捕获）
        try {
            Long userId = jwtUtil.parseUserId(token);
            UserContext.setUserId(userId);
            return true;
        } catch (Exception e) {
            writeUnauthorized(response, e.getMessage());
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler, Exception ex) {
        // 请求结束必须清理 ThreadLocal，防止线程池复用导致数据串用
        UserContext.clear();
    }

    /**
     * 向前端写 401 响应（与 Result 格式保持一致）
     */
    private void writeUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK); // HTTP 200，由 code 字段区分
        response.setContentType(MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8");

        Map<String, Object> body = new HashMap<>();
        body.put("code", 401);
        body.put("message", StringUtils.hasText(message) ? message : "登录已过期，请重新登录");
        body.put("data", null);

        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
