package org.example.ballote.model;

public class Candidate {
    private Long id;
    private VoteEvent voteEvent;
    private String name;
    private String description;
    private String pictureUrl;
    private String position;

    public Candidate() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public VoteEvent getVoteEvent() { return voteEvent; }
    public void setVoteEvent(VoteEvent voteEvent) { this.voteEvent = voteEvent; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPictureUrl() { return pictureUrl; }
    public void setPictureUrl(String pictureUrl) { this.pictureUrl = pictureUrl; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
}
