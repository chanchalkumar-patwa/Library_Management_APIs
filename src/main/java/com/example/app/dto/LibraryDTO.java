package com.example.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public class LibraryDTO {
   
    public static class BookRequest {
        @NotBlank(message = "Title is required")
        private String title;
        
        @NotBlank(message = "Author is required")
        private String author;
        
        @NotBlank(message = "ISBN is required")
        private String isbn;
        
        @Min(value = 0, message = "Available copies cannot be negative")
        private Integer availableCopies;

		public String getTitle() {
			return title;
		}

		public void setTitle(String title) {
			this.title = title;
		}

		public String getAuthor() {
			return author;
		}

		public void setAuthor(String author) {
			this.author = author;
		}

		public String getIsbn() {
			return isbn;
		}

		public void setIsbn(String isbn) {
			this.isbn = isbn;
		}

		public Integer getAvailableCopies() {
			return availableCopies;
		}

		public void setAvailableCopies(Integer availableCopies) {
			this.availableCopies = availableCopies;
		}
        
        
    }
    
    public static class BookResponse {
        private Long id;
        private String title;
        private String author;
        private String isbn;
        private Integer availableCopies;
        
		public BookResponse(Long id, String title, String author, String isbn, Integer availableCopies) {
			super();
			this.id = id;
			this.title = title;
			this.author = author;
			this.isbn = isbn;
			this.availableCopies = availableCopies;
		}
		public Long getId() {
			return id;
		}
		public void setId(Long id) {
			this.id = id;
		}
		public String getTitle() {
			return title;
		}
		public void setTitle(String title) {
			this.title = title;
		}
		public String getAuthor() {
			return author;
		}
		public void setAuthor(String author) {
			this.author = author;
		}
		public String getIsbn() {
			return isbn;
		}
		public void setIsbn(String isbn) {
			this.isbn = isbn;
		}
		public Integer getAvailableCopies() {
			return availableCopies;
		}
		public void setAvailableCopies(Integer availableCopies) {
			this.availableCopies = availableCopies;
		}
        
    }
    

    public static class MemberRequest {
        @NotBlank(message = "Name is required")
        private String name;
        
        @Email(message = "Email should be valid")
        @NotBlank(message = "Email is required")
        private String email;

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}
        
        
    }
    

    public static class MemberResponse {
        private Long id;
        private String name;
        private String email;
        private LocalDate membershipDate;
        
		public MemberResponse(Long id, String name, String email, LocalDate membershipDate) {
			super();
			this.id = id;
			this.name = name;
			this.email = email;
			this.membershipDate = membershipDate;
		}
		public Long getId() {
			return id;
		}
		public void setId(Long id) {
			this.id = id;
		}
		public String getName() {
			return name;
		}
		public void setName(String name) {
			this.name = name;
		}
		public String getEmail() {
			return email;
		}
		public void setEmail(String email) {
			this.email = email;
		}
		public LocalDate getMembershipDate() {
			return membershipDate;
		}
		public void setMembershipDate(LocalDate membershipDate) {
			this.membershipDate = membershipDate;
		}
        
        
    }
    

    public static class BorrowRequest {
        private Long bookId;
        private Long memberId;
		public Long getBookId() {
			return bookId;
		}
		public void setBookId(Long bookId) {
			this.bookId = bookId;
		}
		public Long getMemberId() {
			return memberId;
		}
		public void setMemberId(Long memberId) {
			this.memberId = memberId;
		}
        
        
    }
    

    public static class BorrowingResponse {
        private Long id;
        private BookResponse book;
        private MemberResponse member;
        private LocalDate borrowDate;
        private LocalDate returnDate;
        private boolean returned;
        
		public BorrowingResponse(Long id, BookResponse book, MemberResponse member, LocalDate borrowDate,
				LocalDate returnDate, boolean returned) {
			super();
			this.id = id;
			this.book = book;
			this.member = member;
			this.borrowDate = borrowDate;
			this.returnDate = returnDate;
			this.returned = returned;
		}
		public Long getId() {
			return id;
		}
		public void setId(Long id) {
			this.id = id;
		}
		public BookResponse getBook() {
			return book;
		}
		public void setBook(BookResponse book) {
			this.book = book;
		}
		public MemberResponse getMember() {
			return member;
		}
		public void setMember(MemberResponse member) {
			this.member = member;
		}
		public LocalDate getBorrowDate() {
			return borrowDate;
		}
		public void setBorrowDate(LocalDate borrowDate) {
			this.borrowDate = borrowDate;
		}
		public LocalDate getReturnDate() {
			return returnDate;
		}
		public void setReturnDate(LocalDate returnDate) {
			this.returnDate = returnDate;
		}
		public boolean isReturned() {
			return returned;
		}
		public void setReturned(boolean returned) {
			this.returned = returned;
		}
        
        
    }
}