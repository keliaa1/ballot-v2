package org.example.ballote.model;

import java.util.Date;

public class VoteRecord {
    private Long id;
    private VoteEvent voteEvent;
    private User user;
    private Candidate candidate; // For single choice
    private Date timestamp;

    public VoteRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public VoteEvent getVoteEvent() { return voteEvent; }
    public void setVoteEvent(VoteEvent voteEvent) { this.voteEvent = voteEvent; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Candidate getCandidate() { return candidate; }
    public void setCandidate(Candidate candidate) { this.candidate = candidate; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}
