package com.example.memo.dto;

import com.example.memo.domain.Memo;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class MemoSummaryResponse {

    private final Long id;
    private final String title;
    private final LocalDateTime createdAt;

    public MemoSummaryResponse(Memo memo) {
        this.id = memo.getId();
        this.title = memo.getTitle();
        this.createdAt = memo.getCreatedAt();
    }
}
