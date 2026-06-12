package com.itsm.metadata.api;

import com.itsm.common.tenant.TenantContext;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.domain.service.MetadataService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = MetadataController.class,
        excludeAutoConfiguration = {
                org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
                org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class
        })
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("MetadataController API")
class MetadataControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @MockBean private MetadataService metadataService;
    @MockBean private com.itsm.metadata.domain.service.InheritanceResolver inheritanceResolver;

    @BeforeEach
    void setUp() {
        TenantContext.set("test-tenant");
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    @DisplayName("GET /api/metadata/tables — list all tables for tenant")
    void shouldListTables() throws Exception {
        SysTable table = new SysTable("incident", "Incident", "test-tenant");
        when(metadataService.getAllTables()).thenReturn(List.of(table));

        mockMvc.perform(get("/api/metadata/tables")
                        .header("X-Tenant-Id", "test-tenant")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("incident"));
    }

    @Test
    @DisplayName("POST /api/metadata/tables — create new table")
    void shouldCreateTable() throws Exception {
        SysTable created = new SysTable("new_table", "New Table", "test-tenant");
        when(metadataService.createTable(any(), any())).thenReturn(created);

        String body = """
                {
                    "name": "new_table",
                    "label": "New Table",
                    "superClass": null,
                    "isAbstract": false,
                    "isExtendable": true,
                    "displayField": "name",
                    "columns": [
                        {
                            "name": "name", "label": "Name", "columnType": "STRING",
                            "maxLength": 255, "isRequired": true, "isUnique": false,
                            "defaultValue": null, "isIndexed": true,
                            "choiceValues": null, "referenceTable": null,
                            "nestedTypeDef": null, "colOrder": 0, "isEncrypted": false
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/metadata/tables")
                        .header("X-Tenant-Id", "test-tenant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("new_table"));
    }

    @Test
    @DisplayName("DELETE /api/metadata/tables/{name} — drop table")
    void shouldDropTable() throws Exception {
        mockMvc.perform(delete("/api/metadata/tables/old_table")
                        .header("X-Tenant-Id", "test-tenant"))
                .andExpect(status().isNoContent());
    }
}
