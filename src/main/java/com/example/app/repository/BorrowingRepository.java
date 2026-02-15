package com.example.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.app.model.Borrowing;

@Repository
public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {
    
    List<Borrowing> findByMemberId(Long memberId);
    
    List<Borrowing> findByMemberIdAndReturnDateIsNull(Long memberId);
    
    @Query("SELECT b FROM Borrowing b WHERE b.member.id = :memberId AND b.returnDate IS NULL")
    List<Borrowing> findActiveBorrowingsByMember(Long memberId);
    
    @Query("SELECT b FROM Borrowing b WHERE b.book.id = :bookId AND b.returnDate IS NULL")
    List<Borrowing> findActiveBorrowingsByBook(Long bookId);
}
