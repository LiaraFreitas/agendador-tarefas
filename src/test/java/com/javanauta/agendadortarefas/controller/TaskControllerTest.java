package com.javanauta.agendadortarefas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.javanauta.agendadortarefas.business.TaskService;
import com.javanauta.agendadortarefas.business.dto.TaskDTORecord;
import com.javanauta.agendadortarefas.infrastructure.enums.StatusNotificacaoEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskService taskService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TaskController(taskService)).build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void createTasksShouldReturnCreatedTask() throws Exception {
        TaskDTORecord result = dto("task-1", "Description", "Name", "user@example.com");
        when(taskService.createTask(eq("Bearer token"), any(TaskDTORecord.class))).thenReturn(result);

        mockMvc.perform(post("/tarefas")
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomeTarefa\":\"Name\",\"descricao\":\"Description\",\"dataEvento\":\"10-12-2026 15:30:00\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("task-1"))
                .andExpect(jsonPath("$.nomeTarefa").value("Name"));

        verify(taskService).createTask(eq("Bearer token"), any(TaskDTORecord.class));
    }

    @Test
    void findTasksByPeriodShouldReturnTaskList() throws Exception {
        TaskDTORecord result = dto("task-1", "Description", "Name", "user@example.com");
        when(taskService.findScheduledTasksByPeriod(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(result));

        mockMvc.perform(get("/tarefas/eventos")
                        .param("startDate", "2026-12-01T00:00:00")
                        .param("endDate", "2026-12-31T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("task-1"));
    }

    @Test
    void findTasksByPeriodShouldRejectInvalidDateFormat() throws Exception {
        mockMvc.perform(get("/tarefas/eventos")
                        .param("startDate", "invalid")
                        .param("endDate", "2026-12-31T23:59:59"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findTasksByEmailShouldReturnTaskList() throws Exception {
        TaskDTORecord result = dto("task-1", "Description", "Name", "user@example.com");
        when(taskService.findTasksByEmail("Bearer token")).thenReturn(List.of(result));

        mockMvc.perform(get("/tarefas").header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].emailUsuario").value("user@example.com"));
    }

    @Test
    void deleteTaskByIdShouldReturnOk() throws Exception {
        mockMvc.perform(delete("/tarefas").param("id", "task-1"))
                .andExpect(status().isOk());

        verify(taskService).deleteTaskById("task-1");
    }

    @Test
    void changeNotificationStatusShouldReturnUpdatedTask() throws Exception {
        TaskDTORecord result = dto("task-1", "Description", "Name", "user@example.com");
        when(taskService.changeStatus(StatusNotificacaoEnum.NOTIFICADO, "task-1")).thenReturn(result);

        mockMvc.perform(patch("/tarefas")
                        .param("status", "NOTIFICADO")
                        .param("id", "task-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("task-1"));

        verify(taskService).changeStatus(StatusNotificacaoEnum.NOTIFICADO, "task-1");
    }

    @Test
    void updateTaskShouldReturnUpdatedTask() throws Exception {
        TaskDTORecord result = dto("task-1", "Updated description", "Updated name", "user@example.com");
        when(taskService.updateTask(any(TaskDTORecord.class), eq("task-1"))).thenReturn(result);

        mockMvc.perform(put("/tarefas")
                        .param("id", "task-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomeTarefa\":\"Updated name\",\"descricao\":\"Updated description\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeTarefa").value("Updated name"));

        verify(taskService).updateTask(any(TaskDTORecord.class), eq("task-1"));
    }

    private TaskDTORecord dto(String id, String description, String taskName, String email) {
        return new TaskDTORecord(id, description, taskName,
                LocalDateTime.of(2026, 12, 3, 10, 0),
                LocalDateTime.of(2026, 12, 10, 15, 30), email, null,
                StatusNotificacaoEnum.PENDENTE);
    }
}
