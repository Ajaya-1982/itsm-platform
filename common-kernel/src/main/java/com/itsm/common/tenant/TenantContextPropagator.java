package com.itsm.common.tenant;

import org.slf4j.MDC;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

/**
 * Propagates the tenant context from the current thread into new threads,
 * asynchronous executions, and Kafka consumer threads.
 * <p>
 * Any time work is dispatched to a different thread — via
 * {@link java.util.concurrent.ExecutorService}, {@code @Async},
 * {@link CompletableFuture}, or a message listener — the tenant
 * context must be explicitly transferred.  This class provides
 * the building blocks to do that safely.
 * </p>
 *
 * <pre>{@code
 *   // Before: executor.submit(() -> doWork());  // LEAKS tenant context!
 *   // After:
 *   executor.submit(TenantContextPropagator.wrap(() -> doWork()));
 * }</pre>
 */
public final class TenantContextPropagator {

    private TenantContextPropagator() {
    }

    /**
     * Wraps a {@link Runnable} so the current tenant context is captured
     * and re-installed in the executing thread.
     */
    public static Runnable wrap(Runnable task) {
        String tenantId = TenantContext.get();
        String traceId = MDC.get("traceId");
        return () -> {
            String previous = TenantContext.get();
            try {
                TenantContext.set(tenantId);
                if (traceId != null) MDC.put("traceId", traceId);
                task.run();
            } finally {
                if (previous == null) {
                    TenantContext.clear();
                } else {
                    TenantContext.set(previous);
                }
            }
        };
    }

    /**
     * Wraps a {@link Callable} so the current tenant context is captured
     * and re-installed in the executing thread.
     */
    public static <T> Callable<T> wrap(Callable<T> task) {
        String tenantId = TenantContext.get();
        String traceId = MDC.get("traceId");
        return () -> {
            String previous = TenantContext.get();
            try {
                TenantContext.set(tenantId);
                if (traceId != null) MDC.put("traceId", traceId);
                return task.call();
            } finally {
                if (previous == null) {
                    TenantContext.clear();
                } else {
                    TenantContext.set(previous);
                }
            }
        };
    }

    /**
     * Returns an {@link Executor} that automatically wraps every submitted
     * task with the current tenant context.
     */
    public static Executor wrap(Executor executor) {
        return task -> executor.execute(wrap(task));
    }

    /**
     * Wraps a {@link Supplier} for use with {@link CompletableFuture}
     * asynchronous chains.
     */
    public static <T> Supplier<T> wrap(Supplier<T> supplier) {
        String tenantId = TenantContext.get();
        String traceId = MDC.get("traceId");
        return () -> {
            String previous = TenantContext.get();
            try {
                TenantContext.set(tenantId);
                if (traceId != null) MDC.put("traceId", traceId);
                return supplier.get();
            } finally {
                if (previous == null) {
                    TenantContext.clear();
                } else {
                    TenantContext.set(previous);
                }
            }
        };
    }
}
