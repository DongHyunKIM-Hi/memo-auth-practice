package com.example.memo.repository;

import com.example.memo.domain.Memo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemoRepository extends JpaRepository<Memo, Long> {

    List<Memo> findAllByOrderByIdDesc();
}
