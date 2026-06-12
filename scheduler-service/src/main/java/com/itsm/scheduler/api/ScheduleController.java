package com.itsm.scheduler.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import com.itsm.scheduler.domain.engine.ScheduleEngine;
import com.itsm.scheduler.domain.model.ScheduledJob;
import com.itsm.scheduler.infrastructure.ScheduleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/schedules")
@TenantScoped
public class ScheduleController {

    private final ScheduleEngine engine;
    private final ScheduleRepository repository;

    public ScheduleController(ScheduleEngine engine, ScheduleRepository repository) {
        this.engine = engine;
        this.repository = repository;
    }

    @GetMapping
    public ResponseEntity<List<ScheduledJob>> listJobs() {
        return ResponseEntity.ok(repository.findAllByTenantId(TenantContext.getRequired()));
    }

    @PostMapping
    public ResponseEntity<ScheduledJob> createJob(@RequestBody ScheduledJob job) {
        return ResponseEntity.status(HttpStatus.CREATED).body(engine.registerJob(job));
    }

    @PostMapping("/{jobId}/pause")
    public ResponseEntity<?> pause(@PathVariable String jobId) {
        engine.pause(jobId);
        return ResponseEntity.ok(Map.of("status", "PAUSED"));
    }

    @PostMapping("/{jobId}/resume")
    public ResponseEntity<?> resume(@PathVariable String jobId) {
        engine.resume(jobId);
        return ResponseEntity.ok(Map.of("status", "ACTIVE"));
    }

    @PostMapping("/{jobId}/trigger")
    public ResponseEntity<?> trigger(@PathVariable String jobId) {
        return ResponseEntity.ok(engine.trigger(jobId));
    }

    @DeleteMapping("/{jobId}")
    public ResponseEntity<Void> delete(@PathVariable String jobId) {
        engine.unregister(jobId);
        return ResponseEntity.noContent().build();
    }
}
