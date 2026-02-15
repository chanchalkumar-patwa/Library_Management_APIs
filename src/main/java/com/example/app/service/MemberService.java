package com.example.app.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.app.dto.LibraryDTO.MemberRequest;
import com.example.app.dto.LibraryDTO.MemberResponse;
import com.example.app.exception.BusinessException;
import com.example.app.exception.ResourceNotFoundException;
import com.example.app.model.Member;
import com.example.app.repository.MemberRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {
    
    private final MemberRepository memberRepository;
    
    
    public MemberService(MemberRepository memberRepository) {
		super();
		this.memberRepository = memberRepository;
	}

	public MemberResponse createMember(MemberRequest request) {
        // Check if email already exists
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Member with email " + request.getEmail() + " already exists");
        }
        
        Member member = new Member();
        member.setName(request.getName());
        member.setEmail(request.getEmail());
        
        Member savedMember = memberRepository.save(member);
        return mapToResponse(savedMember);
    }
    
    @Transactional
    public MemberResponse getMemberById(Long id) {
        Member member = memberRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
        return mapToResponse(member);
    }
    
    @Transactional
    public List<MemberResponse> getAllMembers() {
        return memberRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    public MemberResponse updateMember(Long id, MemberRequest request) {
        Member member = memberRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
        
        // Check if email is being changed and if it already exists
        if (!member.getEmail().equals(request.getEmail())) {
            if (memberRepository.existsByEmail(request.getEmail())) {
                throw new BusinessException("Member with email " + request.getEmail() + " already exists");
            }
        }
        
        member.setName(request.getName());
        member.setEmail(request.getEmail());
        
        Member updatedMember = memberRepository.save(member);
        return mapToResponse(updatedMember);
    }
    
    public void deleteMember(Long id) {
        Member member = memberRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
        memberRepository.delete(member);
    }
    
    private MemberResponse mapToResponse(Member member) {
        return new MemberResponse(
            member.getId(),
            member.getName(),
            member.getEmail(),
            member.getMembershipDate()
        );
    }
}
