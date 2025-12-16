package com.tietoevry.membermanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tietoevry.membermanagement.dto.member.MemberRequestDto;
import com.tietoevry.membermanagement.dto.member.MemberResponseDto;
import com.tietoevry.membermanagement.service.MemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
class MemberControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockitoBean
    private MemberService memberService;

    @Test
    @WithMockUser(roles = "USER")
    void getMembers_returns200() throws Exception {
        MemberResponseDto dto = new MemberResponseDto();
        dto.setId(UUID.randomUUID());
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setDateOfBirth(LocalDate.of(1990, 1, 1));
        dto.setEmail("john@example.com");

        Page<MemberResponseDto> page = new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1);

        when(memberService.getMembers(any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/members")
                        .param("page", "0")
                        .param("size", "10")
                        .accept(MediaType.APPLICATION_JSON))
                        .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].firstName").value("John"));

        verify(memberService).getMembers(any(), any(), any(Pageable.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void postMembers_validBody_returns201() throws Exception {
        MemberRequestDto req = new MemberRequestDto();
        req.setFirstName("Bob");
        req.setLastName("Marley");
        req.setDateOfBirth(LocalDate.of(1980, 2, 2));
        req.setEmail("bob@example.com");

        MemberResponseDto res = new MemberResponseDto();
        res.setId(UUID.randomUUID());
        res.setFirstName("Bob");
        res.setLastName("Marley");
        res.setDateOfBirth(LocalDate.of(1980, 2, 2));
        res.setEmail("bob@example.com");

        when(memberService.createMember(any(MemberRequestDto.class))).thenReturn(res);

        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                        .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Bob"));

        verify(memberService).createMember(any(MemberRequestDto.class));
    }

    @Test
    void postMembers_invalidBody_returns400() throws Exception {
        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verify(memberService, never()).createMember(any());
    }
}
