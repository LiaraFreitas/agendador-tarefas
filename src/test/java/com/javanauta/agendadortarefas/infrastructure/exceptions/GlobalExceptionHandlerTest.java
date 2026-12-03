package com.javanauta.agendadortarefas.infrastructure.exceptions;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleResourceNotFoundShouldReturnNotFoundStatusAndMessage() {
        ResourceNotFoundException exception = new ResourceNotFoundException("Task not found");

        ResponseEntity<String> response = handler.handleResourceNotFoundException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("Task not found");
    }

    @Test
    void handleUnauthorizedShouldReturnUnauthorizedStatusAndMessage() {
        UnauthorizedException exception = new UnauthorizedException("Invalid credentials");

        ResponseEntity<String> response = handler.handleUnauthorizedException(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isEqualTo("Invalid credentials");
    }
}
