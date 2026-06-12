package com.itsm.workflow.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.workflow.domain.engine.HumanTaskManager;
import com.itsm.workflow.domain.model.HumanTask;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@TenantScoped
public class TaskController {

    private final HumanTaskManager taskManager;

    public TaskController(HumanTaskManager taskManager) {
        this.taskManager = taskManager;
    }

    @GetMapping("/my")
    public ResponseEntity<List<HumanTask>> myTasks(@RequestParam String userId) {
        return ResponseEntity.ok(taskManager.getMyTasks(userId));
    }

    @GetMapping("/queue/{groupName}")
    public ResponseEntity<List<HumanTask>> groupQueue(@PathVariable String groupName) {
        return ResponseEntity.ok(taskManager.getGroupQueue(groupName));
    }

    @PostMapping
    public ResponseEntity<HumanTask> createTask(@RequestBody CreateTaskRequest request) {
        HumanTask task = taskManager.createTask(
                request.workflowInstanceId(), request.title(),
                request.description(), request.assignedGroup(),
                request.formDefinition());
        return ResponseEntity.status(HttpStatus.CREATED).body(task);
    }

    @PostMapping("/{taskId}/claim")
    public ResponseEntity<HumanTask> claim(@PathVariable String taskId,
                                            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(taskManager.claim(taskId, body.get("userId")));
    }

    @PostMapping("/{taskId}/complete")
    public ResponseEntity<HumanTask> complete(@PathVariable String taskId,
                                               @RequestBody Map<String, Object> formData) {
        return ResponseEntity.ok(taskManager.complete(taskId, formData));
    }

    @PostMapping("/{taskId}/delegate")
    public ResponseEntity<HumanTask> delegate(@PathVariable String taskId,
                                               @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(taskManager.delegate(
                taskId, body.get("fromUser"), body.get("toUser")));
    }

    @PostMapping("/{taskId}/escalate")
    public ResponseEntity<HumanTask> escalate(@PathVariable String taskId) {
        return ResponseEntity.ok(taskManager.escalate(taskId));
    }

    public record CreateTaskRequest(String workflowInstanceId, String title,
                                     String description, String assignedGroup,
                                     String formDefinition) {}
}
