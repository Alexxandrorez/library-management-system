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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class LoanServiceTest {


    @Mock
    private LoanRepository loanRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private LoanService loanService;

    @Test
    void shouldCreateLoanSuccessfully() {
        Long bookId = 12L;
        Long userId = 12L;

        LoanRequestDTO requestDTO = new LoanRequestDTO(bookId, userId);

        Book book = new Book();
        book.setId(bookId);
        book.setTitle("Sea");
        book.setAvailable(true);

        User user = new User();

        user.setId(userId);
        user.setFirstName("Oleksandr");
        user.setLastName("Rez");

        when(loanRepository.findByBookIdAndReturnDateIsNull(bookId)).thenReturn(Optional.empty());
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));


        when(loanRepository.save(any(Loan.class)))
                .thenAnswer(i -> i.getArguments()[0]);

        LoanResponseDTO result = loanService.borrowBook(requestDTO);

        assertNotNull(result);
        assertEquals("Sea", result.getBookTitle());
        assertFalse(book.isAvailable());

        verify(bookRepository, times(1)).save(book);
        verify(loanRepository, times(1)).save(any(Loan.class));
    }

    @Test
    void shouldFailWhenBookIsTaken() {
        Long bookId = 12L;
        LoanRequestDTO requestDTO = new LoanRequestDTO(bookId, 1L);

        when(loanRepository.findByBookIdAndReturnDateIsNull(bookId))
                .thenReturn(Optional.of(new Loan()));

        assertThrows(LibraryBusinessException.class, () -> loanService.borrowBook(requestDTO));

        verify(loanRepository, never()).save(any(Loan.class));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void shouldFailWhenBookNotFound(){
        Long bookId=99L;

        LoanRequestDTO requestDTO = new LoanRequestDTO(bookId,1L);

        when(loanRepository.findByBookIdAndReturnDateIsNull(bookId)).thenReturn(Optional.empty());
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,()->loanService.borrowBook(requestDTO));
        verify(loanRepository, never()).save(any(Loan.class));
        verify(bookRepository,never()).save(any(Book.class));
    }

    @Test
    void shouldReturnBookSuccessfully() {
        Long bookId = 12L;
        Long userId = 12L;

        LoanRequestDTO requestDTO = new LoanRequestDTO(bookId, userId);

        Book book = new Book();
        book.setId(bookId);
        book.setAvailable(false);

        Loan activeLoan = new Loan();
        activeLoan.setBook(book);
        activeLoan.setReturnDate(null);

        when(loanRepository.findByBookIdAndUserIdAndReturnDateIsNull(bookId, userId))
                .thenReturn(Optional.of(activeLoan));

        when(loanRepository.save(any(Loan.class))).thenAnswer(i -> i.getArguments()[0]);

        loanService.returnBook(requestDTO);

        assertTrue(book.isAvailable());
        assertNotNull(activeLoan.getReturnDate());

        verify(bookRepository).save(book);
        verify(loanRepository).save(activeLoan);
    }
}
