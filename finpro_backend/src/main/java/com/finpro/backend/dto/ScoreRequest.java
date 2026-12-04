package com.finpro.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ScoreRequest(
        @NotBlank(message = "playerName wajib diisi")
        @Size(max = 50, message = "playerName maksimal 50 karakter")
        String playerName,

        @Min(value = 0, message = "goals tidak boleh negatif") int goals,

        @Min(value = 0, message = "assists tidak boleh negatif") int assists) {
}
