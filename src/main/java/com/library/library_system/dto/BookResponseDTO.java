package com.library.library_system.dto;

import java.util.List;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookResponseDTO {

    private Long id;
    private String title;
    private String isbn;
    private boolean available;
    private String authorFirstName;
    private String authorLastName;
    private List<String> categoryNames;

}