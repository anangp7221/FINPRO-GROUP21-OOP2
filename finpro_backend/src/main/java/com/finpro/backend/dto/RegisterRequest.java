package com.finpro.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "username wajib diisi")
        @Size(min = 3, max = 30, message = "username harus 3-30 karakter")
        @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "username hanya boleh huruf, angka, dan underscore")
        String username,

        @NotBlank(message = "password wajib diisi")
        @Size(min = 6, max = 72, message = "password harus 6-72 karakter")
        String password) {
}
