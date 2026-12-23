package com.project.study.repository;

import com.project.study.model.StudyResource;
import com.project.study.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudyResourceRepository extends JpaRepository<StudyResource, Long> {
    @Query(
            value = "select r from StudyResource r join r.subGroup g join g.users member " +
                    "where member = :user and (:groupId is null or g.subGroupId = :groupId)",
            countQuery = "select count(r) from StudyResource r join r.subGroup g join g.users member " +
                    "where member = :user and (:groupId is null or g.subGroupId = :groupId)"
    )
    Page<StudyResource> findVisibleToUser(
            @Param("user") User user,
            @Param("groupId") Long groupId,
            Pageable pageable
    );
}
