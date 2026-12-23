package com.project.study.repository;

import com.project.study.model.Post;
import com.project.study.model.User;
import com.project.study.model.Vote;
import com.project.study.model.VoteType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    Optional<Vote> findTopByPostAndUserOrderByVoteIdDesc(Post post, User currentUser);
    long countByPostAndVoteType(Post post, VoteType voteType);
}
