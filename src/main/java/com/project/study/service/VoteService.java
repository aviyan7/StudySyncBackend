package com.project.study.service;

import com.project.study.dto.VoteDto;
import com.project.study.dto.VoteSummaryDto;
import com.project.study.model.Post;
import com.project.study.model.Vote;
import com.project.study.model.VoteType;
import com.project.study.repository.PostRepository;
import com.project.study.repository.VoteRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class VoteService {
    private final VoteRepository voteRepository;
    private final PostRepository postRepository;
    private final UserService userService;

    @Transactional
    public void vote(VoteDto voteDto) {
        if (voteDto.getPostId() == null || voteDto.getVoteType() == null) {
            throw new IllegalArgumentException("A post and vote type are required.");
        }

        Post post = postRepository.findById(voteDto.getPostId())
                .orElseThrow(() -> new IllegalArgumentException("Post not found."));
        var user = userService.getCurrentUser();
        var existingVote = voteRepository.findTopByPostAndUserOrderByVoteIdDesc(post, user);

        if (existingVote.isPresent()) {
            Vote vote = existingVote.get();
            if (vote.getVoteType() == voteDto.getVoteType()) {
                voteRepository.delete(vote);
            } else {
                vote.setVoteType(voteDto.getVoteType());
                voteRepository.save(vote);
            }
            return;
        }

        Vote vote = Vote.builder()
                .post(post)
                .user(user)
                .voteType(voteDto.getVoteType())
                .build();
        voteRepository.save(vote);
    }

    @Transactional(readOnly = true)
    public VoteSummaryDto getSummary(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found."));
        var currentUserVote = voteRepository
                .findTopByPostAndUserOrderByVoteIdDesc(post, userService.getCurrentUser())
                .map(Vote::getVoteType)
                .orElse(null);

        return new VoteSummaryDto(
                voteRepository.countByPostAndVoteType(post, VoteType.UPVOTE),
                voteRepository.countByPostAndVoteType(post, VoteType.DOWNVOTE),
                currentUserVote
        );
    }
}
