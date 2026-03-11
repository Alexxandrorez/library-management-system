package com.library.library_system.service;

import com.library.library_system.dto.AuthorRequestDTO;
import com.library.library_system.dto.AuthorResponseDTO;
import com.library.library_system.entity.Author;
import com.library.library_system.exception.LibraryBusinessException;
import com.library.library_system.repository.AuthorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    public Page<AuthorResponseDTO> getAll(Pageable pageable) {
        log.info("Get authors: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return authorRepository.findAll(pageable)
                .map(author -> {
                    AuthorResponseDTO dto = new AuthorResponseDTO();
                    dto.setId(author.getId());
                    dto.setFirstName(author.getFirstName());
                    dto.setLastName(author.getLastName());
                    return dto;
                });
    }

    public AuthorResponseDTO save(AuthorRequestDTO dto){
        log.info("Save author: {} {}", dto.getFirstName(), dto.getLastName());

        Author author = new Author();
        author.setFirstName(dto.getFirstName());
        author.setLastName(dto.getLastName());

        Author savedAuthor = authorRepository.save(author);
        log.info("Author saved: ID={}", savedAuthor.getId());

        AuthorResponseDTO response = new AuthorResponseDTO();
        response.setId(savedAuthor.getId());
        response.setFirstName(savedAuthor.getFirstName());
        response.setLastName(savedAuthor.getLastName());

        return response;
    }
    public void deleteAuthor(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Author with ID " + id + " not found"));

        if (author.getBookList() != null && !author.getBookList().isEmpty()) {
            throw new LibraryBusinessException("Cannot delete author");
        }

        authorRepository.delete(author);
    }
}