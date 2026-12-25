package edu.unam.springsecurity.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewContactTypeDTO(@NotBlank @Size(max = 50) String name) {
}
