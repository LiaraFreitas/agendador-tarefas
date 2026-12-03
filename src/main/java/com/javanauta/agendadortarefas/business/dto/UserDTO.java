package com.javanauta.agendadortarefas.business.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDTO {

    /**
     * Data Transfer Object used to expose user data between services.
     * Acts as the contract for requests/responses, exposing only what clients should see.
     */
    private String email;
    private String password;

}
