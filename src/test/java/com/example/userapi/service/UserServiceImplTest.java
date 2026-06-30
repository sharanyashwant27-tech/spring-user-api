package com.example.userapi.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.userapi.domain.Role;
import com.example.userapi.domain.User;
import com.example.userapi.dto.AdminCreateUserRequest;
import com.example.userapi.dto.AdminUpdateUserRequest;
import com.example.userapi.dto.ChangePasswordRequest;
import com.example.userapi.exception.DuplicateEmailException;
import com.example.userapi.exception.InvalidCredentialsException;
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
    private UserFactory userFactory;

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
        when(userFactory.createUser(anyString(), anyString(), anyString(), anyString(), eq(Role.USER)))
                .thenThrow(new DuplicateEmailException("ada@example.com"));

        assertThatThrownBy(() -> userService.create(new AdminCreateUserRequest(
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
        User user = new User("Ada", "Lovelace", "ada@example.com", "encoded-password");
        when(userFactory.createUser("Ada", "Lovelace", "ada@example.com", "password123", Role.USER))
                .thenReturn(user);

        var response = userService.create(new AdminCreateUserRequest(
                "Ada",
                "Lovelace",
                "ada@example.com",
                "password123",
                Role.USER
        ));

        assertThat(response.firstName()).isEqualTo("Ada");
        assertThat(response.lastName()).isEqualTo("Lovelace");
        verify(userFactory).createUser("Ada", "Lovelace", "ada@example.com", "password123", Role.USER);
    }

    @Test
    void update_whenMissing_throwsNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.update(1L, new AdminUpdateUserRequest(
                "Ada",
                "Lovelace",
                "ada@example.com",
                Role.USER
        )))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void changePassword_withWrongCurrentPassword_throwsUnauthorized() {
        User user = new User("Ada", "Lovelace", "ada@example.com", "encoded-password");
        when(userRepository.findByEmail("ada@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded-password")).thenReturn(false);

        assertThatThrownBy(() -> userService.changePassword(
                "ada@example.com",
                new ChangePasswordRequest("wrong", "newpassword123")
        )).isInstanceOf(InvalidCredentialsException.class);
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
