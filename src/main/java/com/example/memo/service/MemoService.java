package com.example.memo.service;

import com.example.memo.domain.Member;
import com.example.memo.domain.Memo;
import com.example.memo.dto.MemoCreateRequest;
import com.example.memo.dto.MemoResponse;
import com.example.memo.dto.MemoSummaryResponse;
import com.example.memo.dto.MemoUpdateRequest;
import com.example.memo.exception.ForbiddenException;
import com.example.memo.exception.NotFoundException;
import com.example.memo.exception.UnauthenticatedException;
import com.example.memo.repository.MemberRepository;
import com.example.memo.repository.MemoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemoService {

    private final MemoRepository memoRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public MemoResponse create(Long memberId, MemoCreateRequest request) {
        Member author = findMember(memberId);
        Memo memo = new Memo(
                request.getTitle(), request.getContent(), request.isSecret(), author);
        memoRepository.save(memo);
        return new MemoResponse(memo);
    }

    @Transactional(readOnly = true)
    public List<MemoSummaryResponse> getMemos() {
        return memoRepository.findAllByOrderByIdDesc().stream()
                .map(MemoSummaryResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public MemoResponse getMemo(Long id, Long memberId) {
        Memo memo = findMemo(id);
        // 비밀 메모는 작성자와 관리자만 볼 수 있습니다.
        // 로그인하지 않았으면 401, 로그인했지만 남의 글이면 403입니다.
        if (memo.isSecret()) {
            if (memberId == null) {
                throw new UnauthenticatedException("로그인이 필요합니다");
            }
            if (!canRead(memo, memberId)) {
                throw new ForbiddenException("비밀 메모는 작성자와 관리자만 볼 수 있습니다");
            }
        }
        return new MemoResponse(memo);
    }

    @Transactional
    public MemoResponse update(Long id, Long memberId, MemoUpdateRequest request) {
        Memo memo = findMemo(id);
        Member member = findMember(memberId);
        // 수정은 작성자만 할 수 있습니다. 관리자도 남의 글을 고치지 못합니다.
        if (!memo.isWrittenBy(member)) {
            throw new ForbiddenException("메모는 작성자만 수정할 수 있습니다");
        }
        memo.update(request.getTitle(), request.getContent());
        return new MemoResponse(memo);
    }

    @Transactional
    public void delete(Long id, Long memberId) {
        Memo memo = findMemo(id);
        Member member = findMember(memberId);
        // 삭제는 작성자와 관리자가 할 수 있습니다.
        if (!memo.isWrittenBy(member) && !member.isAdmin()) {
            throw new ForbiddenException("메모는 작성자와 관리자만 삭제할 수 있습니다");
        }
        memoRepository.delete(memo);
    }

    // 세션에 쌓인 번호로 메모를 찾습니다. 번호 순서를 그대로 지킵니다.
    @Transactional(readOnly = true)
    public List<MemoSummaryResponse> getMemosByIds(List<Long> ids) {
        return ids.stream()
                .map(memoRepository::findById)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .map(MemoSummaryResponse::new)
                .toList();
    }

    private boolean canRead(Memo memo, Long memberId) {
        Member member = findMember(memberId);
        return memo.isWrittenBy(member) || member.isAdmin();
    }

    private Memo findMemo(Long id) {
        return memoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("메모를 찾을 수 없습니다: " + id));
    }

    private Member findMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("회원을 찾을 수 없습니다: " + memberId));
    }
}
