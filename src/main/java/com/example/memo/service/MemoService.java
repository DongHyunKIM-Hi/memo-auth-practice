package com.example.memo.service;

import com.example.memo.domain.Memo;
import com.example.memo.dto.MemoCreateRequest;
import com.example.memo.dto.MemoResponse;
import com.example.memo.dto.MemoSummaryResponse;
import com.example.memo.dto.MemoUpdateRequest;
import com.example.memo.exception.NotFoundException;
import com.example.memo.repository.MemoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemoService {

    private final MemoRepository memoRepository;

    @Transactional
    public MemoResponse create(MemoCreateRequest request) {
        Memo memo = new Memo(request.getTitle(), request.getContent());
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
    public MemoResponse getMemo(Long id) {
        Memo memo = findMemo(id);
        return new MemoResponse(memo);
    }

    @Transactional
    public MemoResponse update(Long id, MemoUpdateRequest request) {
        Memo memo = findMemo(id);
        memo.update(request.getTitle(), request.getContent());
        return new MemoResponse(memo);
    }

    @Transactional
    public void delete(Long id) {
        Memo memo = findMemo(id);
        memoRepository.delete(memo);
    }

    private Memo findMemo(Long id) {
        return memoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("메모를 찾을 수 없습니다: " + id));
    }
}
