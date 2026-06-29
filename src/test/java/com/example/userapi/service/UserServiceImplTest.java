package com.example.userapi.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.userapi.domain.User;
import com.example.userapi.domain.Role;
import com.example.userapi.dto.CreateUserRequest;
import com.example.userapi.dto.UpdateUserRequest;
import com.example.userapi.exception.DuplicateEmailException;
import com.example.userapi.exception.ResourceNotFoundException;
import com.example.userapi.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void findAll_returnsMappedUsers() {
        User user = new User("Ada", "Lovelace", "ada@example.com", "encoded-password");
        when(userRepository.findAll()).thenReturn(List.of(user));

        assertThat(userService.findAll())
                .hasSize(1)
                .first()
                .satisfies(response -> {
                    assertThat(response.firstName()).isEqualTo("Ada");
                    assertThat(response.lastName()).isEqualTo("Lovelace");
                    assertThat(response.email()).isEqualTo("ada@example.com");
                });
    }

    @Test
    void findById_whenMissing_throwsNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_whenEmailExists_throwsConflict() {
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.create(new CreateUserRequest(
                "Ada",
                "Lovelace",
                "ada@example.com",
                "password123",
                Role.USER
        )))
                .isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    void create_persistsUser() {
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = userService.create(new CreateUserRequest(
                "Ada",
                "Lovelace",
                "ada@example.com",
                "password123",
                Role.USER
        ));

        assertThat(response.firstName()).isEqualTo("Ada");
        assertThat(response.lastName()).isEqualTo("Lovelace");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void update_whenMissing_throwsNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.update(1L, new UpdateUserRequest(
                "Ada",
                "Lovelace",
                "ada@example.com",
                "password123"
        )))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_whenMissing_throwsNotFound() {
        when(userRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> userService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(userRepository, never()).deleteById(anyLong());
    }

    @Test
    void delete_whenExists_removesUser() {
        when(userRepository.existsById(1L)).thenReturn(true);

        userService.delete(1L);

        verify(userRepository).deleteById(1L);
    }
}
