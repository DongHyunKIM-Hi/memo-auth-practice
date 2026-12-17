package com.example.memo.controller;

import com.example.memo.dto.ApiResponse;
import com.example.memo.dto.MemoCreateRequest;
import com.example.memo.dto.MemoResponse;
import com.example.memo.dto.MemoSummaryResponse;
import com.example.memo.dto.MemoUpdateRequest;
import com.example.memo.service.MemoService;
import jakarta.validation.Valid;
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

    @GetMapping
    public ApiResponse<List<MemoSummaryResponse>> getMemos() {
        return ApiResponse.ok(memoService.getMemos());
    }

    @GetMapping("/{id}")
    public ApiResponse<MemoResponse> getMemo(
            @PathVariable Long id,
            @RequestHeader(value = "X-Member-Id", required = false) Long memberId) {
        return ApiResponse.ok(memoService.getMemo(id, memberId));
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
