package org.example.ballote.model;

import java.util.HashSet;
import java.util.Set;

public class Organization {
    private Long id;
    private String name;
    private String description;
    private String logoUrl;
    private Boolean isDeleted = false;
    private User owner;

    private Set<User> members = new HashSet<>();
    private Set<VoteEvent> voteEvents = new HashSet<>();

    public Organization() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }

    public Boolean isDeleted() { return isDeleted != null ? isDeleted : false; }
    public void setDeleted(Boolean deleted) { isDeleted = deleted; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public Set<User> getMembers() { return members; }
    public void setMembers(Set<User> members) { this.members = members; }

    public Set<VoteEvent> getVoteEvents() { return voteEvents; }
    public void setVoteEvents(Set<VoteEvent> voteEvents) { this.voteEvents = voteEvents; }
}
