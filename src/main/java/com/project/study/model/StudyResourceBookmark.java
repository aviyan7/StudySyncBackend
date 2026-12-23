package com.project.study.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.IDENTITY;

@Entity
@Table(
        name = "study_resource_bookmarks",
        uniqueConstraints = @UniqueConstraint(columnNames = {"resource_id", "user_id"})
)
@Getter
@Setter
@NoArgsConstructor
public class StudyResourceBookmark {
    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Instant savedAt;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "resource_id", nullable = false)
    private StudyResource resource;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
