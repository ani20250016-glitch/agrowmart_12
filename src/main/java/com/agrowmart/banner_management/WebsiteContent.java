package com.agrowmart.banner_management;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "website_contents")
public class WebsiteContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String subtitle;           // was subTitle → renamed for consistency

    @Enumerated(EnumType.STRING)
    private ContentType type;

    @Column(nullable = false)
    private String status;             // Draft, Scheduled, Live, Expired, Published

    private String imageUrl;
    private String videoUrl;

    private Integer views = 0;

    // ── New fields to support frontend ──
    private String targetPlatform;     // "Vendor App", "User App", "Both"
    private String targetAudience;     // "All Vendors", "All Users", "Specific..."
    private String priority;           // "High", "Medium", "Low"
    private LocalDate startDate;
    private LocalDate endDate;
    private String linkUrl;            // call-to-action link
    private String author;             // mostly for blogs

    private LocalDate createdAt;
    private LocalDate updatedAt;

    public WebsiteContent() {}

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDate.now();
        this.updatedAt = LocalDate.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDate.now();
    }

    // ────────────────────────────────────────
    // Getters & Setters (all fields)
    // ────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public ContentType getType() { return type; }
    public void setType(ContentType type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public Integer getViews() { return views; }
    public void setViews(Integer views) { this.views = views; }

    public String getTargetPlatform() { return targetPlatform; }
    public void setTargetPlatform(String targetPlatform) { this.targetPlatform = targetPlatform; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getLinkUrl() { return linkUrl; }
    public void setLinkUrl(String linkUrl) { this.linkUrl = linkUrl; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    public LocalDate getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDate updatedAt) { this.updatedAt = updatedAt; }
}