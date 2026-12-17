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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
    public ApiResponse<MemoResponse> getMemo(@PathVariable Long id) {
        return ApiResponse.ok(memoService.getMemo(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MemoResponse> createMemo(
            @Valid @RequestBody MemoCreateRequest request) {
        return ApiResponse.ok(memoService.create(request));
    }

    @PatchMapping("/{id}")
    public ApiResponse<MemoResponse> updateMemo(
            @PathVariable Long id,
            @RequestBody MemoUpdateRequest request) {
        return ApiResponse.ok(memoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMemo(@PathVariable Long id) {
        memoService.delete(id);
    }
}
