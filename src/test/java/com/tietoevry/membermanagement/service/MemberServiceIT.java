package com.tietoevry.membermanagement.service;

import com.tietoevry.membermanagement.dto.member.MemberRequestDto;
import com.tietoevry.membermanagement.dto.member.MemberResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
class MemberServiceIT {

    @Autowired
    private MemberService memberService;

    @Test
    void createThenGetMember_serviceEndToEnd() {
        MemberRequestDto dto = new MemberRequestDto();
        dto.setFirstName("Service");
        dto.setLastName("IT");
        dto.setDateOfBirth(LocalDate.of(1999, 1, 1));
        dto.setEmail("service.it+" + java.util.UUID.randomUUID() + "@example.com");

        MemberResponseDto created = memberService.createMember(dto);
        assertNotNull(created.getId());

        MemberResponseDto fetched = memberService.getMemberById(created.getId());
        assertEquals("Service", fetched.getFirstName());
        assertEquals("IT", fetched.getLastName());
        assertEquals(dto.getEmail(), fetched.getEmail());
    }
}
