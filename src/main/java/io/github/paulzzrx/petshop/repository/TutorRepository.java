package io.github.paulzzrx.petshop.repository;

import io.github.paulzzrx.petshop.model.Tutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TutorRepository extends JpaRepository<Tutor, Long> {

    // Spring Data builds the SQL from the method name: WHERE lower(name) LIKE %?% OR phone LIKE %?%
    Page<Tutor> findByNameContainingIgnoreCaseOrPhoneContaining(String name, String phone, Pageable pageable);
}
