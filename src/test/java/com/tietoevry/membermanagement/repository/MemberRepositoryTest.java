package com.tietoevry.membermanagement.repository;

import com.tietoevry.membermanagement.entity.member.Member;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.*;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class MemberRepositoryTest {

    @Autowired
    private MemberRepository memberRepository;

    @Test
    void saveAndFindById() {
        Member member = new Member();
        member.setFirstName("Hemanth");
        member.setLastName("Kumar");
        member.setEmail("hemanth@example.com");
        member.setDateOfBirth(LocalDate.of(1992, 3, 15));

        Member saved = memberRepository.save(member);

        Optional<Member> found = memberRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getFirstName()).isEqualTo("Hemanth");
    }

    @Test
    void findAll_returnsData() {
        memberRepository.save(makeMember("Sundar", "B", "sundar@example.com"));
        memberRepository.save(makeMember("Rajeev", "Kale", "rajeev@example.com"));

        assertThat(memberRepository.findAll()).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void deleteById_removesRow() {
        Member saved = memberRepository.save(makeMember("Madhu", "Sudhan", "madhu@example.com"));

        memberRepository.deleteById(saved.getId());

        assertThat(memberRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    void findByFirstAndLastNameContainingIgnoreCase_filtersCorrectly() {
        memberRepository.save(makeMember("Nagesh", "R", "nagesh@example.com"));
        memberRepository.save(makeMember("John", "Doe", "john.doe@example.com"));

        Pageable pageable = PageRequest.of(0, 10, Sort.by("lastName").ascending());

        Page<Member> page = memberRepository
                .findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase("nag", "", pageable);

        assertThat(page.getContent()).isNotEmpty();
        assertThat(page.getContent().get(0).getFirstName()).isEqualToIgnoringCase("Nagesh");
    }

    private Member makeMember(String firstName, String lastName, String email) {
        Member m = new Member();
        m.setFirstName(firstName);
        m.setLastName(lastName);
        m.setEmail(email);
        m.setDateOfBirth(LocalDate.of(1990, 1, 1));
        return m;
    }
}
