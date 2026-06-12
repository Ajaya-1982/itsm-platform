package com.itsm.knowledge.domain;
import com.itsm.common.model.TenantAwareEntity; import jakarta.persistence.*; import java.util.Objects;
@Entity @Table(name="knowledge_article")
public class KnowledgeArticle extends TenantAwareEntity {
    @Column(name="title",length=500,nullable=false) private String title;
    @Column(name="content",columnDefinition="TEXT") private String content;
    @Column(name="category",length=128) private String category;
    @Column(name="status",length=20) private String status;
    @Column(name="version") private int version=1;
    @Column(name="view_count") private long viewCount;
    @Column(name="helpful_count") private long helpfulCount;
    @Column(name="tags",length=500) private String tags;
    @Column(name="language",length=10) private String language="en";
    @Column(name="visibility",length=10) private String visibility="INTERNAL";
    protected KnowledgeArticle() {}
    public KnowledgeArticle(String title, String tenantId) {
        super(tenantId); this.title=Objects.requireNonNull(title); this.status="Draft";
    }
    public String getTitle() { return title; } public void setTitle(String t) { this.title=t; }
    public String getContent() { return content; } public void setContent(String c) { this.content=c; }
    public String getCategory() { return category; } public void setCategory(String c) { this.category=c; }
    public String getStatus() { return status; } public void setStatus(String s) { this.status=s; }
    public int getVersion() { return version; } public void setVersion(int v) { this.version=v; }
    public long getViewCount() { return viewCount; } public void setViewCount(long v) { this.viewCount=v; }
    public long getHelpfulCount() { return helpfulCount; } public void setHelpfulCount(long h) { this.helpfulCount=h; }
    public String getTags() { return tags; } public void setTags(String t) { this.tags=t; }
    public String getLanguage() { return language; } public void setLanguage(String l) { this.language=l; }
    public String getVisibility() { return visibility; } public void setVisibility(String v) { this.visibility=v; }
}
