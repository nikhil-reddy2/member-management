package com.tietoevry.membermanagement.service;

import com.tietoevry.membermanagement.dto.member.MemberRequestDto;
import com.tietoevry.membermanagement.dto.member.MemberResponseDto;
import com.tietoevry.membermanagement.entity.member.Member;
import com.tietoevry.membermanagement.exception.MemberNotFoundException;
import com.tietoevry.membermanagement.mapper.member.MemberMapper;
import com.tietoevry.membermanagement.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MemberMapper memberMapper;

    @InjectMocks
    private MemberService memberService;

    private Member member;
    private MemberResponseDto responseDto;
    private MemberRequestDto requestDto;
    private UUID memberId;

    @BeforeEach
    void setUp() {
        memberId = UUID.randomUUID();

        member = new Member();
        member.setFirstName("John");
        member.setLastName("Doe");
        member.setDateOfBirth(LocalDate.of(1990, 1, 1));
        member.setEmail("john.doe@example.com");

        responseDto = new MemberResponseDto();
        responseDto.setId(memberId);
        responseDto.setFirstName("John");
        responseDto.setLastName("Doe");
        responseDto.setDateOfBirth(LocalDate.of(1990, 1, 1));
        responseDto.setEmail("john.doe@example.com");

        requestDto = new MemberRequestDto();
        requestDto.setFirstName("John");
        requestDto.setLastName("Doe");
        requestDto.setDateOfBirth(LocalDate.of(1990, 1, 1));
        requestDto.setEmail("john.doe@example.com");
    }

    @Test
    void getMembers_returnsPagedResult() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("lastName").ascending());
        Page<Member> page = new PageImpl<>(List.of(member), pageable, 1);

        when(memberRepository
                .findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase(
                        "", "", pageable))
                .thenReturn(page);

        when(memberMapper.toDto(member)).thenReturn(responseDto);

        Page<MemberResponseDto> result = memberService.getMembers(null, null, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("John", result.getContent().get(0).getFirstName());
        verify(memberRepository).findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase("", "", pageable);
        verify(memberMapper).toDto(member);
    }

    @Test
    void getMemberById_whenFound_returnsDto() {
        when(memberRepository.findById(memberId)).thenReturn(Optional.of(member));
        when(memberMapper.toDto(member)).thenReturn(responseDto);

        MemberResponseDto result = memberService.getMemberById(memberId);

        assertNotNull(result);
        verify(memberRepository).findById(memberId);
        verify(memberMapper).toDto(member);
    }

    @Test
    void getMemberById_whenNotFound_throwsException() {
        when(memberRepository.findById(memberId)).thenReturn(Optional.empty());

        assertThrows(MemberNotFoundException.class,
                () -> memberService.getMemberById(memberId));

        verify(memberRepository).findById(memberId);
    }

    @Test
    void createMember_savesAndReturnsDto() {
        when(memberMapper.toEntity(requestDto)).thenReturn(member);
        when(memberRepository.save(member)).thenReturn(member);
        when(memberMapper.toDto(member)).thenReturn(responseDto);

        MemberResponseDto result = memberService.createMember(requestDto);

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        verify(memberMapper).toEntity(requestDto);
        verify(memberRepository).save(member);
        verify(memberMapper).toDto(member);
    }

    @Test
    void updateMember_updatesExisting() {
        when(memberRepository.findById(memberId)).thenReturn(Optional.of(member));
        when(memberRepository.save(member)).thenReturn(member);
        when(memberMapper.toDto(member)).thenReturn(responseDto);

        MemberResponseDto result = memberService.updateMember(memberId, requestDto);

        assertNotNull(result);
        verify(memberRepository).findById(memberId);
        verify(memberMapper).updateEntityFromDto(requestDto, member);
        verify(memberRepository).save(member);
    }

    @Test
    void deleteMember_deletesExisting() {
        when(memberRepository.findById(memberId)).thenReturn(Optional.of(member));

        memberService.deleteMember(memberId);

        verify(memberRepository).findById(memberId);
        verify(memberRepository).delete(member);
    }

    @Test
    void updateMember_whenNotFound_throwsException() {
        when(memberRepository.findById(memberId)).thenReturn(Optional.empty());

        assertThrows(MemberNotFoundException.class,
                () -> memberService.updateMember(memberId, requestDto));

        verify(memberRepository).findById(memberId);
        verify(memberRepository, never()).save(any());
    }

    @Test
    void deleteMember_whenNotFound_throwsException() {
        when(memberRepository.findById(memberId)).thenReturn(Optional.empty());

        assertThrows(MemberNotFoundException.class,
                () -> memberService.deleteMember(memberId));

        verify(memberRepository).findById(memberId);
        verify(memberRepository, never()).delete(any());
    }

  @Test
