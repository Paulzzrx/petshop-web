package io.github.paulzzrx.petshop.service;

import io.github.paulzzrx.petshop.dto.PetForm;
import io.github.paulzzrx.petshop.model.Pet;
import io.github.paulzzrx.petshop.model.Tutor;
import io.github.paulzzrx.petshop.repository.AppointmentRepository;
import io.github.paulzzrx.petshop.repository.PetRepository;
import io.github.paulzzrx.petshop.repository.TutorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PetService {

    public static final int PAGE_SIZE = 10;

    private final PetRepository petRepository;
    private final TutorRepository tutorRepository;
    private final AppointmentRepository appointmentRepository;

    public PetService(PetRepository petRepository, TutorRepository tutorRepository,
                      AppointmentRepository appointmentRepository) {
        this.petRepository = petRepository;
        this.tutorRepository = tutorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional(readOnly = true)
    public Page<Pet> search(String query, int page) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("name"));
        if (query == null || query.isBlank()) {
            return petRepository.findAll(pageable);
        }
        return petRepository.findByNameContainingIgnoreCase(query.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public List<Pet> findAll() {
        return petRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Pet findById(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pet not found: " + id));
    }

    @Transactional(readOnly = true)
    public long count() {
        return petRepository.count();
    }

    @Transactional
    public Pet create(PetForm form) {
        Pet pet = new Pet();
        copyFormToEntity(form, pet);
        return petRepository.save(pet);
    }

    @Transactional
    public Pet update(Long id, PetForm form) {
        Pet pet = findById(id);
        copyFormToEntity(form, pet);
        return pet;
    }

    @Transactional
    public void delete(Long id) {
        Pet pet = findById(id);
        if (appointmentRepository.countByPetId(id) > 0) {
            throw new BusinessException("This pet has appointments and cannot be deleted.");
        }
        petRepository.delete(pet);
    }

    public PetForm toForm(Pet pet) {
        PetForm form = new PetForm();
        form.setId(pet.getId());
        form.setName(pet.getName());
        form.setSpecies(pet.getSpecies());
        form.setBreed(pet.getBreed());
        form.setBirthDate(pet.getBirthDate());
        form.setWeightKg(pet.getWeightKg());
        form.setTutorId(pet.getTutor().getId());
        return form;
    }

    private void copyFormToEntity(PetForm form, Pet pet) {
        Tutor tutor = tutorRepository.findById(form.getTutorId())
                .orElseThrow(() -> new BusinessException("The selected tutor does not exist."));
        pet.setName(form.getName().trim());
        pet.setSpecies(form.getSpecies());
        pet.setBreed(form.getBreed() == null || form.getBreed().isBlank() ? null : form.getBreed().trim());
        pet.setBirthDate(form.getBirthDate());
        pet.setWeightKg(form.getWeightKg());
        pet.setTutor(tutor);
    }
}
