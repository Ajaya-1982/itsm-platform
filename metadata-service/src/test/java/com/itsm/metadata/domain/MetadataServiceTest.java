package com.itsm.metadata.domain;

import com.itsm.common.tenant.TenantContext;
import com.itsm.metadata.domain.model.ColumnType;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.domain.model.TableMetadata;
import com.itsm.metadata.domain.service.*;
import com.itsm.metadata.infrastructure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MetadataService")
class MetadataServiceTest {

    @Mock private MetadataRepository.SysTableRepo tableRepo;
    @Mock private MetadataRepository.SysColumnRepo columnRepo;
    @Mock private DynamicDdlExecutor ddlExecutor;
    @Mock private MetadataCache cache;
    @Mock private MetadataValidator validator;
    @Mock private InheritanceResolver inheritanceResolver;
    @Mock private MetadataEventPublisher eventPublisher;

    private MetadataServiceImpl metadataService;

    @BeforeEach
    void setUp() {
        TenantContext.set("test-tenant");
        metadataService = new MetadataServiceImpl(
                tableRepo, columnRepo, ddlExecutor, cache,
                validator, inheritanceResolver, eventPublisher);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    @DisplayName("Should create a table with columns and execute DDL")
    void shouldCreateTable() {
        SysTable table = new SysTable("test_table", "Test Table", "test-tenant");
        SysColumn col = new SysColumn("name", ColumnType.STRING, "test-tenant");

        when(tableRepo.save(any())).thenReturn(table);
        when(columnRepo.saveAll(any())).thenReturn(List.of(col));

        SysTable result = metadataService.createTable(table, List.of(col));

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("test_table");
        verify(ddlExecutor).executeCreateTable(any(TableMetadata.class));
        verify(eventPublisher).tableCreated(any());
    }

    @Test
    @DisplayName("Should throw when creating duplicate table in same tenant")
    void shouldRejectDuplicateTable() {
        SysTable table = new SysTable("duplicate", "Dup", "test-tenant");
        doThrow(new com.itsm.common.exception.ValidationException("Table exists"))
                .when(validator).validateTableNameUniquePerTenant("duplicate", "test-tenant");

        assertThatThrownBy(() -> metadataService.createTable(table, List.of()))
                .isInstanceOf(com.itsm.common.exception.ValidationException.class);
    }

    @Test
    @DisplayName("Should retrieve table metadata")
    void shouldGetTableMetadata() {
        SysTable table = new SysTable("incident", "Incident", "test-tenant");
        SysColumn col1 = new SysColumn("priority", ColumnType.CHOICE, "test-tenant");

        when(tableRepo.findByNameAndTenantId("incident", "test-tenant"))
                .thenReturn(Optional.of(table));
        when(columnRepo.findByTable_NameAndTenantId("incident", "test-tenant"))
                .thenReturn(List.of(col1));

        TableMetadata metadata = metadataService.getTableMetadata("incident");

        assertThat(metadata).isNotNull();
        assertThat(metadata.tableName()).isEqualTo("incident");
        assertThat(metadata.columns()).hasSize(1);
    }

    @Test
    @DisplayName("Should delete a table and its columns")
    void shouldDeleteTable() {
        SysTable table = new SysTable("old_table", "Old", "test-tenant");

        when(tableRepo.findByNameAndTenantId("old_table", "test-tenant"))
                .thenReturn(Optional.of(table));
        when(tableRepo.findBySuperClassAndTenantId("old_table", "test-tenant"))
                .thenReturn(List.of());

        metadataService.deleteTable("old_table");

        verify(columnRepo).deleteByTable_NameAndTenantId("old_table", "test-tenant");
        verify(tableRepo).delete(table);
        verify(ddlExecutor).executeDropTable("old_table");
        verify(eventPublisher).tableDeleted("old_table");
    }
}
