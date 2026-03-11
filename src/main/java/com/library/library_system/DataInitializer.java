package com.library.library_system;

import com.library.library_system.entity.Author;
import com.library.library_system.entity.Book;
import com.library.library_system.entity.Category;
import com.library.library_system.entity.User;
import com.library.library_system.repository.AuthorRepository;
import com.library.library_system.repository.BookRepository;
import com.library.library_system.repository.CategoryRepository;
import com.library.library_system.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Autowired
    public DataInitializer(BookRepository bookRepository,
                           AuthorRepository authorRepository,
                           UserRepository userRepository,
                           CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        log.info("Starting data initialization...");

        if (userRepository.count() == 0) {
            User user = new User();
            user.setFirstName("Admin");
            user.setLastName("Library");
            user.setEmail("admin@library.com");
            userRepository.save(user);
        }

        if (categoryRepository.count() == 0) {
            createCategory("Fiction");
            createCategory("Classic");
            createCategory("Horror");
            createCategory("Fantasy");
            createCategory("Dystopian");
            createCategory("Drama");
            log.info("Categories initialized");
        }

        if (bookRepository.count() == 0) {
            Author shevchenko = createAuthor("Taras", "Shevchenko");
            Author franko = createAuthor("Ivan", "Franko");
            Author ukrainka = createAuthor("Lesya", "Ukrainka");
            Author king = createAuthor("Stephen", "King");
            Author rowling = createAuthor("Joanne", "Rowling");
            Author orwell = createAuthor("George", "Orwell");

            Category classic = categoryRepository.findByName("Classic").orElse(null);
            Category horror = categoryRepository.findByName("Horror").orElse(null);
            Category fantasy = categoryRepository.findByName("Fantasy").orElse(null);
            Category dystopian = categoryRepository.findByName("Dystopian").orElse(null);

            createBook("Kobzar", shevchenko, "ISBN-001", List.of(classic));
            createBook("Haydamaky", shevchenko, "ISBN-002", List.of(classic));
            createBook("Zakhar Berkut", franko, "ISBN-003", List.of(classic));
            createBook("Lisova Pisnya", ukrainka, "ISBN-004", List.of(classic));
            createBook("It", king, "ISBN-005", List.of(horror));
            createBook("Harry Potter", rowling, "ISBN-006", List.of(fantasy));
            createBook("1984", orwell, "ISBN-007", List.of(dystopian));

            log.info("Database populated: authors, categories and books added");
        }
    }

    private Author createAuthor(String firstName, String lastName) {
        Author author = new Author();
        author.setFirstName(firstName);
        author.setLastName(lastName);
        return authorRepository.save(author);
    }

    private void createCategory(String name) {
        Category category = new Category();
        category.setName(name);
        categoryRepository.save(category);
    }
    private void createBook(String title, Author author, String isbn, List<Category> categories) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setAvailable(true);
        book.setCategories(categories);
        bookRepository.save(book);
    }

}