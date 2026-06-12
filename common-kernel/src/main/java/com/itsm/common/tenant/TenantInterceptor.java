package com.itsm.common.tenant;

import com.itsm.common.annotation.CrossTenant;
import com.itsm.common.annotation.TenantScoped;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.lang.NonNull;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Validates tenant-awareness annotations on controller methods and
 * propagates the tenant identifier into the logging MDC and downstream
 * HTTP/gRPC headers.
 * <p>
 * Register this interceptor after {@link TenantResolutionFilter} so
 * that {@link TenantContext} is already populated.
 * </p>
 */
public class TenantInterceptor implements HandlerInterceptor {

    private static final String TENANT_HEADER = "X-Tenant-Id";

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }

        String tenantId = TenantContext.get();

        // If the controller is @TenantScoped, tenant context MUST be present
        if (method.getBeanType().isAnnotationPresent(TenantScoped.class)
                || method.hasMethodAnnotation(TenantScoped.class)) {
            if (tenantId == null || tenantId.isBlank()) {
                throw new IllegalStateException(
                        "@TenantScoped endpoint '" + request.getRequestURI()
                        + "' requires an active tenant context.");
            }
        }

        // If the controller is @CrossTenant, the caller must be a platform admin.
        // The actual role check is delegated to Spring Security's @PreAuthorize;
        // here we just ensure the tenant context is NOT automatically injected.
        if (method.getBeanType().isAnnotationPresent(CrossTenant.class)
                || method.hasMethodAnnotation(CrossTenant.class)) {
            // Cross-tenant endpoints receive tenantId from path/header, not context
            // TenantContext will be set by the controller method or its aspect
        }

        // Propagate tenant to MDC and downstream headers
        if (tenantId != null && !tenantId.isBlank()) {
            MDC.put("tenant_id", tenantId);
            response.setHeader(TENANT_HEADER, tenantId);
        }

        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request,
                                @NonNull HttpServletResponse response,
                                @NonNull Object handler,
                                Exception ex) {
        MDC.remove("tenant_id");
    }
}
