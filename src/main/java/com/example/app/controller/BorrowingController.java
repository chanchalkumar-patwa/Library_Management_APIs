package com.example.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.app.dto.LibraryDTO.BorrowRequest;
import com.example.app.dto.LibraryDTO.BorrowingResponse;
import com.example.app.service.BorrowingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/borrowings")
@RequiredArgsConstructor
@Tag(name = "Borrowing Management", description = "APIs for managing book borrowing and returns")
public class BorrowingController {
    
    private final BorrowingService borrowingService;
    
    public BorrowingController(BorrowingService borrowingService) {
		super();
		this.borrowingService = borrowingService;
	}

	@PostMapping("/borrow")
    @Operation(summary = "Borrow a book", description = "Create a new borrowing record and decrease available copies")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Book borrowed successfully"),
        @ApiResponse(responseCode = "400", description = "Book not available or invalid request"),
        @ApiResponse(responseCode = "404", description = "Book or Member not found")
    })
    public ResponseEntity<BorrowingResponse> borrowBook(@Valid @RequestBody BorrowRequest request) {
        BorrowingResponse response = borrowingService.borrowBook(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}/return")
    @Operation(summary = "Return a book", description = "Mark a book as returned and increase available copies")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Book returned successfully"),
        @ApiResponse(responseCode = "400", description = "Book already returned"),
        @ApiResponse(responseCode = "404", description = "Borrowing record not found")
    })
    public ResponseEntity<BorrowingResponse> returnBook(
            @Parameter(description = "Borrowing record ID") @PathVariable Long id) {
        BorrowingResponse response = borrowingService.returnBook(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/member/{memberId}")
    @Operation(summary = "Get all borrowings by member", description = "Retrieve complete borrowing history for a member")
    @ApiResponse(responseCode = "200", description = "Borrowing history retrieved")
    public ResponseEntity<List<BorrowingResponse>> getAllBorrowedBooksByMember(
            @Parameter(description = "Member ID") @PathVariable Long memberId) {
        List<BorrowingResponse> borrowings = borrowingService.getAllBorrowedBooksByMember(memberId);
        return ResponseEntity.ok(borrowings);
    }
    
    @GetMapping("/member/{memberId}/active")
    @Operation(summary = "Get active borrowings by member", description = "Retrieve currently borrowed books (not yet returned)")
    @ApiResponse(responseCode = "200", description = "Active borrowings retrieved")
    public ResponseEntity<List<BorrowingResponse>> getActiveBorrowingsByMember(
            @Parameter(description = "Member ID") @PathVariable Long memberId) {
        List<BorrowingResponse> activeBorrowings = borrowingService.getActiveBorrowingsByMember(memberId);
        return ResponseEntity.ok(activeBorrowings);
    }
    
    @GetMapping
    @Operation(summary = "Get all borrowings", description = "Retrieve all borrowing records in the system")
    public ResponseEntity<List<BorrowingResponse>> getAllBorrowings() {
        List<BorrowingResponse> borrowings = borrowingService.getAllBorrowings();
        return ResponseEntity.ok(borrowings);
    }
}
