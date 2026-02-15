package com.example.app.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.app.dto.LibraryDTO.BookRequest;
import com.example.app.dto.LibraryDTO.BookResponse;
import com.example.app.exception.BusinessException;
import com.example.app.exception.ResourceNotFoundException;
import com.example.app.model.Book;
import com.example.app.repository.BookRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
public class BookService {
    
    private final BookRepository bookRepository;

	public BookService(BookRepository bookRepository) {
		super();
		this.bookRepository = bookRepository;
	}
	
//	public BookService() {
//		super();
//	}

	public BookResponse createBook(BookRequest request) {
        // Check if ISBN already exists
        if (bookRepository.findByIsbn(request.getIsbn()).isPresent()){
            throw new BusinessException("Book with ISBN " + request.getIsbn() + " already exists");
        }
        
        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setAvailableCopies(request.getAvailableCopies());
        
        Book savedBook = bookRepository.save(book);
        return mapToResponse(savedBook);
    }
    
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        return mapToResponse(book);
    }
    
    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        
        // Check if ISBN is being changed and if it already exists
        if (!book.getIsbn().equals(request.getIsbn())) {
            if (bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
                throw new BusinessException("Book with ISBN " + request.getIsbn() + " already exists");
            }
        }
        
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setAvailableCopies(request.getAvailableCopies());
        
        Book updatedBook = bookRepository.save(book);
        return mapToResponse(updatedBook);
    }
    
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        bookRepository.delete(book);
    }
    
    @Transactional(readOnly = true)
    public List<BookResponse> searchBooks(String author, String title) {
        List<Book> books;
        
        if (author != null && title != null) {
            books = bookRepository.findByAuthorContainingIgnoreCaseOrTitleContainingIgnoreCase(author, title);
        } else if (author != null) {
            books = bookRepository.findByAuthorContainingIgnoreCase(author);
        } else if (title != null) {
            books = bookRepository.findByTitleContainingIgnoreCase(title);
        } else {
            books = bookRepository.findAll();
        }
        
        return books.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    private BookResponse mapToResponse(Book book) {
        return new BookResponse(
            book.getId(),
            book.getTitle(),
            book.getAuthor(),
            book.getIsbn(),
            book.getAvailableCopies()
        );
    }
}