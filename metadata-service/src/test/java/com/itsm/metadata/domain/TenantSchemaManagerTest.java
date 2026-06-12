package com.itsm.metadata.domain;

import com.itsm.metadata.domain.service.BaseSchemaRegistry;
import com.itsm.metadata.domain.service.BaseSchemaRegistryImpl;
import com.itsm.metadata.domain.service.TenantSchemaManager;
import com.itsm.metadata.infrastructure.DynamicDdlExecutor;
import com.itsm.metadata.infrastructure.MetadataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("TenantSchemaManager")
class TenantSchemaManagerTest {

    @Mock private MetadataRepository.SysTableRepo tableRepo;
    @Mock private MetadataRepository.SysColumnRepo columnRepo;
    @Mock private DynamicDdlExecutor ddlExecutor;

    private TenantSchemaManager tenantSchemaManager;

    @BeforeEach
    void setUp() {
        BaseSchemaRegistry registry = new BaseSchemaRegistryImpl();
        tenantSchemaManager = new TenantSchemaManager(registry, tableRepo, columnRepo, ddlExecutor);
    }

    @Test
    @DisplayName("Should provision base schema for a new tenant")
    void shouldProvisionBaseSchema() {
        when(tableRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(columnRepo.saveAll(any())).thenReturn(List.of());

        List<com.itsm.metadata.domain.model.SysTable> tables =
                tenantSchemaManager.provisionBaseSchema("new-tenant");

        assertThat(tables).isNotEmpty();
        assertThat(tables).extracting(t -> t.getName())
                .contains("task", "incident", "problem", "change_request", "group");
    }

    @Test
    @DisplayName("Should export tenant schema as snapshot")
    void shouldExportTenantSchema() {
        when(tableRepo.findAllByTenantId("test-tenant")).thenReturn(List.of());

        var snapshot = tenantSchemaManager.exportTenantSchema("test-tenant");

        assertThat(snapshot).isNotNull();
        assertThat(snapshot.tenantId()).isEqualTo("test-tenant");
        assertThat(snapshot.version()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should diff schemas between two tenants")
    void shouldDiffSchemas() {
        var tableA = new com.itsm.metadata.domain.model.SysTable("incident", "Incident", "a");
        var tableB = new com.itsm.metadata.domain.model.SysTable("incident", "Incident", "b");
        var tableB2 = new com.itsm.metadata.domain.model.SysTable("extra", "Extra", "b");

        when(tableRepo.findAllByTenantId("a")).thenReturn(List.of(tableA));
        when(tableRepo.findAllByTenantId("b")).thenReturn(List.of(tableB, tableB2));

        List<String> diffs = tenantSchemaManager.diffSchemas("a", "b");

        assertThat(diffs).isNotEmpty();
        assertThat(diffs.stream().anyMatch(d -> d.contains("extra"))).isTrue();
    }
}
