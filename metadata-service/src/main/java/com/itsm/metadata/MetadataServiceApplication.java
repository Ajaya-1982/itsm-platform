package com.itsm.metadata;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Metadata Service — the dynamic schema registry.
 * <p>
 * This is the most critical service in the ITSM platform.  It manages
 * the {@code sys_table} and {@code sys_column} catalogs and executes
 * DDL against PostgreSQL at runtime.  Every other service depends on
 * it — either directly via REST or indirectly via cached metadata.
 * </p>
 */
@SpringBootApplication
@EnableCaching
public class MetadataServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MetadataServiceApplication.class, args);
    }
}
