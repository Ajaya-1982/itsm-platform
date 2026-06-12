package com.itsm.search.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.search.domain.model.SearchQuery;
import com.itsm.search.domain.model.SearchResult;
import com.itsm.search.domain.service.FacetService;
import com.itsm.search.domain.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
@TenantScoped
public class SearchController {

    private final SearchService searchService;
    private final FacetService facetService;

    public SearchController(SearchService searchService, FacetService facetService) {
        this.searchService = searchService;
        this.facetService = facetService;
    }

    @PostMapping
    public ResponseEntity<SearchResult> search(@RequestBody SearchQuery query) {
        return ResponseEntity.ok(searchService.search(query));
    }

    @GetMapping("/facets/{tableName}")
    public ResponseEntity<?> getFacets(@PathVariable String tableName,
                                        @RequestParam List<String> fields) {
        // Production: Elasticsearch aggregations
        return ResponseEntity.ok(Map.of("tableName", tableName, "fields", fields));
    }

    @PostMapping("/reindex/{tableName}")
    public ResponseEntity<?> reindex(@PathVariable String tableName) {
        searchService.rebuildIndex(tableName);
        return ResponseEntity.ok(Map.of("status", "REINDEXING", "tableName", tableName));
    }
}
