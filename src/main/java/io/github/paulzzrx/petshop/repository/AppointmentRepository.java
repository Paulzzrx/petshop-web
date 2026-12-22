package io.github.paulzzrx.petshop.repository;

import io.github.paulzzrx.petshop.model.Appointment;
import io.github.paulzzrx.petshop.model.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /** Used to block double booking: is there a non-canceled appointment at this exact slot? */
    boolean existsByStartAtAndStatusNot(LocalDateTime startAt, AppointmentStatus status);

    List<Appointment> findByStartAtBetweenOrderByStartAtAsc(LocalDateTime from, LocalDateTime to);

    Page<Appointment> findByStartAtBetween(LocalDateTime from, LocalDateTime to, Pageable pageable);

    List<Appointment> findByStatus(AppointmentStatus status);

    long countByStatus(AppointmentStatus status);

    long countByPetId(Long petId);

    long countByServiceTypeId(Long serviceTypeId);
}
