package io.github.paulzzrx.petshop.web;

import io.github.paulzzrx.petshop.config.SecurityConfig;
import io.github.paulzzrx.petshop.controller.AppointmentController;
import io.github.paulzzrx.petshop.controller.TutorController;
import io.github.paulzzrx.petshop.dto.AppointmentForm;
import io.github.paulzzrx.petshop.dto.TutorForm;
import io.github.paulzzrx.petshop.model.Tutor;
import io.github.paulzzrx.petshop.service.AppointmentService;
import io.github.paulzzrx.petshop.service.BusinessException;
import io.github.paulzzrx.petshop.service.PetService;
import io.github.paulzzrx.petshop.service.ServiceTypeService;
import io.github.paulzzrx.petshop.service.TutorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Form submit flow: invalid data shows the form again with errors, valid data redirects with a flash message.
 */
@WebMvcTest({TutorController.class, AppointmentController.class})
@Import(SecurityConfig.class)
@WithMockUser(username = "staff", roles = "STAFF")
class FormValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserDetailsService userDetailsService;
    @MockitoBean
    private TutorService tutorService;
    @MockitoBean
    private AppointmentService appointmentService;
    @MockitoBean
    private PetService petService;
    @MockitoBean
    private ServiceTypeService serviceTypeService;

    @Test
    void createTutor_withBlankFields_showsFormWithFieldErrors() throws Exception {
        mockMvc.perform(post("/tutors").with(csrf())
                        .param("name", "")
                        .param("phone", "abc")
                        .param("email", "not-an-email"))
                .andExpect(status().isOk())
                .andExpect(view().name("tutors/form"))
                .andExpect(model().attributeHasFieldErrors("tutorForm", "name", "phone", "email"))
                .andExpect(content().string(containsString("Name is required")));

        verify(tutorService, never()).create(any());
    }

    @Test
    void createTutor_withValidData_redirectsWithFlashMessage() throws Exception {
        Tutor saved = new Tutor();
        saved.setId(7L);
        saved.setName("Ana Souza");
        when(tutorService.create(any(TutorForm.class))).thenReturn(saved);

        mockMvc.perform(post("/tutors").with(csrf())
                        .param("name", "Ana Souza")
                        .param("phone", "(11) 98765-4321")
                        .param("email", "ana@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tutors/7"))
                .andExpect(flash().attribute("success", "Tutor Ana Souza created."));
    }

    @Test
    void bookAppointment_withMissingFields_showsFieldErrors() throws Exception {
        mockMvc.perform(post("/appointments").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("appointments/form"))
                .andExpect(model().attributeHasFieldErrors("appointmentForm", "petId", "serviceTypeId", "date", "time"));
    }

    @Test
    void bookAppointment_slotTaken_showsBusinessErrorOnForm() throws Exception {
        when(appointmentService.book(any(AppointmentForm.class)))
                .thenThrow(new BusinessException("This time slot is already booked. Please choose another time."));

        mockMvc.perform(post("/appointments").with(csrf())
                        .param("petId", "1")
                        .param("serviceTypeId", "2")
                        .param("date", "2030-01-15")
                        .param("time", "10:00"))
                .andExpect(status().isOk())
                .andExpect(view().name("appointments/form"))
                .andExpect(model().attributeHasErrors("appointmentForm"))
                .andExpect(content().string(containsString("already booked")));
    }
}
