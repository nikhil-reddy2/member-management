package com.tietoevry.membermanagement.controller;

import com.tietoevry.membermanagement.dto.member.MemberRequestDto;
import com.tietoevry.membermanagement.dto.member.MemberResponseDto;
import com.tietoevry.membermanagement.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.UUID;

@RestController
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping
    public Page<MemberResponseDto> getMembers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName
    ) {
        Pageable pageable = createPageable(page, size, sort);
        return memberService.getMembers(firstName, lastName, pageable);
    }

    // GET /members/{id}
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{id}")
    public MemberResponseDto getMemberById(@PathVariable UUID id) {
        return memberService.getMemberById(id);
    }

    // POST /members
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<MemberResponseDto> createMember(
            @Valid @RequestBody MemberRequestDto requestDto) {

        MemberResponseDto responseDto = memberService.createMember(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    // PUT /members/{id}
    /** 
     * 
     * @param id
     * @param requestDto
     * @return
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public MemberResponseDto updateMember(@PathVariable UUID id,
                                          @Valid @RequestBody MemberRequestDto requestDto) {
        return memberService.updateMember(id, requestDto);
    }

    // DELETE /members/{id}
    /**
     * 
     * @param id
     * @return
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMember(@PathVariable UUID id) {
        memberService.deleteMember(id);
        return ResponseEntity.noContent().build();
    }

    private Pageable createPageable(int page, int size, String sort) {
        if (sort == null || sort.isBlank()) {
            return PageRequest.of(page, size);
        }

        // format: field,dir  e.g. lastName,asc
        String[] parts = sort.split(",");
        String sortField = parts[0];
        Sort.Direction direction = Sort.Direction.ASC;

        if (parts.length > 1 && parts[1].equalsIgnoreCase("desc")) {
            direction = Sort.Direction.DESC;
        }

        return PageRequest.of(page, size, Sort.by(direction, sortField));
    }
}
