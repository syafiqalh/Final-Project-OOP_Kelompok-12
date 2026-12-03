package com.kelompok12.backend.repository;

import com.kelompok12.backend.model.PlayerScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PlayerScoreRepository extends JpaRepository<PlayerScore, UUID> {

    // Derived query: Spring membuat query-nya dari nama method.
    // 5 skor tertinggi; kalau seri, yang tercatat lebih dulu menang.
    List<PlayerScore> findTop5ByOrderByScoreDescRecordedAtAsc();
}