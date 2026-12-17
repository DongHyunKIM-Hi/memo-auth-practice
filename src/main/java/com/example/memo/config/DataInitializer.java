package com.example.memo.config;

import com.example.memo.domain.Member;
import com.example.memo.domain.Memo;
import com.example.memo.domain.Role;
import com.example.memo.repository.MemberRepository;
import com.example.memo.repository.MemoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// ddl-auto: create로 매번 비워지는 테이블에 실습용 데이터를 넣습니다.
// 번호가 미션 문서의 예시와 같아야 하므로 넣는 순서를 바꾸지 않습니다.
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final MemoRepository memoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 회원 1 = 관리자, 회원 2·3 = 일반 회원
        // 비밀번호는 가입할 때와 같은 방식으로 바꿔서 넣습니다.
        memberRepository.save(new Member("member1@example.com", "관리자",
                passwordEncoder.encode("admin1234"), Role.ADMIN));
        Member member2 = memberRepository.save(new Member("member2@example.com", "열공회원",
                passwordEncoder.encode("pass1234"), Role.USER));
        Member member3 = memberRepository.save(new Member("member3@example.com", "새싹회원",
                passwordEncoder.encode("pass1234"), Role.USER));

        // 메모 1: 회원 2의 공개 메모
        memoRepository.save(new Memo(
                "JPA 지연 로딩 정리",
                "LAZY는 연관 객체를 실제로 쓸 때 조회하고, EAGER는 처음부터 함께 조회합니다. 기본은 LAZY로 둡니다.",
                false, member2));

        // 메모 2: 회원 2의 비밀 메모
        memoRepository.save(new Memo(
                "수료 후 진로 고민",
                "개인 사정이 섞여 있어 비밀 메모로 둡니다. 백엔드와 데이터 엔지니어 중 어느 쪽을 준비할지 고민입니다.",
                true, member2));

        // 메모 3: 회원 3의 공개 메모
        memoRepository.save(new Memo(
                "@Transactional 붙이는 자리",
                "여러 저장 작업을 하나로 묶는 서비스 메서드에 붙입니다. 하나라도 실패하면 전부 되돌립니다.",
                false, member3));
    }
}
