package com.library.library_system.service;

import com.library.library_system.dto.LoanRequestDTO;
import com.library.library_system.dto.LoanResponseDTO;
import com.library.library_system.entity.Book;
import com.library.library_system.entity.Loan;
import com.library.library_system.entity.User;
import com.library.library_system.exception.LibraryBusinessException;
import com.library.library_system.exception.ResourceNotFoundException;
import com.library.library_system.repository.BookRepository;
import com.library.library_system.repository.LoanRepository;
import com.library.library_system.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Slf4j
@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public LoanService(LoanRepository loanRepository, UserRepository userRepository, BookRepository bookRepository) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    public Page<LoanResponseDTO> getAllLoans(Pageable pageable) {
        log.info("Get loans: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return loanRepository.findAll(pageable).map(this::mapToResponseDTO);
    }

    @Transactional
    public LoanResponseDTO borrowBook(LoanRequestDTO dto) {
        log.info("Borrow book: bookID={}, userID={}", dto.getBookId(), dto.getUserId());

        if (loanRepository.findByBookIdAndReturnDateIsNull(dto.getBookId()).isPresent()) {
            log.warn("Borrow failed: bookID={} taken", dto.getBookId());
            throw new LibraryBusinessException("Book is borrowed");
        }

        Book book = bookRepository.findById(dto.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        book.setAvailable(false);
        bookRepository.save(book);

        Loan loan = new Loan();
        loan.setBook(book);
        loan.setUser(user);
        loan.setLoanDate(LocalDate.now());

        Loan savedLoan = loanRepository.save(loan);

        log.info("Loan created: ID={}", savedLoan.getId());

        return mapToResponseDTO(savedLoan);
    }

    @Transactional
    public void returnBook(LoanRequestDTO dto) {
        log.info("Return book: bookID={}, userID={}", dto.getBookId(), dto.getUserId());

        Loan loan = loanRepository.findByBookIdAndUserIdAndReturnDateIsNull(dto.getBookId(), dto.getUserId())
                .orElseThrow(() -> {
                    log.error("Return failed: no loan for bookID={}", dto.getBookId());
                    return new LibraryBusinessException("Active loan not found");
                });

        loan.setReturnDate(LocalDate.now());

        Book book = loan.getBook();
        book.setAvailable(true);

        bookRepository.save(book);
        loanRepository.save(loan);

        log.info("Book returned: bookID={}", dto.getBookId());
    }

    private LoanResponseDTO mapToResponseDTO(Loan loan) {
        LoanResponseDTO response = new LoanResponseDTO();

        response.setId(loan.getId());
        response.setBookTitle(loan.getBook().getTitle());
        response.setLoanDate(loan.getLoanDate());
        response.setUserName(loan.getUser().getFirstName() + " " + loan.getUser().getLastName());
        response.setReturnDate(loan.getReturnDate());
        return response;
    }
}