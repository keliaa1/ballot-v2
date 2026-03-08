package org.example.ballote.model;

import java.util.HashSet;
import java.util.Set;

public class User {
    private Long id;
    private String email;
    private String passwordHash;
    private String role; // e.g. "USER", "ADMIN"

    private Set<Organization> ownedOrganizations = new HashSet<>();
    private Set<Organization> joinedOrganizations = new HashSet<>();

    public User() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Set<Organization> getOwnedOrganizations() { return ownedOrganizations; }
    public void setOwnedOrganizations(Set<Organization> ownedOrganizations) { this.ownedOrganizations = ownedOrganizations; }

    public Set<Organization> getJoinedOrganizations() { return joinedOrganizations; }
    public void setJoinedOrganizations(Set<Organization> joinedOrganizations) { this.joinedOrganizations = joinedOrganizations; }
}
