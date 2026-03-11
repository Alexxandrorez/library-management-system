package com.library.library_system.controller;


import com.library.library_system.dto.LoanRequestDTO;
import com.library.library_system.dto.LoanResponseDTO;
import com.library.library_system.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    @Operation(summary = "Get all loans")
    public ResponseEntity<Page<LoanResponseDTO>> getAllLoans(
            @ParameterObject @PageableDefault(size = 10, sort = "loanDate") Pageable pageable) {
        return ResponseEntity.ok(loanService.getAllLoans(pageable));
    }


    @PostMapping("/borrow")
    @Operation(summary = "Borrow book")
    public ResponseEntity<LoanResponseDTO> borrow(@Valid @RequestBody LoanRequestDTO dto){
        return new ResponseEntity<>(loanService.borrowBook(dto), HttpStatus.CREATED);
    }

    @PostMapping("/return")
    @Operation(summary = "Return book")
    public ResponseEntity<Void> returnBook(@Valid @RequestBody LoanRequestDTO dto) {
        loanService.returnBook(dto);

        return ResponseEntity.noContent().build();
    }
}
