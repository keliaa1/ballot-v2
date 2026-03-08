package org.example.ballote.model;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public class VoteEvent {
    private Long id;
    private Organization organization;
    private String title;
    private String description;
    private String type; // SINGLE, MULTI, RANKED
    private String visibility = "PUBLIC"; // PUBLIC, PRIVATE
    private String status = "ACTIVE"; // ACTIVE, ARCHIVED, DELETED
    private Date startDate;
    private Date endDate;

    private Set<Candidate> candidates = new HashSet<>();
    private Set<VoteRecord> voteRecords = new HashSet<>();

    public VoteEvent() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Organization getOrganization() { return organization; }
    public void setOrganization(Organization organization) { this.organization = organization; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getVisibility() { return visibility != null ? visibility : "PUBLIC"; }
    public void setVisibility(String visibility) { this.visibility = visibility; }

    public String getStatus() { return status != null ? status : "ACTIVE"; }
    public void setStatus(String status) { this.status = status; }

    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }

    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }

    public Set<Candidate> getCandidates() { return candidates; }
    public void setCandidates(Set<Candidate> candidates) { this.candidates = candidates; }

    public Set<VoteRecord> getVoteRecords() { return voteRecords; }
    public void setVoteRecords(Set<VoteRecord> voteRecords) { this.voteRecords = voteRecords; }
}
