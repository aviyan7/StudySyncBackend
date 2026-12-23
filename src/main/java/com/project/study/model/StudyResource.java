package com.project.study.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.IDENTITY;

@Entity
@Table(name = "study_resources")
@Getter
@Setter
@NoArgsConstructor
public class StudyResource {
    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StudyResourceType type;

    @Column(nullable = false)
    private Instant sharedAt;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private SubGroup subGroup;

    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "shared_by_id", nullable = false)
    private User sharedBy;
}
