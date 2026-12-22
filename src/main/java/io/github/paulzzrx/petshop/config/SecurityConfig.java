package io.github.paulzzrx.petshop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Who can open which page. Users come from the database (see DatabaseUserDetailsService).
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // public: login page, static files and the error page
                        .requestMatchers("/login", "/css/**", "/img/**", "/webjars/**", "/favicon.ico", "/error").permitAll()
                        // staff users, services/prices and the revenue report
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // everything else (dashboard, tutors, pets, appointments): any logged-in user
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll());
        // CSRF protection stays ON (default). Thymeleaf adds the hidden token to every th:action form.
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
