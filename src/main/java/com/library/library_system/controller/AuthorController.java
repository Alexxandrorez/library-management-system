package com.library.library_system.controller;

import com.library.library_system.dto.AuthorRequestDTO;
import com.library.library_system.dto.AuthorResponseDTO;
import com.library.library_system.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @GetMapping
    @Operation(summary = "Get all authors")
    public ResponseEntity<Page<AuthorResponseDTO>> getAll(
            @ParameterObject @PageableDefault(size = 20, sort = {"firstName"}) Pageable pageable){
        return ResponseEntity.ok(authorService.getAll(pageable));
    }

    @PostMapping
    @Operation(summary = "Create author")
    public ResponseEntity<AuthorResponseDTO> create(@Valid @RequestBody AuthorRequestDTO dto) {
        return new ResponseEntity<>(authorService.save(dto), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete author by ID")
    public ResponseEntity<Void> deleteAuthor(@PathVariable Long id) {
        authorService.deleteAuthor(id);

        return ResponseEntity.noContent().build();
    }
}
