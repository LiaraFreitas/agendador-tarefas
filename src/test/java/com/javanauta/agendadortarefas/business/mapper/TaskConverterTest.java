package com.javanauta.agendadortarefas.business.mapper;

import com.javanauta.agendadortarefas.business.dto.TaskDTORecord;
import com.javanauta.agendadortarefas.infrastructure.entity.TaskEntity;
import com.javanauta.agendadortarefas.infrastructure.enums.StatusNotificacaoEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TaskConverterTest {

    private TaskConverter converter;

    @BeforeEach
    void setUp() {
        converter = Mappers.getMapper(TaskConverter.class);
    }

    @Test
    void toTaskEntityShouldMapAllTaskFields() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 3, 10, 0);
        TaskDTORecord dto = new TaskDTORecord("task-1", "Description", "Task name", now,
                now.plusDays(1), "user@example.com", now.plusHours(1), StatusNotificacaoEnum.PENDENTE);

        TaskEntity entity = converter.toTaskEntity(dto);

        assertThat(entity.getId()).isEqualTo("task-1");
        assertThat(entity.getDescription()).isEqualTo("Description");
        assertThat(entity.getTaskName()).isEqualTo("Task name");
        assertThat(entity.getCreatedAt()).isEqualTo(now);
        assertThat(entity.getEventDate()).isEqualTo(now.plusDays(1));
        assertThat(entity.getUserEmail()).isEqualTo("user@example.com");
        assertThat(entity.getUpdatedAt()).isEqualTo(now.plusHours(1));
        assertThat(entity.getNotificationStatus()).isEqualTo(StatusNotificacaoEnum.PENDENTE);
    }

    @Test
    void toTaskDTOShouldMapAllEntityFields() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 3, 10, 0);
        TaskEntity entity = TaskEntity.builder()
                .id("task-1")
                .description("Description")
                .taskName("Task name")
                .createdAt(now)
                .eventDate(now.plusDays(1))
                .userEmail("user@example.com")
                .updatedAt(now.plusHours(1))
                .notificationStatus(StatusNotificacaoEnum.NOTIFICADO)
                .build();

        TaskDTORecord dto = converter.toTaskDTO(entity);

        assertThat(dto.id()).isEqualTo("task-1");
        assertThat(dto.description()).isEqualTo("Description");
        assertThat(dto.taskName()).isEqualTo("Task name");
        assertThat(dto.createdAt()).isEqualTo(now);
        assertThat(dto.eventDate()).isEqualTo(now.plusDays(1));
        assertThat(dto.userEmail()).isEqualTo("user@example.com");
        assertThat(dto.updatedAt()).isEqualTo(now.plusHours(1));
        assertThat(dto.notificationStatus()).isEqualTo(StatusNotificacaoEnum.NOTIFICADO);
    }

    @Test
    void toTaskDTOListShouldConvertEveryEntity() {
        TaskEntity first = TaskEntity.builder().id("1").taskName("First").build();
        TaskEntity second = TaskEntity.builder().id("2").taskName("Second").build();

        List<TaskDTORecord> result = converter.toTaskDTOList(List.of(first, second));

        assertThat(result).hasSize(2);
        assertThat(result).extracting(TaskDTORecord::id).containsExactly("1", "2");
    }

    @Test
    void updateConvertersShouldIgnoreNullProperties() {
        TaskUpdateConverter updateConverter = Mappers.getMapper(TaskUpdateConverter.class);
        TaskEntity entity = TaskEntity.builder()
                .id("task-1")
                .description("Old description")
                .taskName("Old name")
                .notificationStatus(StatusNotificacaoEnum.PENDENTE)
                .build();
        TaskDTORecord partial = new TaskDTORecord(null, null, "New name", null, null,
                null, null, null);

        updateConverter.updateTask(partial, entity);

        assertThat(entity.getDescription()).isEqualTo("Old description");
        assertThat(entity.getTaskName()).isEqualTo("New name");
        assertThat(entity.getNotificationStatus()).isEqualTo(StatusNotificacaoEnum.PENDENTE);
    }
}
