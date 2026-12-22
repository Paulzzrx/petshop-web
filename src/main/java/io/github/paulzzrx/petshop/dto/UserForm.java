package io.github.paulzzrx.petshop.dto;

import io.github.paulzzrx.petshop.model.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserForm {

    @NotBlank(message = "Username is required")
    @Pattern(regexp = "[a-z0-9._]{3,40}", message = "Use 3-40 lowercase letters, digits, dots or underscores")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must have 8-72 characters")
    private String password;

    @NotNull(message = "Choose a role")
    private Role role = Role.STAFF;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
