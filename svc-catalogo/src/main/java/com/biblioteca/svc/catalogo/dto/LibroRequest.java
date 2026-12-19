package com.biblioteca.svc.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LibroRequest {
    @NotBlank(message = "El ISBN es obligatorio")
    private String isbn;

    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    @NotBlank(message = "El autor es obligatorio")
    private String autor;

    @NotBlank(message = "El género es obligatorio")
    private String genero;

    @NotNull(message = "El año de publicación es obligatorio")
    private Integer anioPublicacion;

    @NotNull(message = "La cantidad de copias es obligatoria")
    private Integer copiasTotales;
}
