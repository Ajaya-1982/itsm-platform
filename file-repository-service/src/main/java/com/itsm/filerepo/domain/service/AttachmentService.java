package com.itsm.filerepo.domain.service;

import com.itsm.common.tenant.TenantContext;
import com.itsm.filerepo.domain.model.*;
import com.itsm.filerepo.infrastructure.FileRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AttachmentService {

    private final FileRepository fileRepo;

    public AttachmentService(FileRepository fileRepo) { this.fileRepo = fileRepo; }

    public AttachmentLink attachFile(String fileId, String tableName,
                                      String recordId, String field) {
        String tenantId = TenantContext.getRequired();
        FileRecord file = fileRepo.findByIdAndTenantId(fileId, tenantId)
                .orElseThrow(() -> new com.itsm.common.exception.RecordNotFoundException("File", fileId));

        AttachmentLink link = new AttachmentLink(file, tableName, recordId, field, tenantId);
        fileRepo.saveLink(link);
        return link;
    }

    public void detachFile(String linkId) {
        fileRepo.deleteLink(linkId);
    }

    public List<FileRecord> getAttachments(String tableName, String recordId) {
        return fileRepo.findAttachmentsByRecord(tableName, recordId,
                TenantContext.getRequired());
    }

    public List<FileRecord> getAttachmentsByField(String tableName, String recordId,
                                                    String fieldName) {
        return fileRepo.findAttachmentsByField(tableName, recordId, fieldName,
                TenantContext.getRequired());
    }

    public void reorderAttachments(String tableName, String recordId,
                                    List<String> orderedLinkIds) {
        for (int i = 0; i < orderedLinkIds.size(); i++) {
            fileRepo.updateLinkSortOrder(orderedLinkIds.get(i), i);
        }
    }
}
