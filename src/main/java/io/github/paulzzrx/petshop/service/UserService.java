package io.github.paulzzrx.petshop.service;

import io.github.paulzzrx.petshop.dto.UserForm;
import io.github.paulzzrx.petshop.model.AppUser;
import io.github.paulzzrx.petshop.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<AppUser> findAll() {
        return userRepository.findAllByOrderByUsernameAsc();
    }

    @Transactional
    public AppUser create(UserForm form) {
        String username = form.getUsername().trim();
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BusinessException("This username is already taken.");
        }
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(form.getPassword())); // store only the BCrypt hash
        user.setRole(form.getRole());
        user.setEnabled(true);
        return userRepository.save(user);
    }

    /** Enables or disables a login. You cannot disable your own account (you would lock yourself out). */
    @Transactional
    public AppUser toggleEnabled(Long id, String currentUsername) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
        if (user.getUsername().equals(currentUsername)) {
            throw new BusinessException("You cannot disable your own account.");
        }
        user.setEnabled(!user.isEnabled());
        return user;
    }
}
