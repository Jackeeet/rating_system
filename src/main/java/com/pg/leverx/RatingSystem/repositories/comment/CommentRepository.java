package com.pg.leverx.RatingSystem.repositories.comment;

import com.pg.leverx.RatingSystem.models.comment.Comment;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CommentRepository extends CrudRepository<Comment, UUID> {
    boolean existsBySellerIdAndAuthorId(UUID sellerId, UUID authorId);

    List<Comment> findAllBySellerIdAndApproved(UUID sellerId, Boolean verified);
}
