package com.biblioteca.prestamos;

public record Loan(String id, String isbn, String memberId, String loanDate,
                   String estimatedReturnDate, String actualReturnDate, String status) {}
