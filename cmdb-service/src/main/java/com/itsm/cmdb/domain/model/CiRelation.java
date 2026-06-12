package com.itsm.cmdb.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "ci_relation")
public class CiRelation extends TenantAwareEntity {

    @Column(name = "source_ci_id", length = 64, nullable = false)
    private String sourceCiId;

    @Column(name = "target_ci_id", length = 64, nullable = false)
    private String targetCiId;

    @Column(name = "relation_type", length = 30, nullable = false)
    private String relationType;

    public static final String DEPENDS_ON = "DEPENDS_ON";
    public static final String RUNS_ON = "RUNS_ON";
    public static final String CONNECTS_TO = "CONNECTS_TO";
    public static final String CONTAINS = "CONTAINS";
    public static final String PROVIDES = "PROVIDES";

    protected CiRelation() {}

    public CiRelation(String sourceCiId, String targetCiId, String relationType,
                       String tenantId) {
        super(tenantId);
        this.sourceCiId = Objects.requireNonNull(sourceCiId);
        this.targetCiId = Objects.requireNonNull(targetCiId);
        this.relationType = Objects.requireNonNull(relationType);
    }

    public String getSourceCiId() { return sourceCiId; }
    public void setSourceCiId(String s) { this.sourceCiId = s; }
    public String getTargetCiId() { return targetCiId; }
    public void setTargetCiId(String t) { this.targetCiId = t; }
    public String getRelationType() { return relationType; }
    public void setRelationType(String r) { this.relationType = r; }
}
