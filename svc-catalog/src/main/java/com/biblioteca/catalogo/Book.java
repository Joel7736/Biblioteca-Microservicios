package com.biblioteca.catalogo;

public record Book(String isbn, String title, String author, String genre,
                   Integer publicationYear, Boolean available,
                   Integer totalCopies, Integer availableCopies) {}
