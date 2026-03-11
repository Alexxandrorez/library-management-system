package com.library.library_system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.library_system.entity.Author;
import com.library.library_system.repository.AuthorRepository;
import org.springframework.http.MediaType;
import com.library.library_system.dto.LoanRequestDTO;
import com.library.library_system.entity.Book;
import com.library.library_system.entity.User;
import com.library.library_system.repository.BookRepository;
import com.library.library_system.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper=new ObjectMapper();

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Test
    void borrowBook_Created() throws Exception {
        Author author = new Author();
        author.setFirstName("Ernest");
        author.setLastName("Hemingway");
        author = authorRepository.save(author);

        Book book=new Book();
        book.setTitle("Sea");
        book.setAuthor(author);
        book.setAvailable(true);
        book.setIsbn("978-3-16-148410-0");
        book=bookRepository.save(book);

        User user = new User();
        user.setFirstName("Oleksandr");
        user.setLastName("Rez");
        user.setEmail("oleksandr.rez@gmail.com");
        user = userRepository.save(user);

        LoanRequestDTO requestDTO=new LoanRequestDTO(book.getId(),user.getId());


        mockMvc.perform(post("/api/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated());

    }

}