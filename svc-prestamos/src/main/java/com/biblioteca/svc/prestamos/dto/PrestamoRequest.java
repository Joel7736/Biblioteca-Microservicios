package com.biblioteca.svc.prestamos.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PrestamoRequest {
    @NotBlank(message = "El ISBN es obligatorio")
    private String isbn;

    @NotBlank(message = "El miembro es obligatorio")
    private String miembroId;
}
