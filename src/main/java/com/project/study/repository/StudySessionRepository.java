package com.project.study.repository;

import com.project.study.model.StudySession;
import com.project.study.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {
    @Query(
            value = "select distinct s from StudySession s join s.subGroup g join g.users member " +
                    "where member = :user and s.endsAt > :now and (:groupId is null or g.subGroupId = :groupId)",
            countQuery = "select count(distinct s) from StudySession s join s.subGroup g join g.users member " +
                    "where member = :user and s.endsAt > :now and (:groupId is null or g.subGroupId = :groupId)"
    )
    Page<StudySession> findVisibleToUser(
            @Param("user") User user,
            @Param("groupId") Long groupId,
            @Param("now") Instant now,
            Pageable pageable
    );
}
