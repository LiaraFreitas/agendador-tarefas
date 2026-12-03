package com.javanauta.agendadortarefas.business.mapper;
import com.javanauta.agendadortarefas.business.dto.TaskDTORecord;
import com.javanauta.agendadortarefas.infrastructure.entity.TaskEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TaskConverter {

    TaskEntity toTaskEntity(TaskDTORecord dto);

    TaskDTORecord toTaskDTO(TaskEntity entity);

    List<TaskEntity> toTaskEntityList(List<TaskDTORecord> dto);

    List<TaskDTORecord> toTaskDTOList(List<TaskEntity> entities);
}
