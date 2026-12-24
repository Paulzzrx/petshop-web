package io.github.paulzzrx.petshop;

import io.github.paulzzrx.petshop.repository.AppUserRepository;
import io.github.paulzzrx.petshop.repository.AppointmentRepository;
import io.github.paulzzrx.petshop.repository.TutorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Starts the whole application with an in-memory database and checks that data.sql ran.
 */
@SpringBootTest
@ActiveProfiles("test")
class PetshopApplicationTests {

    @Autowired
    private AppUserRepository userRepository;
    @Autowired
    private TutorRepository tutorRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;

    @Test
    void contextLoads_andSeedDataIsInserted() {
        assertThat(userRepository.findByUsername("admin")).isPresent();
        assertThat(userRepository.findByUsername("staff")).isPresent();
        assertThat(tutorRepository.count()).isEqualTo(12);
        assertThat(appointmentRepository.count()).isEqualTo(17);
    }
}
