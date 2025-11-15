package com.pg.leverx.RatingSystem.repositories.comment;

import com.pg.leverx.RatingSystem.models.comment.CommentEdit;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CommentEditRepository extends CrudRepository<CommentEdit, UUID> {
}
