package com.itsm.metadata.domain;

import com.itsm.common.tenant.TenantContext;
import com.itsm.metadata.domain.model.ColumnType;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.domain.service.InheritanceResolverImpl;
import com.itsm.metadata.infrastructure.MetadataCache;
import com.itsm.metadata.infrastructure.MetadataRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("InheritanceResolver")
class InheritanceResolverTest {

    @Mock private MetadataRepository.SysTableRepo tableRepo;
    @Mock private MetadataRepository.SysColumnRepo columnRepo;
    @Mock private MetadataCache cache;

    private InheritanceResolverImpl resolver;

    @BeforeEach
    void setUp() {
        TenantContext.set("test-tenant");
        resolver = new InheritanceResolverImpl(tableRepo, columnRepo, cache);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    @DisplayName("Should resolve full column set including inherited")
    void shouldResolveAllColumnsWithInheritance() {
        SysTable task = new SysTable("task", "Task", "test-tenant");
        SysTable incident = new SysTable("incident", "Incident", "test-tenant");
        incident.setSuperClass("task");

        SysColumn taskNumber = new SysColumn("number", ColumnType.STRING, "test-tenant");
        SysColumn taskState = new SysColumn("state", ColumnType.CHOICE, "test-tenant");
        SysColumn incCategory = new SysColumn("category", ColumnType.CHOICE, "test-tenant");

        when(tableRepo.findByNameAndTenantId("incident", "test-tenant"))
                .thenReturn(Optional.of(incident));
        when(tableRepo.findByNameAndTenantId("task", "test-tenant"))
                .thenReturn(Optional.of(task));
        when(columnRepo.findByTable_NameAndTenantId("task", "test-tenant"))
                .thenReturn(List.of(taskNumber, taskState));
        when(columnRepo.findByTable_NameAndTenantId("incident", "test-tenant"))
                .thenReturn(List.of(incCategory));

        List<SysColumn> all = resolver.resolveAllColumns("incident");

        assertThat(all).hasSize(3);
        assertThat(all.stream().map(SysColumn::getName))
                .containsExactlyInAnyOrder("number", "state", "category");
    }

    @Test
    @DisplayName("Should resolve two-level inheritance chain")
    void shouldResolveChain() {
        SysTable task = new SysTable("task", "Task", "test-tenant");
        SysTable incident = new SysTable("incident", "Incident", "test-tenant");
        incident.setSuperClass("task");

        when(tableRepo.findByNameAndTenantId("incident", "test-tenant"))
                .thenReturn(Optional.of(incident));
        when(tableRepo.findByNameAndTenantId("task", "test-tenant"))
                .thenReturn(Optional.of(task));

        List<SysTable> chain = resolver.resolveTableChain("incident");

        assertThat(chain).hasSize(2);
        assertThat(chain.get(0).getName()).isEqualTo("incident");
        assertThat(chain.get(1).getName()).isEqualTo("task");
    }

    @Test
    @DisplayName("Should find child tables of a parent")
    void shouldGetChildTables() {
        when(tableRepo.findBySuperClassAndTenantId("task", "test-tenant"))
                .thenReturn(List.of(
                        new SysTable("incident", "Incident", "test-tenant"),
                        new SysTable("problem", "Problem", "test-tenant")));

        List<SysTable> children = resolver.getChildTables("task");

        assertThat(children).hasSize(2);
        assertThat(children).extracting(SysTable::getName)
                .containsExactlyInAnyOrder("incident", "problem");
    }
}
