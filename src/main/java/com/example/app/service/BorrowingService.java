package com.example.app.service;


import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.app.dto.LibraryDTO.BookResponse;
import com.example.app.dto.LibraryDTO.BorrowRequest;
import com.example.app.dto.LibraryDTO.BorrowingResponse;
import com.example.app.dto.LibraryDTO.MemberResponse;
import com.example.app.exception.BusinessException;
import com.example.app.exception.ResourceNotFoundException;
import com.example.app.model.Book;
import com.example.app.model.Borrowing;
import com.example.app.model.Member;
import com.example.app.repository.BookRepository;
import com.example.app.repository.BorrowingRepository;
import com.example.app.repository.MemberRepository;

@Service
@Transactional
public class BorrowingService {
    
    private final BorrowingRepository borrowingRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    
    
    public BorrowingService(BorrowingRepository borrowingRepository, BookRepository bookRepository,
			MemberRepository memberRepository) {
		super();
		this.borrowingRepository = borrowingRepository;
		this.bookRepository = bookRepository;
		this.memberRepository = memberRepository;
	}

	public BorrowingResponse borrowBook(BorrowRequest request) {
        // Find book and member
        Book book = bookRepository.findById(request.getBookId())
            .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + request.getBookId()));
        
        Member member = memberRepository.findById(request.getMemberId())
            .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + request.getMemberId()));
        
        // Check if book is available
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessException("Book is not available for borrowing");
        }
        
        // Create borrowing record
        Borrowing borrowing = new Borrowing();
        borrowing.setBook(book);
        borrowing.setMember(member);
        borrowing.setBorrowDate(LocalDate.now());
        
        // Decrease available copies
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);
        
        Borrowing savedBorrowing = borrowingRepository.save(borrowing);
        return mapToResponse(savedBorrowing);
    }
    
    public BorrowingResponse returnBook(Long borrowingId) {
        Borrowing borrowing = borrowingRepository.findById(borrowingId)
            .orElseThrow(() -> new ResourceNotFoundException("Borrowing record not found with id: " + borrowingId));
        
        // Check if already returned
        if (borrowing.isReturned()) {
            throw new BusinessException("Book has already been returned");
        }
        
        // Set return date
        borrowing.setReturnDate(LocalDate.now());
        
        // Increase available copies
        Book book = borrowing.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);
        
        Borrowing updatedBorrowing = borrowingRepository.save(borrowing);
        return mapToResponse(updatedBorrowing);
    }
    
    @Transactional(readOnly = true)
    public List<BorrowingResponse> getAllBorrowedBooksByMember(Long memberId) {
        // Verify member exists
        memberRepository.findById(memberId)
            .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + memberId));
        
        List<Borrowing> borrowings = borrowingRepository.findByMemberId(memberId);
        return borrowings.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BorrowingResponse> getActiveBorrowingsByMember(Long memberId) {
        // Verify member exists
        memberRepository.findById(memberId)
            .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + memberId));
        
        List<Borrowing> activeBorrowings = borrowingRepository.findByMemberIdAndReturnDateIsNull(memberId);
        return activeBorrowings.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BorrowingResponse> getAllBorrowings() {
        return borrowingRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    private BorrowingResponse mapToResponse(Borrowing borrowing) {
        BookResponse bookResponse = new BookResponse(
            borrowing.getBook().getId(),
            borrowing.getBook().getTitle(),
            borrowing.getBook().getAuthor(),
            borrowing.getBook().getIsbn(),
            borrowing.getBook().getAvailableCopies()
        );
        
        MemberResponse memberResponse = new MemberResponse(
            borrowing.getMember().getId(),
            borrowing.getMember().getName(),
            borrowing.getMember().getEmail(),
            borrowing.getMember().getMembershipDate()
        );
        
        return new BorrowingResponse(
            borrowing.getId(),
            bookResponse,
            memberResponse,
            borrowing.getBorrowDate(),
            borrowing.getReturnDate(),
            borrowing.isReturned()
        );
    }
}