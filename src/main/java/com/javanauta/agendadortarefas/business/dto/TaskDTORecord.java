package com.javanauta.agendadortarefas.business.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.javanauta.agendadortarefas.infrastructure.enums.StatusNotificacaoEnum;

import java.time.LocalDateTime;

public record TaskDTORecord(
         String id,
         @JsonProperty("descricao") String description,
         @JsonProperty("nomeTarefa") String taskName,
         @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
         @JsonProperty("dataCriacao") LocalDateTime createdAt,
         @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
         @JsonProperty("dataEvento") LocalDateTime eventDate,
         @JsonProperty("emailUsuario") String userEmail,
         @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
         @JsonProperty("dataAlteracao") LocalDateTime updatedAt,
         @JsonProperty("statusNotificacaoEnum") StatusNotificacaoEnum notificationStatus) {



}
