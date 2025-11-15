package com.pg.leverx.RatingSystem.models.comment;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.pg.leverx.RatingSystem.models.user.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"seller_id", "author_id"})
        }
)
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private Integer rating;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "author_id")
    private User author;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @Column()
    private Boolean approved;

    @OneToOne(mappedBy = "comment", fetch = FetchType.EAGER)
    @JsonIgnore
    private CommentEdit commentEdit;

    protected Comment() {
    }

    public Comment(User seller, User author, String message, Integer rating) {
        this.seller = seller;
        this.author = author;
        this.message = message;
        this.rating = rating;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.approved = null;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public User getSeller() {
        return seller;
    }

    public void setSeller(User seller) {
        this.seller = seller;
    }

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getApproved() {
        return approved;
    }

    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    public CommentEdit getCommentEdit() {
        return commentEdit;
    }

    public void setCommentEdit(CommentEdit commentEdit) {
        this.commentEdit = commentEdit;
    }
}
