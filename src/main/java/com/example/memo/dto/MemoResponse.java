package com.example.memo.dto;

import com.example.memo.domain.Memo;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class MemoResponse {

    private final Long id;
    private final String title;
    private final String content;
    private final boolean secret;
    private final String authorNickname;
    private final LocalDateTime createdAt;

    public MemoResponse(Memo memo) {
        this.id = memo.getId();
        this.title = memo.getTitle();
        this.content = memo.getContent();
        this.secret = memo.isSecret();
        this.authorNickname = memo.getAuthor().getNickname();
        this.createdAt = memo.getCreatedAt();
    }
}
