package com.library.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AuthorDTO {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Size(max = 500, message = "Biography must not exceed 500 characters")
    private String biography;

    private LocalDate birthDate;

    @Size(max = 50, message = "Nationality must not exceed 50 characters")
    private String nationality;
}
