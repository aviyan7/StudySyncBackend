package com.project.study.repository;

import com.project.study.model.StudyResource;
import com.project.study.model.StudyResourceBookmark;
import com.project.study.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StudyResourceBookmarkRepository extends JpaRepository<StudyResourceBookmark, Long> {
    Optional<StudyResourceBookmark> findByResourceAndUser(StudyResource resource, User user);
    List<StudyResourceBookmark> findByUserAndResourceIn(User user, Collection<StudyResource> resources);

    @Query(
            value = "select b from StudyResourceBookmark b join b.resource r join r.subGroup g join g.users member " +
                    "where b.user = :user and member = :user",
            countQuery = "select count(b) from StudyResourceBookmark b join b.resource r join r.subGroup g join g.users member " +
                    "where b.user = :user and member = :user"
    )
    Page<StudyResourceBookmark> findVisibleSavedByUser(@Param("user") User user, Pageable pageable);
}
