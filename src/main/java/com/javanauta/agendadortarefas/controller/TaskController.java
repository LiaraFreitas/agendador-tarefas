package com.javanauta.agendadortarefas.controller;
import com.javanauta.agendadortarefas.business.TaskService;
import com.javanauta.agendadortarefas.business.dto.TaskDTORecord;
import com.javanauta.agendadortarefas.infrastructure.enums.StatusNotificacaoEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/tarefas")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskDTORecord> createTasks(@RequestBody TaskDTORecord dto,
                                                          @RequestHeader ("Authorization") String token) {
        return ResponseEntity.ok(taskService.createTask(token,dto));
    }


    @GetMapping("/eventos")
    public ResponseEntity<List<TaskDTORecord>> findTasksByPeriod(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)LocalDateTime endDate
            ){

        return ResponseEntity.ok(taskService.findScheduledTasksByPeriod(startDate,endDate));

    }

    @GetMapping
    public ResponseEntity<List<TaskDTORecord>> findTasksByEmail(@RequestHeader("Authorization") String token) {
        List<TaskDTORecord> tasks = taskService.findTasksByEmail(token);
        return ResponseEntity.ok(tasks);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteTaskById(@RequestParam("id") String id) {
        taskService.deleteTaskById(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping
    public ResponseEntity<TaskDTORecord> changeNotificationStatus(@RequestParam("status") StatusNotificacaoEnum status,
                                                              @RequestParam("id")  String id) {
        return ResponseEntity.ok(taskService.changeStatus(status, id));

    }

    @PutMapping
    public ResponseEntity<TaskDTORecord> updateTask(@RequestBody TaskDTORecord dto,
                                                    @RequestParam("id") String id) {
        return ResponseEntity.ok(taskService.updateTask(dto, id));
    }

}
