package com.itsm.cmdb.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "ci_baseline")
public class CiBaseline extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "snapshot", columnDefinition = "jsonb", nullable = false)
    private String snapshot;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected CiBaseline() {}

    public CiBaseline(String name, String snapshot, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.snapshot = Objects.requireNonNull(snapshot);
        this.createdAt = Instant.now();
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getSnapshot() { return snapshot; }
    public void setSnapshot(String s) { this.snapshot = s; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant c) { this.createdAt = c; }
}
