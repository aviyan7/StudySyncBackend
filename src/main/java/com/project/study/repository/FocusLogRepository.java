package com.project.study.repository;

import com.project.study.model.FocusLog;
import com.project.study.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface FocusLogRepository extends JpaRepository<FocusLog, Long> {
    Page<FocusLog> findAllByUserOrderByCompletedAtDesc(User user, Pageable pageable);

    @Query("select coalesce(sum(f.durationMinutes), 0) from FocusLog f where f.user = :user and f.completedAt >= :after")
    long sumDurationByUserSince(@Param("user") User user, @Param("after") Instant after);

    @Query("select coalesce(sum(f.durationMinutes), 0) from FocusLog f where f.user = :user")
    long sumTotalDurationByUser(@Param("user") User user);
}
