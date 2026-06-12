package com.itsm.security.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Platform user account — tenant-scoped.
 * <p>
 * Users belong to a primary tenant.  MSP users can be associated with
 * multiple tenants via the {@code tenantAccess} collection managed by
 * {@link TenantAccessPolicy}.
 * </p>
 */
@Entity
@Table(name = "itsm_user")
public class User extends TenantAwareEntity {

    @Column(name = "username", length = 128, nullable = false)
    private String username;

    @Column(name = "email", length = 255, nullable = false)
    private String email;

    @Column(name = "password_hash", length = 255, nullable = false)
    private String passwordHash;

    @Column(name = "locale", length = 10)
    private String locale;

    @Column(name = "status", length = 20, nullable = false)
    private String status;

    @Column(name = "mfa_enabled", nullable = false)
    private boolean mfaEnabled;

    @Column(name = "mfa_secret", length = 255)
    private String mfaSecret;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_group",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "group_id"))
    private Set<Group> groups = new HashSet<>();

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String STATUS_LOCKED = "LOCKED";
    public static final String STATUS_PENDING = "PENDING";

    protected User() {}

    public User(String username, String email, String passwordHash, String tenantId) {
        super(tenantId);
        this.username = Objects.requireNonNull(username);
        this.email = Objects.requireNonNull(email);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.status = STATUS_ACTIVE;
        this.locale = "en";
    }

    public boolean isActive() { return STATUS_ACTIVE.equals(status); }
    public boolean isPlatformAdmin() {
        return roles.stream().anyMatch(r -> "PLATFORM_ADMIN".equals(r.getName()));
    }

    // ─── Accessors ────────────────────────────────────────────────

    public String getUsername() { return username; }
    public void setUsername(String u) { this.username = u; }

    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String ph) { this.passwordHash = ph; }

    public String getLocale() { return locale; }
    public void setLocale(String l) { this.locale = l; }

    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }

    public boolean isMfaEnabled() { return mfaEnabled; }
    public void setMfaEnabled(boolean m) { this.mfaEnabled = m; }

    public String getMfaSecret() { return mfaSecret; }
    public void setMfaSecret(String s) { this.mfaSecret = s; }

    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> r) { this.roles = r; }

    public Set<Group> getGroups() { return groups; }
    public void setGroups(Set<Group> g) { this.groups = g; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User u)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(username, u.username)
                && Objects.equals(getTenantId(), u.getTenantId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), username, getTenantId());
    }
}
