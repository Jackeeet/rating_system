package com.pg.leverx.RatingSystem.services.comment;

import com.pg.leverx.RatingSystem.dtos.comment.CommentRequest;
import com.pg.leverx.RatingSystem.models.comment.Comment;
import com.pg.leverx.RatingSystem.models.comment.CommentEdit;
import com.pg.leverx.RatingSystem.repositories.comment.CommentEditRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class CommentEditService {
    private final CommentEditRepository editRepository;

    public CommentEditService(CommentEditRepository editRepository) {
        this.editRepository = editRepository;
    }

    public CommentEdit createEdit(Comment original, CommentRequest editData) {
        if (original == null) {
            throw new IllegalArgumentException("Original comment is null");
        }
        if (editData == null) {
            throw new IllegalArgumentException("editData is null");
        }

        return this.editRepository.save(
                new CommentEdit(original, editData.message(), editData.rating())
        );
    }

    public CommentEdit updateEdit(CommentEdit existingEdit, CommentRequest newEdit) {
        if (existingEdit == null) {
            throw new IllegalArgumentException("Edit is null");
        }
        existingEdit.setMessage(newEdit.message());
        existingEdit.setRating(newEdit.rating());
        existingEdit.setUpdatedAt(Instant.now());
        existingEdit.setDeclined(false);

        return this.editRepository.save(existingEdit);
    }

    public void declineEdit(CommentEdit edit) {
        if (edit == null) {
            throw new IllegalArgumentException("Edit is null");
        }

        edit.setDeclined(true);
        this.editRepository.save(edit);
    }

    public void deleteIfExists(CommentEdit edit) {
        if (edit != null) {
            this.editRepository.deleteById(edit.getId());
        }
    }
}

