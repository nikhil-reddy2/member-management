package com.tietoevry.membermanagement.mapper.member;

import com.tietoevry.membermanagement.dto.member.MemberRequestDto;
import com.tietoevry.membermanagement.dto.member.MemberResponseDto;
import com.tietoevry.membermanagement.entity.member.Member;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface MemberMapper {

    Member toEntity(MemberRequestDto dto);

    MemberResponseDto toDto(Member member);

    void updateEntityFromDto(MemberRequestDto dto, @MappingTarget Member member);
}
