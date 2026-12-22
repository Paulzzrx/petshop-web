package io.github.paulzzrx.petshop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * What the tutor form sends. Kept separate from the entity so the page can only change these fields.
 */
public class TutorForm {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must have at most 100 characters")
    private String name;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "[0-9()+\\- ]{8,20}", message = "Phone must have 8-20 digits, spaces, (), + or -")
    private String phone;

    @Email(message = "Enter a valid email")
    @Size(max = 120, message = "Email must have at most 120 characters")
    private String email;

    @Size(max = 200, message = "Address must have at most 200 characters")
    private String address;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
