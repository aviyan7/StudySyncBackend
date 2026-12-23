package com.project.study.controller;

import com.project.study.dto.VoteDto;
import com.project.study.dto.VoteSummaryDto;
import com.project.study.service.VoteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/votes")
@AllArgsConstructor
public class VoteController {
    private final VoteService voteService;

    @PostMapping
    public ResponseEntity<Void> vote(@RequestBody VoteDto voteDto) throws Exception {
        voteService.vote(voteDto);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<VoteSummaryDto> getSummary(@PathVariable Long postId) {
        return ResponseEntity.ok(voteService.getSummary(postId));
    }
}
