package com.finpro.backend.repository;

import com.finpro.backend.model.Score;
import com.finpro.backend.model.User;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ScoreRepository extends JpaRepository<Score, Long> {
    List<Score> findByUserOrderByCreatedAtDesc(User user);

    @Query("select s from Score s order by (s.goals + s.assists) desc, s.goals desc, s.createdAt asc")
    List<Score> findLeaderboard(Pageable pageable);
}
