package com.javanauta.agendadortarefas.business;
import com.javanauta.agendadortarefas.business.dto.TaskDTORecord;
import com.javanauta.agendadortarefas.business.mapper.TaskUpdateConverter;
import com.javanauta.agendadortarefas.business.mapper.TaskConverter;
import com.javanauta.agendadortarefas.infrastructure.entity.TaskEntity;
import com.javanauta.agendadortarefas.infrastructure.enums.StatusNotificacaoEnum;
import com.javanauta.agendadortarefas.infrastructure.exceptions.ResourceNotFoundException;
import com.javanauta.agendadortarefas.infrastructure.repository.TaskRepository;
import com.javanauta.agendadortarefas.infrastructure.security.JwtUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskConverter taskConverter;
    private final JwtUtil jwtUtil;
    private final TaskUpdateConverter taskUpdateConverter;

    public TaskDTORecord createTask(String token, TaskDTORecord dto) {
        String email = jwtUtil.extractEmailFromToken(token.substring(7));
        TaskDTORecord finalDto = new TaskDTORecord(null, dto.taskName(),dto.description(), LocalDateTime.now(), dto.eventDate(), email, null, StatusNotificacaoEnum.PENDENTE);
        TaskEntity entity = taskConverter.toTaskEntity(finalDto);
        return taskConverter.toTaskDTO(taskRepository.save(entity));
    }


    public List<TaskDTORecord> findScheduledTasksByPeriod (LocalDateTime startDate, LocalDateTime endDate) {

        return taskConverter.toTaskDTOList(
                taskRepository.findByEventDateBetweenAndNotificationStatus(startDate,
                        endDate, StatusNotificacaoEnum.PENDENTE));
    }

    public List<TaskDTORecord> findTasksByEmail(String token) {
        String email = jwtUtil.extractEmailFromToken(token.substring(7));

        List<TaskEntity> taskList = taskRepository.findByUserEmail(email);

        return taskConverter.toTaskDTOList(taskList);
    }

    public  void deleteTaskById(String id) {
        try {
            taskRepository.deleteById(id);
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("Erro ao deletar tarefa por id, id não encontrado" + id, e.getCause());
        }
    }

    public TaskDTORecord changeStatus(StatusNotificacaoEnum status, String id) {
        try{
        TaskEntity entity = taskRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada" + id));
                entity.setNotificationStatus(status);
                return taskConverter.toTaskDTO(taskRepository.save(entity));
        } catch (ResourceNotFoundException e){

            throw new ResourceNotFoundException("Erro ao alterar status da tarefa" + e.getCause());

        }
    }

    public TaskDTORecord updateTask(TaskDTORecord dto, String id) {
        try {
            TaskEntity entity = taskRepository.findById(id).
                    orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada" + id));

                taskUpdateConverter.updateTask(dto, entity);
            return taskConverter.toTaskDTO(taskRepository.save(entity));

        } catch (ResourceNotFoundException e){

            throw new ResourceNotFoundException("Erro ao alterar status da tarefa" + e.getCause());

        }
    }


}
