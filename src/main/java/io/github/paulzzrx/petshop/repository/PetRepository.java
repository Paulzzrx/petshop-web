package io.github.paulzzrx.petshop.repository;

import io.github.paulzzrx.petshop.model.Pet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PetRepository extends JpaRepository<Pet, Long> {

    Page<Pet> findByNameContainingIgnoreCase(String name, Pageable pageable);

    List<Pet> findAllByOrderByNameAsc();

    long countByTutorId(Long tutorId);
}
