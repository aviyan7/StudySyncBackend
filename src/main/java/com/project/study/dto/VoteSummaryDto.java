package com.project.study.dto;

import com.project.study.model.VoteType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VoteSummaryDto {
    private long upVotes;
    private long downVotes;
    private VoteType currentUserVote;
}
