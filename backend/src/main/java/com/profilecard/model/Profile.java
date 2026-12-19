package com.profilecard.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "profiles")
public class Profile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false, unique = true) private User user;
    @Column(nullable = false, length = 80) private String name;
    @Column(nullable = false, length = 254) private String email;
    @Column(nullable = false, length = 160) private String role;
    @Column(nullable = false, length = 160) private String location;
    @Column(nullable = false, length = 1000) private String about;
    @ElementCollection(fetch = FetchType.EAGER) @CollectionTable(name = "profile_skills", joinColumns = @JoinColumn(name = "profile_id")) @Column(name = "skill", nullable = false, length = 40) @OrderColumn(name = "skill_order") private List<String> skills = new ArrayList<>();
    @Column(length = 300) private String linkedinUrl;
    @Column(length = 300) private String githubUrl;
    protected Profile() { }
    public Profile(User user, String name, String email, String role, String location, String about, List<String> skills, String linkedinUrl, String githubUrl) {
        this.user = user;
        update(name, email, role, location, about, skills, linkedinUrl, githubUrl);
    }
    public void update(String name, String email, String role, String location, String about, List<String> skills, String linkedinUrl, String githubUrl) {
        this.name = name; this.email = email; this.role = role; this.location = location; this.about = about;
        this.skills = new ArrayList<>(skills); this.linkedinUrl = linkedinUrl; this.githubUrl = githubUrl;
    }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getLocation() { return location; }
    public String getAbout() { return about; }
    public List<String> getSkills() { return skills; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public String getGithubUrl() { return githubUrl; }
}
