package com.library.library_system.service;

import com.library.library_system.dto.BookRequestDTO;
import com.library.library_system.dto.BookResponseDTO;
import com.library.library_system.entity.Author;
import com.library.library_system.entity.Book;
import com.library.library_system.entity.Category;
import com.library.library_system.exception.ResourceNotFoundException;
import com.library.library_system.repository.AuthorRepository;
import com.library.library_system.repository.BookRepository;
import com.library.library_system.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;

    @Autowired
    public BookService(BookRepository bookRepository, AuthorRepository authorRepository, CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
    }

    public Page<BookResponseDTO> getAllBooks(Pageable pageable) {
        log.info("Get books: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return bookRepository.findAll(pageable).map(this::mapToResponseDTO);
    }

    public BookResponseDTO createBook(BookRequestDTO dto) {
        log.info("Create book: '{}'", dto.getTitle());

        Author author = authorRepository.findById(dto.getAuthorId())
                .orElseThrow(() -> {
                    log.error("Author not found: ID={}", dto.getAuthorId());
                    return new ResourceNotFoundException("Author not found: " + dto.getAuthorId());
                });

        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setAuthor(author);
        book.setAvailable(true);
        book.setIsbn(dto.getIsbn());

        List<Category> categoriesList = categoryRepository.findAllById(dto.getCategoryIds());
        book.setCategories(categoriesList);

        Book savedBook = bookRepository.save(book);
        log.info("Book created: ID={}", savedBook.getId());

        return mapToResponseDTO(savedBook);
    }

    public List<BookResponseDTO> searchByTitle(String title) {
        log.info("Search book: title='{}'", title);
        return bookRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    private BookResponseDTO mapToResponseDTO(Book book) {
        BookResponseDTO response = new BookResponseDTO();
        response.setId(book.getId());
        response.setTitle(book.getTitle());
        response.setIsbn(book.getIsbn());
        response.setAvailable(book.isAvailable());

        if (book.getAuthor() != null) {
            response.setAuthorFirstName(book.getAuthor().getFirstName());
            response.setAuthorLastName(book.getAuthor().getLastName());
        }

        if (book.getCategories() != null) {
            response.setCategoryNames(book.getCategories().stream().map(Category::getName).toList());
        }
        return response;
    }

    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book with ID " + id + " not found"));

        if (!book.isAvailable()) {
            throw new IllegalStateException("Cannot delete book");
        }

        bookRepository.delete(book);
    }
}