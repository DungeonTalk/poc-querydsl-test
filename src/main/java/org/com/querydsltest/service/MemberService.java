package org.com.querydsltest.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.com.querydsltest.dto.MemberCreateDTO;
import org.com.querydsltest.dto.MemberDTO;
import org.com.querydsltest.entity.Member;
import org.com.querydsltest.repository.MemberRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberDTO register(MemberCreateDTO dto) {
        Member member = Member.builder()
            .username(dto.username())
            .build();

        Member savedMember = memberRepository.save(member);

        return new MemberDTO(savedMember.getId(), savedMember.getUsername());
    }

    public MemberDTO findById(Long id) {
        return memberRepository.findById(id)
            .map(m -> new MemberDTO(m.getId(), m.getUsername()))
            .orElseThrow(() -> new RuntimeException("회원이 존재하지 않습니다."));
    }

    public List<MemberDTO> findAll() {
        return memberRepository.findAll().stream()
            .map(m -> new MemberDTO(m.getId(), m.getUsername()))
            .toList();
    }

    public void delete(Long id) {
        memberRepository.deleteById(id);
    }

}
