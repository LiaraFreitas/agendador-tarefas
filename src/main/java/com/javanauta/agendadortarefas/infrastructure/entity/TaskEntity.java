package com.javanauta.agendadortarefas.infrastructure.entity;

import com.javanauta.agendadortarefas.infrastructure.enums.StatusNotificacaoEnum;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document("tarefa")
public class TaskEntity {

    @Id
    private String id;
    @Field("nomeTarefa")
    private String taskName;
    @Field("descricao")
    private String description;
    @Field("dataCriacao")
    private LocalDateTime createdAt;
    @Field("dataEvento")
    private LocalDateTime eventDate;
    @Field("emailUsuario")
    private String userEmail;
    @Field("dataAlteracao")
    private LocalDateTime updatedAt;
    @Field("statusNotificacaoEnum")
    private StatusNotificacaoEnum notificationStatus;

}