void getMembers_withFilters_passesFiltersToRepository() {
    Pageable pageable = PageRequest.of(0, 10, Sort.by("lastName").ascending());
    Page<Member> page = new PageImpl<>(List.of(member), pageable, 1);

    when(memberRepository
            .findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase("jo", "do", pageable))
            .thenReturn(page);
    when(memberMapper.toDto(member)).thenReturn(responseDto);

    Page<MemberResponseDto> result = memberService.getMembers("jo", "do", pageable);

    assertEquals(1, result.getTotalElements());
    verify(memberRepository)
            .findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase("jo", "do", pageable);
}

@Test
void getMembers_withOnlyFirstName_usesEmptyLastName() {
    Pageable pageable = PageRequest.of(0, 10);
    Page<Member> page = new PageImpl<>(List.of(member), pageable, 1);

    when(memberRepository
            .findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase("jo", "", pageable))
            .thenReturn(page);
    when(memberMapper.toDto(member)).thenReturn(responseDto);

    Page<MemberResponseDto> result = memberService.getMembers("jo", null, pageable);

    assertEquals(1, result.getTotalElements());
    verify(memberRepository)
            .findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase("jo", "", pageable);
}

@Test
void getMembers_withOnlyLastName_usesEmptyFirstName() {
    Pageable pageable = PageRequest.of(0, 10);
    Page<Member> page = new PageImpl<>(List.of(member), pageable, 1);

    when(memberRepository
            .findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase("", "do", pageable))
            .thenReturn(page);
    when(memberMapper.toDto(member)).thenReturn(responseDto);

    Page<MemberResponseDto> result = memberService.getMembers(null, "do", pageable);

    assertEquals(1, result.getTotalElements());
    verify(memberRepository)
            .findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase("", "do", pageable);
}

@Test
void updateMember_updatesFieldsAndReturnsDto() {
    when(memberRepository.findById(memberId)).thenReturn(Optional.of(member));
    when(memberRepository.save(member)).thenReturn(member);
    when(memberMapper.toDto(member)).thenReturn(responseDto);

    // Simulate mapper updating the entity
    doAnswer(inv -> {
        member.setFirstName("Updated");
        member.setLastName("Name");
        return null;
    }).when(memberMapper).updateEntityFromDto(requestDto, member);

    MemberResponseDto result = memberService.updateMember(memberId, requestDto);

    assertNotNull(result);
    verify(memberMapper).updateEntityFromDto(requestDto, member);
    verify(memberRepository).save(member);
}

@Test
void getMemberById_calledTwice_stillReturnsDto() {
    when(memberRepository.findById(memberId)).thenReturn(Optional.of(member));
    when(memberMapper.toDto(member)).thenReturn(responseDto);

    MemberResponseDto first = memberService.getMemberById(memberId);
    MemberResponseDto second = memberService.getMemberById(memberId);

    assertNotNull(first);
    assertNotNull(second);
    verify(memberRepository, atLeastOnce()).findById(memberId);
}

@Test
void createMember_savesMappedEntity() {
    when(memberMapper.toEntity(requestDto)).thenReturn(member);
    when(memberRepository.save(any(Member.class))).thenReturn(member);
    when(memberMapper.toDto(member)).thenReturn(responseDto);

    memberService.createMember(requestDto);

    verify(memberRepository).save(any(Member.class));
}


}
