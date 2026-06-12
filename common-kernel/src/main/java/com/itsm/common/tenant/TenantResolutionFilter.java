package com.itsm.common.tenant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * The first filter in the chain — resolves the tenant identifier from
 * the incoming request and installs it into {@link TenantContext}.
 * <p>
 * Resolution order (configurable via {@code tenant.resolution.order}):
 * </p>
 * <ol>
 *   <li><b>Subdomain</b> — {@code acme-corp.platform.com → "acme-corp"}</li>
 *   <li><b>JWT claim</b> — {@code { "tenant_id": "acme-corp" }}</li>
 *   <li><b>HTTP header</b> — {@code X-Tenant-Id: acme-corp}</li>
 *   <li><b>Path parameter</b> — only for admin endpoints</li>
 *   <li><b>Default</b> — configurable fallback tenant</li>
 * </ol>
 * <p>
 * The tenant context is <em>always</em> cleared in a {@code finally}
 * block to prevent cross-tenant data leakage between requests.
 * </p>
 */
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class TenantResolutionFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TenantResolutionFilter.class);

    private static final String TENANT_HEADER = "X-Tenant-Id";
    private static final String DEFAULT_TENANT = "default";
    private static final String MDC_KEY = "tenant_id";

    private final List<String> resolutionOrder;

    public TenantResolutionFilter() {
        this.resolutionOrder = List.of("subdomain", "jwt", "header");
    }

    public TenantResolutionFilter(List<String> resolutionOrder) {
        this.resolutionOrder = resolutionOrder != null && !resolutionOrder.isEmpty()
                ? resolutionOrder
                : List.of("subdomain", "jwt", "header");
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        String tenantId = null;
        try {
            for (String mode : resolutionOrder) {
                tenantId = switch (mode) {
                    case "subdomain" -> resolveFromSubdomain(request);
                    case "jwt" -> resolveFromJwt(request);
                    case "header" -> resolveFromHeader(request);
                    case "path" -> resolveFromPath(request);
                    default -> null;
                };
                if (tenantId != null && !tenantId.isBlank()) {
                    break;
                }
            }

            if (tenantId == null || tenantId.isBlank()) {
                tenantId = DEFAULT_TENANT;
                log.debug("No tenant resolved — using default: {}", DEFAULT_TENANT);
            }

            TenantContext.set(tenantId);
            MDC.put(MDC_KEY, tenantId);

            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
            MDC.remove(MDC_KEY);
        }
    }

    // ─── Resolution strategies ──────────────────────────────────

    private String resolveFromSubdomain(HttpServletRequest request) {
        String host = request.getServerName();
        if (host == null) return null;
        // Extract "acme-corp" from "acme-corp.platform.com"
        int dot = host.indexOf('.');
        if (dot > 0) {
            String subdomain = host.substring(0, dot);
            if (!"www".equals(subdomain) && !"api".equals(subdomain)) {
                return subdomain;
            }
        }
        return null;
    }

    private String resolveFromJwt(HttpServletRequest request) {
        // The JWT's tenant_id claim is extracted by SecurityService
        // and stored as a request attribute by the JWT filter.
        Object attr = request.getAttribute("jwt.tenant_id");
        return attr != null ? attr.toString() : null;
    }

    private String resolveFromHeader(HttpServletRequest request) {
        return request.getHeader(TENANT_HEADER);
    }

    private String resolveFromPath(HttpServletRequest request) {
        // Extract tenantId from /admin/tenants/{tenantId}/...
        String uri = request.getRequestURI();
        String[] segments = uri.split("/");
        for (int i = 0; i < segments.length - 1; i++) {
            if ("tenants".equals(segments[i])) {
                return segments[i + 1];
            }
        }
        return null;
    }
}
