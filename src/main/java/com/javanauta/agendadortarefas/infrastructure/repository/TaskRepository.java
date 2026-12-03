package com.javanauta.agendadortarefas.infrastructure.repository;

import com.javanauta.agendadortarefas.infrastructure.entity.TaskEntity;
import com.javanauta.agendadortarefas.infrastructure.enums.StatusNotificacaoEnum;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends MongoRepository<TaskEntity, String> {

    List<TaskEntity> findByEventDateBetweenAndNotificationStatus(LocalDateTime startDate,
                                                                        LocalDateTime endDate,
                                                                 StatusNotificacaoEnum status);

    List<TaskEntity> findByUserEmail(String email);


}
