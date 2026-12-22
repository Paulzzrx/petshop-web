package io.github.paulzzrx.petshop.service;

import io.github.paulzzrx.petshop.dto.ServiceTypeForm;
import io.github.paulzzrx.petshop.model.ServiceType;
import io.github.paulzzrx.petshop.repository.AppointmentRepository;
import io.github.paulzzrx.petshop.repository.ServiceTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceTypeService {

    private final ServiceTypeRepository serviceTypeRepository;
    private final AppointmentRepository appointmentRepository;

    public ServiceTypeService(ServiceTypeRepository serviceTypeRepository,
                              AppointmentRepository appointmentRepository) {
        this.serviceTypeRepository = serviceTypeRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional(readOnly = true)
    public List<ServiceType> findAll() {
        return serviceTypeRepository.findAllByOrderByNameAsc();
    }

    /** Only active services appear in the booking form. */
    @Transactional(readOnly = true)
    public List<ServiceType> findActive() {
        return serviceTypeRepository.findByActiveTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public ServiceType findById(Long id) {
        return serviceTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Service not found: " + id));
    }

    @Transactional
    public ServiceType create(ServiceTypeForm form) {
        if (serviceTypeRepository.existsByNameIgnoreCase(form.getName().trim())) {
            throw new BusinessException("A service with this name already exists.");
        }
        ServiceType serviceType = new ServiceType();
        copyFormToEntity(form, serviceType);
        return serviceTypeRepository.save(serviceType);
    }

    @Transactional
    public ServiceType update(Long id, ServiceTypeForm form) {
        ServiceType serviceType = findById(id);
        if (serviceTypeRepository.existsByNameIgnoreCaseAndIdNot(form.getName().trim(), id)) {
            throw new BusinessException("A service with this name already exists.");
        }
        copyFormToEntity(form, serviceType);
        return serviceType;
    }

    @Transactional
    public void delete(Long id) {
        ServiceType serviceType = findById(id);
        if (appointmentRepository.countByServiceTypeId(id) > 0) {
            throw new BusinessException("This service has appointments. Deactivate it instead of deleting.");
        }
        serviceTypeRepository.delete(serviceType);
    }

    public ServiceTypeForm toForm(ServiceType serviceType) {
        ServiceTypeForm form = new ServiceTypeForm();
        form.setId(serviceType.getId());
        form.setName(serviceType.getName());
        form.setDescription(serviceType.getDescription());
        form.setPrice(serviceType.getPrice());
        form.setDurationMinutes(serviceType.getDurationMinutes());
        form.setActive(serviceType.isActive());
        return form;
    }

    private void copyFormToEntity(ServiceTypeForm form, ServiceType serviceType) {
        serviceType.setName(form.getName().trim());
        serviceType.setDescription(form.getDescription() == null || form.getDescription().isBlank()
                ? null : form.getDescription().trim());
        serviceType.setPrice(form.getPrice());
        serviceType.setDurationMinutes(form.getDurationMinutes());
        serviceType.setActive(form.isActive());
    }
}
