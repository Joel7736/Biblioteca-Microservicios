package com.biblioteca.miembros;

public record Member(String id, String name, String email, String memberType,
                     String registrationDate, Integer activeLoans) {}
