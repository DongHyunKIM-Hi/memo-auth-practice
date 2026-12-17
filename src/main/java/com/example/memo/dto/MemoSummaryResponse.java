package com.example.memo.dto;

import com.example.memo.domain.Memo;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class MemoSummaryResponse {

    private final Long id;
    private final String title;
    private final boolean secret;
    private final String authorNickname;
    private final LocalDateTime createdAt;

    public MemoSummaryResponse(Memo memo) {
        this.id = memo.getId();
        // 비밀 메모는 목록에서 제목을 가립니다. 존재만 보입니다.
        this.title = memo.isSecret() ? "비밀 메모입니다" : memo.getTitle();
        this.secret = memo.isSecret();
        this.authorNickname = memo.getAuthor().getNickname();
        this.createdAt = memo.getCreatedAt();
    }
}
