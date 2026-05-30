package com.oj_system.security;

import com.oj_system.common.Util.JwtUtil;
import com.oj_system.common.Util.RedisUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

/**
 * JWT 认证过滤器
 * 拦截请求，验证 JWT Token，并将用户信息存入 SecurityContext
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final UserDetailsServiceImpl userDetailsService;
    private final RedisUtil redisUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String jwt = getJwtFromRequest(request);

        if (StringUtils.hasText(jwt)) {
            try {
                // 检查 Token 是否在黑名单中
                if (redisUtil.get("blacklist:" + jwt) != null) {
                    log.warn("Token 已在黑名单中，拒绝访问");
                    filterChain.doFilter(request, response);
                    return;
                }
                // 解析 Token
                Map<String, Object> claims = JwtUtil.parseToken(jwt);
                Long userId = Long.valueOf(claims.get("id").toString());
                
                // 加载用户详情（包含权限信息）
                CustomUserDetails userDetails = userDetailsService.loadUserById(userId);
                
                // 创建认证对象，将用户信息和权限封装起来，存入安全上下文
                UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(userDetails,//参数1：用户主体（Principal）
                             null, // 参数2：凭证（Credentials）
                            userDetails.getAuthorities());// 参数3：权限列表（Authorities
                // 设置认证详情,提取请求的元数据（IP、Session ID 等），用于审计和日志
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                // 将认证信息存入 SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                log.debug("用户 {} 认证成功", userId);
            } catch (Exception e) {
                log.error("JWT 认证失败: {}", e.getMessage());
            }
        }
        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头中提取 JWT Token
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
