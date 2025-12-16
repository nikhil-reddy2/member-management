package com.tietoevry.membermanagement.service;

import com.tietoevry.membermanagement.dto.member.MemberRequestDto;
import com.tietoevry.membermanagement.dto.member.MemberResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
class MemberServicePagingIT {

    @Autowired
    private MemberService memberService;

    @Test
    void getMembers_withPagingAndFilters_returnsPage() {
        // Create 1 member
        MemberRequestDto dto = new MemberRequestDto();
        dto.setFirstName("Filter");
        dto.setLastName("Test");
        dto.setDateOfBirth(LocalDate.of(2000, 1, 1));
        dto.setEmail("filter.test+" + UUID.randomUUID() + "@example.com");
        memberService.createMember(dto);

        Page<MemberResponseDto> page = memberService.getMembers("Fil", "Tes", PageRequest.of(0, 10));

        assertNotNull(page);
        assertTrue(page.getTotalElements() >= 1);
    }
}
