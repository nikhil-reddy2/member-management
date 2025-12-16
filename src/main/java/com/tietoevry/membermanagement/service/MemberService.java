package com.tietoevry.membermanagement.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;

import com.tietoevry.membermanagement.dto.member.MemberRequestDto;
import com.tietoevry.membermanagement.dto.member.MemberResponseDto;
import com.tietoevry.membermanagement.entity.member.Member;
import com.tietoevry.membermanagement.exception.MemberNotFoundException;
import com.tietoevry.membermanagement.mapper.member.MemberMapper;
import com.tietoevry.membermanagement.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final MemberMapper memberMapper;

    public MemberService(MemberRepository memberRepository,
                         MemberMapper memberMapper) {
        this.memberRepository = memberRepository;
        this.memberMapper = memberMapper;
    }

    public Page<MemberResponseDto> getMembers(String firstName,
                                              String lastName,
                                              Pageable pageable) {

        String first = (firstName == null) ? "" : firstName;
        String last = (lastName == null) ? "" : lastName;

        Page<Member> page = memberRepository
                .findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase(
                        first, last, pageable
                );

        return page.map(memberMapper::toDto);
    }

    @Cacheable(value = "members", key = "#id")
    public MemberResponseDto getMemberById(UUID id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException("Member not found with id: " + id));

        return memberMapper.toDto(member);
    }

    public MemberResponseDto createMember(MemberRequestDto dto) {
        Member member = memberMapper.toEntity(dto);
        Member saved = memberRepository.save(member);
        return memberMapper.toDto(saved);
    }

    @CachePut(value = "members", key = "#id")
    public MemberResponseDto updateMember(UUID id, MemberRequestDto dto) {
        Member existing = memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException("Member not found with id: " + id));

        memberMapper.updateEntityFromDto(dto, existing);
        Member updated = memberRepository.save(existing);
        return memberMapper.toDto(updated);
    }

    @CacheEvict(value = "members", key = "#id")
    public void deleteMember(UUID id) {
        Member existing = memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException("Member not found with id: " + id));

        memberRepository.delete(existing);
    }
}
