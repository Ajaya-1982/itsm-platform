package com.itsm.filerepo.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.filerepo.domain.model.AttachmentLink;
import com.itsm.filerepo.domain.model.FileRecord;
import com.itsm.filerepo.domain.service.AttachmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/table")
@TenantScoped
public class AttachmentController {

    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @GetMapping("/{tableName}/{recordId}/attachments")
    public ResponseEntity<List<FileRecord>> listAttachments(
            @PathVariable String tableName, @PathVariable String recordId) {
        return ResponseEntity.ok(attachmentService.getAttachments(tableName, recordId));
    }

    @PostMapping("/{tableName}/{recordId}/attachments")
    public ResponseEntity<AttachmentLink> attach(
            @PathVariable String tableName, @PathVariable String recordId,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                attachmentService.attachFile(body.get("fileId"), tableName, recordId,
                        body.get("fieldName")));
    }

    @DeleteMapping("/{tableName}/{recordId}/attachments/{linkId}")
    public ResponseEntity<Void> detach(@PathVariable String tableName,
                                        @PathVariable String recordId,
                                        @PathVariable String linkId) {
        attachmentService.detachFile(linkId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{tableName}/{recordId}/attachments/reorder")
    public ResponseEntity<?> reorder(@PathVariable String tableName,
                                      @PathVariable String recordId,
                                      @RequestBody List<String> orderedLinkIds) {
        attachmentService.reorderAttachments(tableName, recordId, orderedLinkIds);
        return ResponseEntity.ok(Map.of("status", "REORDERED"));
    }
}
