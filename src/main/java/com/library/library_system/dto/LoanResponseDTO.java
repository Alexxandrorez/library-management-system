package com.library.library_system.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanResponseDTO {

    private Long id;
    private String bookTitle;
    private String userName;
    private LocalDate loanDate;
    private LocalDate returnDate;

}

