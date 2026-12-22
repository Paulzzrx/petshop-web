package io.github.paulzzrx.petshop.service;

import io.github.paulzzrx.petshop.dto.TutorForm;
import io.github.paulzzrx.petshop.model.Tutor;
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
public class TutorService {

    public static final int PAGE_SIZE = 10;

    private final TutorRepository tutorRepository;
    private final PetRepository petRepository;

    public TutorService(TutorRepository tutorRepository, PetRepository petRepository) {
        this.tutorRepository = tutorRepository;
        this.petRepository = petRepository;
    }

    /** Search by name or phone; an empty search returns everyone. Pages start at 0. */
    @Transactional(readOnly = true)
    public Page<Tutor> search(String query, int page) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("name"));
        if (query == null || query.isBlank()) {
            return tutorRepository.findAll(pageable);
        }
        String term = query.trim();
        return tutorRepository.findByNameContainingIgnoreCaseOrPhoneContaining(term, term, pageable);
    }

    @Transactional(readOnly = true)
    public List<Tutor> findAll() {
        return tutorRepository.findAll(Sort.by("name"));
    }

    @Transactional(readOnly = true)
    public Tutor findById(Long id) {
        return tutorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tutor not found: " + id));
    }

    @Transactional(readOnly = true)
    public long count() {
        return tutorRepository.count();
    }

    @Transactional
    public Tutor create(TutorForm form) {
        Tutor tutor = new Tutor();
        copyFormToEntity(form, tutor);
        return tutorRepository.save(tutor);
    }

    @Transactional
    public Tutor update(Long id, TutorForm form) {
        Tutor tutor = findById(id);
        copyFormToEntity(form, tutor);
        return tutor; // managed entity: JPA saves the changes when the transaction commits
    }

    @Transactional
    public void delete(Long id) {
        Tutor tutor = findById(id);
        if (petRepository.countByTutorId(id) > 0) {
            throw new BusinessException("This tutor still has pets. Remove the pets first.");
        }
        tutorRepository.delete(tutor);
    }

    public TutorForm toForm(Tutor tutor) {
        TutorForm form = new TutorForm();
        form.setId(tutor.getId());
        form.setName(tutor.getName());
        form.setPhone(tutor.getPhone());
        form.setEmail(tutor.getEmail());
        form.setAddress(tutor.getAddress());
        return form;
    }

    private void copyFormToEntity(TutorForm form, Tutor tutor) {
        tutor.setName(form.getName().trim());
        tutor.setPhone(form.getPhone().trim());
        tutor.setEmail(blankToNull(form.getEmail()));
        tutor.setAddress(blankToNull(form.getAddress()));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
