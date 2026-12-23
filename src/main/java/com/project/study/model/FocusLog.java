package com.project.study.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

import static jakarta.persistence.GenerationType.IDENTITY;

@Entity
@Table(name = "focus_logs")
@Getter
@Setter
@NoArgsConstructor
public class FocusLog {
    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false, length = 100)
    private String subject;

    @Column(length = 500)
    private String note;

    @Column(nullable = false)
    private Instant completedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
