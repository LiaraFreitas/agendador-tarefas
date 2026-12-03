package com.javanauta.agendadortarefas.business;

import com.javanauta.agendadortarefas.business.dto.TaskDTORecord;
import com.javanauta.agendadortarefas.business.mapper.TaskConverter;
import com.javanauta.agendadortarefas.business.mapper.TaskUpdateConverter;
import com.javanauta.agendadortarefas.infrastructure.entity.TaskEntity;
import com.javanauta.agendadortarefas.infrastructure.enums.StatusNotificacaoEnum;
import com.javanauta.agendadortarefas.infrastructure.exceptions.ResourceNotFoundException;
import com.javanauta.agendadortarefas.infrastructure.repository.TaskRepository;
import com.javanauta.agendadortarefas.infrastructure.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private TaskConverter taskConverter;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private TaskUpdateConverter taskUpdateConverter;

    @InjectMocks
    private TaskService taskService;

    private final LocalDateTime eventDate = LocalDateTime.of(2026, 12, 10, 15, 30);

    @Test
    void createTaskShouldAssignUserAndPendingStatusBeforeSaving() {
        TaskDTORecord input = dto(null, "Task description", "Task name", eventDate, null);
        TaskDTORecord converted = dto("saved-id", "Task description", "Task name", eventDate, "user@example.com");
        TaskEntity entity = TaskEntity.builder().id("saved-id").build();

        when(jwtUtil.extractEmailFromToken("valid-token")).thenReturn("user@example.com");
        when(taskConverter.toTaskEntity(any(TaskDTORecord.class))).thenReturn(entity);
        when(taskRepository.save(entity)).thenReturn(entity);
        when(taskConverter.toTaskDTO(entity)).thenReturn(converted);

        TaskDTORecord result = taskService.createTask("Bearer valid-token", input);

        ArgumentCaptor<TaskDTORecord> captor = ArgumentCaptor.forClass(TaskDTORecord.class);
        verify(taskConverter).toTaskEntity(captor.capture());
        TaskDTORecord prepared = captor.getValue();
        assertThat(prepared.id()).isNull();
        assertThat(prepared.description()).isEqualTo("Task name");
        assertThat(prepared.taskName()).isEqualTo("Task description");
        assertThat(prepared.eventDate()).isEqualTo(eventDate);
        assertThat(prepared.userEmail()).isEqualTo("user@example.com");
        assertThat(prepared.notificationStatus()).isEqualTo(StatusNotificacaoEnum.PENDENTE);
        assertThat(prepared.createdAt()).isNotNull();
        assertThat(result).isEqualTo(converted);
    }

    @Test
    void findScheduledTasksByPeriodShouldReturnPendingTasksInPeriod() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 31, 23, 59);
        TaskEntity entity = TaskEntity.builder().id("task-1").build();
        TaskDTORecord dto = dto("task-1", "Description", "Name", eventDate, "user@example.com");

        when(taskRepository.findByEventDateBetweenAndNotificationStatus(start, end, StatusNotificacaoEnum.PENDENTE))
                .thenReturn(List.of(entity));
        when(taskConverter.toTaskDTOList(List.of(entity))).thenReturn(List.of(dto));

        List<TaskDTORecord> result = taskService.findScheduledTasksByPeriod(start, end);

        assertThat(result).containsExactly(dto);
        verify(taskRepository).findByEventDateBetweenAndNotificationStatus(start, end, StatusNotificacaoEnum.PENDENTE);
    }

    @Test
    void findScheduledTasksByPeriodShouldReturnEmptyListWhenNoTasksExist() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 31, 23, 59);

        when(taskRepository.findByEventDateBetweenAndNotificationStatus(start, end, StatusNotificacaoEnum.PENDENTE))
                .thenReturn(List.of());
        when(taskConverter.toTaskDTOList(List.of())).thenReturn(List.of());

        assertThat(taskService.findScheduledTasksByPeriod(start, end)).isEmpty();
    }

    @Test
    void findTasksByEmailShouldExtractEmailAndReturnUserTasks() {
        TaskEntity entity = TaskEntity.builder().id("task-1").build();
        TaskDTORecord dto = dto("task-1", "Description", "Name", eventDate, "user@example.com");

        when(jwtUtil.extractEmailFromToken("valid-token")).thenReturn("user@example.com");
        when(taskRepository.findByUserEmail("user@example.com")).thenReturn(List.of(entity));
        when(taskConverter.toTaskDTOList(List.of(entity))).thenReturn(List.of(dto));

        List<TaskDTORecord> result = taskService.findTasksByEmail("Bearer valid-token");

        assertThat(result).containsExactly(dto);
        verify(taskRepository).findByUserEmail("user@example.com");
    }

    @Test
    void deleteTaskByIdShouldDelegateDeletionToRepository() {
        taskService.deleteTaskById("task-1");

        verify(taskRepository).deleteById("task-1");
    }

    @Test
    void changeStatusShouldUpdateAndSaveExistingTask() {
        TaskEntity entity = TaskEntity.builder().id("task-1").notificationStatus(StatusNotificacaoEnum.PENDENTE).build();
        TaskDTORecord dto = dto("task-1", "Description", "Name", eventDate, "user@example.com");

        when(taskRepository.findById("task-1")).thenReturn(Optional.of(entity));
        when(taskRepository.save(entity)).thenReturn(entity);
        when(taskConverter.toTaskDTO(entity)).thenReturn(dto);

        TaskDTORecord result = taskService.changeStatus(StatusNotificacaoEnum.NOTIFICADO, "task-1");

        assertThat(entity.getNotificationStatus()).isEqualTo(StatusNotificacaoEnum.NOTIFICADO);
        assertThat(result).isEqualTo(dto);
        verify(taskRepository).save(entity);
    }

    @Test
    void changeStatusShouldThrowResourceNotFoundWhenTaskDoesNotExist() {
        when(taskRepository.findById("missing-task")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.changeStatus(StatusNotificacaoEnum.CANCELADO, "missing-task"))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(taskRepository, never()).save(any(TaskEntity.class));
    }

    @Test
    void updateTaskShouldApplyChangesAndSaveExistingTask() {
        TaskEntity entity = TaskEntity.builder().id("task-1").taskName("Old name").build();
        TaskDTORecord input = dto("task-1", "Updated description", "Updated name", eventDate, "user@example.com");
        TaskDTORecord output = dto("task-1", "Updated description", "Updated name", eventDate, "user@example.com");

        when(taskRepository.findById("task-1")).thenReturn(Optional.of(entity));
        when(taskRepository.save(entity)).thenReturn(entity);
        when(taskConverter.toTaskDTO(entity)).thenReturn(output);

        TaskDTORecord result = taskService.updateTask(input, "task-1");

        verify(taskUpdateConverter).updateTask(input, entity);
        verify(taskRepository).save(entity);
        assertThat(result).isEqualTo(output);
    }

    @Test
    void updateTaskShouldThrowResourceNotFoundWhenTaskDoesNotExist() {
        TaskDTORecord input = dto("task-1", "Description", "Name", eventDate, "user@example.com");
        when(taskRepository.findById("missing-task")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTask(input, "missing-task"))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(taskUpdateConverter, never()).updateTask(any(TaskDTORecord.class), any(TaskEntity.class));
        verify(taskRepository, never()).save(any(TaskEntity.class));
    }

    private TaskDTORecord dto(String id, String description, String taskName, LocalDateTime eventDate, String email) {
        return new TaskDTORecord(id, description, taskName, null, eventDate, email, null,
                StatusNotificacaoEnum.PENDENTE);
    }
}
