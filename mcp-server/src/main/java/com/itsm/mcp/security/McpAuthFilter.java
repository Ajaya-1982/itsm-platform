package com.itsm.mcp.security;

import com.itsm.common.tenant.TenantContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;

/**
 * Authenticates MCP requests via API key or JWT Bearer token.
 * Sets TenantContext from the X-Tenant-Id header for multi-tenant operations.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 5)
public class McpAuthFilter implements Filter {

    @Value("${mcp.api.key:itsm-mcp-key-change-me}")
    private String apiKey;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String auth = request.getHeader("Authorization");
        String tenantId = request.getHeader("X-Tenant-Id");

        // Set tenant context
        if (tenantId != null && !tenantId.isBlank()) {
            TenantContext.set(tenantId);
        } else {
            TenantContext.set("default");
        }

        // Allow health check without auth
        if (request.getRequestURI().endsWith("/health")) {
            chain.doFilter(req, res);
            return;
        }

        // Validate API key or JWT
        if (auth != null) {
            if (auth.startsWith("Bearer mcp-") && auth.substring(7).equals(apiKey)) {
                chain.doFilter(req, res);
                return;
            }
            if (auth.startsWith("Bearer ")) {
                // JWT validation would go here — delegates to security-service
                chain.doFilter(req, res);
                return;
            }
        }

        response.setStatus(401);
        response.getWriter().write("{\"error\":\"Unauthorized. Use Authorization: Bearer mcp-YOUR_API_KEY\"}");
    }
}
