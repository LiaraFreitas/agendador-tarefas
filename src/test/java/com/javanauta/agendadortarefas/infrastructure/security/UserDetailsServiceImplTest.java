package com.javanauta.agendadortarefas.infrastructure.security;

import com.javanauta.agendadortarefas.business.dto.UserDTO;
import com.javanauta.agendadortarefas.infrastructure.client.UserClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserClient userClient;

    @InjectMocks
    private UserDetailsServiceImpl service;

    @Test
    void loadUserDetailsShouldBuildUserFromFeignResponse() {
        UserDTO dto = new UserDTO("user@example.com", "encoded-password");
        when(userClient.findUserByEmail("user@example.com", "Bearer token")).thenReturn(dto);

        UserDetails result = service.loadUserDetails("user@example.com", "Bearer token");

        assertThat(result.getUsername()).isEqualTo("user@example.com");
        assertThat(result.getPassword()).isEqualTo("encoded-password");
        verify(userClient).findUserByEmail("user@example.com", "Bearer token");
    }
}
