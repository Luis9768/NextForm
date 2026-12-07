package com.formshq.dto.auth;

import com.formshq.domain.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateUserRequest(
        @NotBlank(message = "O nome é obrigatório")
        String name,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "Formato de e-mail inválido")
        String email,

        String password,

        @NotNull(message = "O perfil (role) é obrigatório")
        Role role,

        String department,

        List<String> allowedSectors
) {
    public CreateUserRequest(String name, String email, String password, Role role, String department) {
        this(name, email, password, role, department, null);
    }
}
