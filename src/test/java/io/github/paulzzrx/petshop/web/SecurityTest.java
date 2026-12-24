package io.github.paulzzrx.petshop.web;

import io.github.paulzzrx.petshop.config.SecurityConfig;
import io.github.paulzzrx.petshop.controller.DashboardController;
import io.github.paulzzrx.petshop.controller.LoginController;
import io.github.paulzzrx.petshop.controller.TutorController;
import io.github.paulzzrx.petshop.controller.admin.ServiceTypeController;
import io.github.paulzzrx.petshop.service.AppointmentService;
import io.github.paulzzrx.petshop.service.PetService;
import io.github.paulzzrx.petshop.service.ServiceTypeService;
import io.github.paulzzrx.petshop.service.TutorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks the rules in SecurityConfig: who is redirected to login, who gets 403.
 * @WebMvcTest starts only the web layer; services are mocks.
 */
@WebMvcTest({LoginController.class, DashboardController.class, TutorController.class, ServiceTypeController.class})
@Import(SecurityConfig.class)
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserDetailsService userDetailsService;
    @MockitoBean
    private TutorService tutorService;
    @MockitoBean
    private PetService petService;
    @MockitoBean
    private AppointmentService appointmentService;
    @MockitoBean
    private ServiceTypeService serviceTypeService;

    @Test
    void anonymousUser_isRedirectedToLoginPage() throws Exception {
        mockMvc.perform(get("/tutors"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void loginPage_isPublic() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void staff_getsForbiddenOnAdminPages() throws Exception {
        mockMvc.perform(get("/admin/services").with(user("staff").roles("STAFF")))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void admin_canOpenAdminPages() throws Exception {
        mockMvc.perform(get("/admin/services")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void staff_canOpenTutorsAndDashboard() throws Exception {
        when(tutorService.search(anyString(), anyInt())).thenReturn(Page.empty());

        mockMvc.perform(get("/tutors")).andExpect(status().isOk());
        mockMvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void postWithoutCsrfToken_isRejected() throws Exception {
        mockMvc.perform(post("/tutors").param("name", "Ana").param("phone", "11987654321"))
                .andExpect(status().isForbidden());
    }

    @Test
    void formLogin_withRightPassword_authenticatesAndGoesToDashboard() throws Exception {
        when(userDetailsService.loadUserByUsername("staff")).thenReturn(User.withUsername("staff")
                .password(new BCryptPasswordEncoder().encode("staff123")).roles("STAFF").build());

        mockMvc.perform(formLogin("/login").user("staff").password("staff123"))
                .andExpect(authenticated().withRoles("STAFF"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void formLogin_withWrongPassword_goesBackToLoginWithError() throws Exception {
        when(userDetailsService.loadUserByUsername("staff")).thenReturn(User.withUsername("staff")
                .password(new BCryptPasswordEncoder().encode("staff123")).roles("STAFF").build());

        mockMvc.perform(post("/login").with(csrf()).param("username", "staff").param("password", "wrong"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }
}
