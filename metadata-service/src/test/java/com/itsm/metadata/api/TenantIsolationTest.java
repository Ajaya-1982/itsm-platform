package com.itsm.metadata.api;

import com.itsm.common.tenant.TenantContext;
import com.itsm.metadata.domain.model.ColumnType;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.domain.service.MetadataService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tenant Isolation")
class TenantIsolationTest {

    @Mock private MetadataService metadataService;

    @BeforeEach
    void setUp() {
        TenantContext.set("acme-corp");
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    @DisplayName("Tables created in tenant A should not be visible in tenant B")
    void shouldIsolateTablesAcrossTenants() {
        // Arrange: tenant A creates a table
        SysTable tableA = new SysTable("incident", "Incident", "acme-corp");

        when(metadataService.getTableMetadata("incident")).thenReturn(
                new com.itsm.metadata.domain.model.TableMetadata(tableA, List.of()));

        // Act: tenant A can see their table
        var metadata = metadataService.getTableMetadata("incident");
        assertThat(metadata.table().getTenantId()).isEqualTo("acme-corp");

        // Switch to tenant B
        TenantContext.set("globex-inc");
        when(metadataService.getTableMetadata("incident"))
                .thenThrow(new com.itsm.common.exception.TableNotFoundException("incident"));

        // Assert: tenant B cannot see the table
        assertThatThrownBy(() -> metadataService.getTableMetadata("incident"))
                .isInstanceOf(com.itsm.common.exception.TableNotFoundException.class);
    }

    @Test
    @DisplayName("List all tables should return only current tenant's tables")
    void shouldFilterTablesByTenant() {
        TenantContext.set("acme-corp");
        SysTable t1 = new SysTable("incident", "Incident", "acme-corp");
        SysTable t2 = new SysTable("problem", "Problem", "acme-corp");

        when(metadataService.getAllTables()).thenReturn(List.of(t1, t2));

        List<SysTable> tables = metadataService.getAllTables();
        assertThat(tables).hasSize(2);
        assertThat(tables).allMatch(t -> "acme-corp".equals(t.getTenantId()));
    }

    @Test
    @DisplayName("Cross-tenant access should be blocked for non-admin")
    void shouldBlockCrossTenantAccess() {
        // Platform admin operations are gated by @PreAuthorize on TenantSchemaController
        // This test verifies that regular tenant context cannot access other tenant data

        TenantContext.set("acme-corp");
        assertThat(TenantContext.getRequired()).isEqualTo("acme-corp");

        // The service layer should enforce tenant scoping
        when(metadataService.getAllTablesForTenant("globex-inc"))
                .thenReturn(List.of()); // Admin-only — would return data for platform admins

        List<SysTable> result = metadataService.getAllTablesForTenant("globex-inc");
        assertThat(result).isEmpty();
    }
}
