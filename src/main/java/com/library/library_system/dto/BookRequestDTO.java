package com.library.library_system.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookRequestDTO {

    @NotBlank(message = "Title is required and cant be empty")
    private String title;

    @Schema(example = "1")
    @NotBlank(message = "ISBN is required")
    private String isbn;

    @Schema(example = "1")
    @NotNull(message = "Author ID is required")
    @Positive(message = "Author ID must be a positive number")
    private Long authorId;

    @Schema(example = "[1,2]")
    @NotEmpty(message = "At least one category ID must be added")
    private List<Long> categoryIds;
}