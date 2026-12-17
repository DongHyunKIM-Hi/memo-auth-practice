package com.example.memo.controller;

import com.example.memo.dto.ApiResponse;
import com.example.memo.dto.MemoCreateRequest;
import com.example.memo.dto.MemoResponse;
import com.example.memo.dto.MemoSummaryResponse;
import com.example.memo.dto.MemoUpdateRequest;
import com.example.memo.service.MemoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// 요청한 사람이 X-Member-Id 헤더에 자기 번호를 적어 스스로 밝힙니다.
// 서버는 그 번호를 확인할 방법이 없고, 적힌 대로 믿습니다.
@RestController
@RequestMapping("/api/memos")
@RequiredArgsConstructor
public class MemoController {

    private final MemoService memoService;

    // 세션 보관함에서 이 칸 이름으로 최근 본 메모 목록을 찾습니다.
    private static final String RECENT_KEY = "recentMemoIds";
    private static final int RECENT_MAX = 5;

    @GetMapping
    public ApiResponse<List<MemoSummaryResponse>> getMemos() {
        return ApiResponse.ok(memoService.getMemos());
    }

    @GetMapping("/recent")
    public ApiResponse<List<MemoSummaryResponse>> getRecentMemos(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ApiResponse.ok(List.of());
        }
        List<Long> ids = readRecentIds(session);
        return ApiResponse.ok(memoService.getMemosByIds(ids));
    }

    @GetMapping("/{id}")
    public ApiResponse<MemoResponse> getMemo(
            @PathVariable Long id,
            @RequestHeader(value = "X-Member-Id", required = false) Long memberId,
            HttpServletRequest request) {
        MemoResponse response = memoService.getMemo(id, memberId);
        rememberRecent(request, id);
        return ApiResponse.ok(response);
    }

    // 상세를 열 때마다 세션 보관함에 번호를 쌓습니다.
    // getSession()은 세션이 없으면 새로 만듭니다. 여기서는 그것이 의도입니다.
    private void rememberRecent(HttpServletRequest request, Long id) {
        HttpSession session = request.getSession();
        List<Long> ids = new ArrayList<>(readRecentIds(session));
        ids.remove(id);
        ids.add(0, id);
        if (ids.size() > RECENT_MAX) {
            ids = ids.subList(0, RECENT_MAX);
        }
        session.setAttribute(RECENT_KEY, ids);
    }

    @SuppressWarnings("unchecked")
    private List<Long> readRecentIds(HttpSession session) {
        Object value = session.getAttribute(RECENT_KEY);
        return value == null ? List.of() : (List<Long>) value;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MemoResponse> createMemo(
            @RequestHeader("X-Member-Id") Long memberId,
            @Valid @RequestBody MemoCreateRequest request) {
        return ApiResponse.ok(memoService.create(memberId, request));
    }

    @PatchMapping("/{id}")
    public ApiResponse<MemoResponse> updateMemo(
            @PathVariable Long id,
            @RequestHeader("X-Member-Id") Long memberId,
            @RequestBody MemoUpdateRequest request) {
        return ApiResponse.ok(memoService.update(id, memberId, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMemo(
            @PathVariable Long id,
            @RequestHeader("X-Member-Id") Long memberId) {
        memoService.delete(id, memberId);
    }
}
