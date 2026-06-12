package com.itsm.scheduler.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.util.UUID;

/**
 * Leader election via PostgreSQL advisory lock.
 * <p>
 * Only the leader node evaluates cron expressions and dispatches
 * scheduled jobs.  If the leader fails, another node acquires the
 * lock and takes over.
 * </p>
 */
@Component
public class LeaderElectionManager {

    private static final Logger log = LoggerFactory.getLogger(LeaderElectionManager.class);
    private final JdbcTemplate jdbcTemplate;
    private volatile boolean isLeader = false;
    private final String nodeId = UUID.randomUUID().toString().substring(0, 8);

    public LeaderElectionManager(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean tryAcquireLeadership() {
        try {
            Boolean acquired = jdbcTemplate.queryForObject(
                    "SELECT pg_try_advisory_lock(42)", Boolean.class);
            isLeader = Boolean.TRUE.equals(acquired);
            if (isLeader) log.info("Node '{}' acquired leadership", nodeId);
            return isLeader;
        } catch (Exception e) {
            log.error("Leadership election failed: {}", e.getMessage());
            return false;
        }
    }

    public void releaseLeadership() {
        if (isLeader) {
            jdbcTemplate.execute("SELECT pg_advisory_unlock(42)");
            isLeader = false;
            log.info("Node '{}' released leadership", nodeId);
        }
    }

    public boolean isLeader() { return isLeader; }
    public String getNodeId() { return nodeId; }
}
