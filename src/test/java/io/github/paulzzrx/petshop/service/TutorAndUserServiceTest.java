package io.github.paulzzrx.petshop.service;

import io.github.paulzzrx.petshop.dto.UserForm;
import io.github.paulzzrx.petshop.model.AppUser;
import io.github.paulzzrx.petshop.model.Role;
import io.github.paulzzrx.petshop.model.Tutor;
import io.github.paulzzrx.petshop.repository.AppUserRepository;
import io.github.paulzzrx.petshop.repository.PetRepository;
import io.github.paulzzrx.petshop.repository.TutorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Smaller rules from the tutor and user services.
 */
@ExtendWith(MockitoExtension.class)
class TutorAndUserServiceTest {

    @Mock
    private TutorRepository tutorRepository;
    @Mock
    private PetRepository petRepository;
    @Mock
    private AppUserRepository userRepository;

    @Test
    void deleteTutor_withPets_throwsAndKeepsTutor() {
        TutorService tutorService = new TutorService(tutorRepository, petRepository);
        Tutor ana = new Tutor();
        ana.setId(1L);
        when(tutorRepository.findById(1L)).thenReturn(Optional.of(ana));
        when(petRepository.countByTutorId(1L)).thenReturn(2L);

        assertThatThrownBy(() -> tutorService.delete(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("still has pets");
        verify(tutorRepository, never()).delete(any());
    }

    @Test
    void createUser_storesBcryptHashNotPlainPassword() {
        UserService userService = new UserService(userRepository, new BCryptPasswordEncoder());
        when(userRepository.existsByUsernameIgnoreCase("maria")).thenReturn(false);
        when(userRepository.save(any(AppUser.class))).thenAnswer(call -> call.getArgument(0));

        UserForm form = new UserForm();
        form.setUsername("maria");
        form.setPassword("secret-pass");
        form.setRole(Role.STAFF);
        AppUser saved = userService.create(form);

        assertThat(saved.getPassword()).isNotEqualTo("secret-pass").startsWith("$2a$");
        assertThat(new BCryptPasswordEncoder().matches("secret-pass", saved.getPassword())).isTrue();
    }

    @Test
    void toggleEnabled_ownAccount_throws() {
        UserService userService = new UserService(userRepository, new BCryptPasswordEncoder());
        AppUser admin = new AppUser();
        admin.setId(1L);
        admin.setUsername("admin");
        admin.setEnabled(true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> userService.toggleEnabled(1L, "admin"))
                .isInstanceOf(BusinessException.class);
        assertThat(admin.isEnabled()).isTrue();
    }
}
