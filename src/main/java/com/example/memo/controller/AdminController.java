package com.example.memo.controller;

import com.example.memo.dto.ApiResponse;
import com.example.memo.dto.MemberResponse;
import com.example.memo.service.MemberService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 관리자 회원 목록입니다. 막는 일은 SecurityConfig의 한 줄이 합니다.
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final MemberService memberService;

    @GetMapping("/members")
    public ApiResponse<List<MemberResponse>> getMembers() {
        return ApiResponse.ok(memberService.getMembers());
    }
}
