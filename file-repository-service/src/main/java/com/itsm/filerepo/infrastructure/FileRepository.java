package com.itsm.filerepo.infrastructure;

import com.itsm.filerepo.domain.model.*;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class FileRepository {

    private final EntityManager em;

    public FileRepository(EntityManager em) { this.em = em; }

    public FileRecord save(FileRecord record) { em.persist(record); return record; }
    public FileRecord update(FileRecord record) { return em.merge(record); }

    public Optional<FileRecord> findByIdAndTenantId(String fileId, String tenantId) {
        return em.createQuery(
                "SELECT f FROM FileRecord f WHERE f.sysId = :id AND f.tenantId = :tenant",
                FileRecord.class)
                .setParameter("id", fileId).setParameter("tenant", tenantId)
                .getResultStream().findFirst();
    }

    public List<FileRecord> findByTenantId(String tenantId) {
        return em.createQuery(
                "SELECT f FROM FileRecord f WHERE f.tenantId = :tenant",
                FileRecord.class).setParameter("tenant", tenantId).getResultList();
    }

    public void saveVersion(FileVersion version) { em.persist(version); }
    public List<FileVersion> findVersionsByFileId(String fileId) {
        return em.createQuery(
                "SELECT v FROM FileVersion v WHERE v.fileRecord.sysId = :fileId "
                + "ORDER BY v.versionNumber DESC", FileVersion.class)
                .setParameter("fileId", fileId).getResultList();
    }

    public void saveLink(AttachmentLink link) { em.persist(link); }
    public void deleteLink(String linkId) {
        AttachmentLink link = em.find(AttachmentLink.class, linkId);
        if (link != null) em.remove(link);
    }
    public void updateLinkSortOrder(String linkId, int sortOrder) {
        AttachmentLink link = em.find(AttachmentLink.class, linkId);
        if (link != null) { link.setSortOrder(sortOrder); em.merge(link); }
    }

    public List<FileRecord> findAttachmentsByRecord(String tableName, String recordId,
                                                      String tenantId) {
        return em.createQuery(
                "SELECT f FROM AttachmentLink l JOIN l.fileRecord f "
                + "WHERE l.targetTableName = :table AND l.targetRecordId = :record "
                + "AND l.tenantId = :tenant ORDER BY l.sortOrder",
                FileRecord.class)
                .setParameter("table", tableName).setParameter("record", recordId)
                .setParameter("tenant", tenantId).getResultList();
    }

    public List<FileRecord> findAttachmentsByField(String tableName, String recordId,
                                                     String fieldName, String tenantId) {
        return em.createQuery(
                "SELECT f FROM AttachmentLink l JOIN l.fileRecord f "
                + "WHERE l.targetTableName = :table AND l.targetRecordId = :record "
                + "AND l.targetField = :field AND l.tenantId = :tenant ORDER BY l.sortOrder",
                FileRecord.class)
                .setParameter("table", tableName).setParameter("record", recordId)
                .setParameter("field", fieldName).setParameter("tenant", tenantId)
                .getResultList();
    }

    public Optional<FileDownloadToken> findByDownloadToken(String token) {
        return Optional.empty(); // Tokens managed in-memory or Redis
    }

    public int deleteExpiredFiles() {
        return em.createQuery("UPDATE FileRecord f SET f.status = 'ARCHIVED' "
                + "WHERE f.expiresAt < :now AND f.status = 'AVAILABLE'")
                .setParameter("now", Instant.now()).executeUpdate();
    }

    public int deleteOrphanedFiles() {
        return em.createQuery("DELETE FROM FileRecord f WHERE f.status = 'DELETED' "
                + "AND f.sysUpdatedOn < :cutoff")
                .setParameter("cutoff", Instant.now().minus(java.time.Duration.ofDays(7)))
                .executeUpdate();
    }
}
