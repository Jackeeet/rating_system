package com.pg.leverx.RatingSystem.services;

import com.pg.leverx.RatingSystem.dtos.comment.CommentResponse;
import com.pg.leverx.RatingSystem.exceptions.NotFoundException;
import com.pg.leverx.RatingSystem.mappers.comment.CommentMapper;
import com.pg.leverx.RatingSystem.mappers.user.UserMapper;
import com.pg.leverx.RatingSystem.models.comment.Comment;
import com.pg.leverx.RatingSystem.models.comment.CommentEdit;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.models.user.UserRole;
import com.pg.leverx.RatingSystem.repositories.comment.CommentEditRepository;
import com.pg.leverx.RatingSystem.repositories.comment.CommentRepository;
import com.pg.leverx.RatingSystem.services.comment.CommentEditService;
import com.pg.leverx.RatingSystem.services.comment.CommentService;
import com.pg.leverx.RatingSystem.builders.UserBuilder;
import com.pg.leverx.RatingSystem.services.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CommentServiceTests {

    @Mock
    CommentRepository commentRepository;

    @Mock
    CommentEditRepository commentEditRepository;

    @Mock
    UserService userService;

    @Mock
    UserBuilder userBuilder;

    @InjectMocks
    CommentService commentService;

    private static final Random RANDOM_GEN = new Random();

    private static User generateApprovedSeller(UUID userId) {
        User user = new User(
                "fn", "ln", "fn.ln@mail.com", "pwd", UserRole.SELLER
        );
        user.setId(userId);
        user.setApproved(true);
        return user;
    }

    private static Comment generateUnverifiedComment(UUID id, User seller) {
        Comment comment = new Comment(
                seller, null, "message", RANDOM_GEN.nextInt(1, 6)
        );
        comment.setId(id);
        return comment;
    }

    private static Comment generateApprovedComment(UUID id, User seller) {
        Comment comment = generateUnverifiedComment(id, seller);
        comment.setApproved(true);
        return comment;
    }

    private static Comment generateDeclinedComment(UUID id, User seller) {
        Comment comment = generateUnverifiedComment(id, seller);
        comment.setApproved(false);
        return comment;
    }

    @BeforeEach
    void setUp() {
        UserMapper userMapper = new UserMapper();
        commentService = new CommentService(
                userService, userBuilder,
                new CommentEditService(commentEditRepository),
                commentRepository, new CommentMapper(userMapper)
        );
    }

    @Test
    void verifyCommentForSeller_whenNullApprovedParam_throwsIllegalArgumentException() {
        UUID sellerId = UUID.randomUUID();
        UUID commentId = UUID.randomUUID();

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.verifyCommentForSeller(sellerId, commentId, null)
        );
    }

    @Test
    void verifyCommentForSeller_whenSellerIdNotFound_throwsIllegalArgumentException() {
        UUID nonExistentSellerId = UUID.randomUUID();
        UUID commentId = UUID.randomUUID();
        when(commentRepository.findById(commentId)).thenReturn(Optional.of(
                generateApprovedComment(commentId, generateApprovedSeller(UUID.randomUUID()))
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.verifyCommentForSeller(nonExistentSellerId, commentId, true)
        );
    }

    @Test
    void verifyCommentForSeller_whenSellerIdNotMatching_throwsIllegalArgumentException() {
        User seller = generateApprovedSeller(UUID.randomUUID());
        UUID commentId = UUID.randomUUID();
        when(commentRepository.findById(commentId)).thenReturn(
                Optional.of(generateApprovedComment(commentId, seller))
        );
        UUID userId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class,
                () -> commentService.verifyCommentForSeller(userId, commentId, true)
        );
    }

    @Test
    void verifyCommentForSeller_whenSellerIdBelongsToNonSeller_throwsIllegalArgumentException() {
        UUID adminId = UUID.randomUUID();
        UUID commentId = UUID.randomUUID();
        when(commentRepository.findById(commentId)).thenReturn(
                Optional.of(generateApprovedComment(commentId, generateApprovedSeller(UUID.randomUUID())))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.verifyCommentForSeller(adminId, commentId, true)
        );
    }

    @Test
    void verifyCommentForSeller_whenCommentNotFound_throwsNotFoundException() {
        UUID nonExistentCommentId = UUID.randomUUID();
        when(commentRepository.findById(nonExistentCommentId)).thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> commentService.verifyCommentForSeller(UUID.randomUUID(), nonExistentCommentId, true)
        );
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void verifyCommentForSeller_whenCommentUnverified_verifiesComment(boolean approved) {
        UUID sellerId = UUID.randomUUID();
        UUID commentId = UUID.randomUUID();
        Comment unverified = generateUnverifiedComment(commentId, generateApprovedSeller(sellerId));
        when(commentRepository.findById(commentId)).thenReturn(Optional.of(unverified));
        when(commentRepository.save(any(Comment.class))).thenAnswer(i -> i.getArgument(0));
        ArgumentCaptor<Comment> captor = ArgumentCaptor.forClass(Comment.class);

        CommentResponse commentResponse = commentService.verifyCommentForSeller(sellerId, commentId, approved);

        verify(commentRepository).save(captor.capture());
        Comment savedComment = captor.getValue();
        assertEquals(approved, commentResponse.approved());
        assertEquals(approved, savedComment.getApproved());
    }

    @Test
    void verifyCommentForSeller_whenCommentDeclined_throwsIllegalArgumentException() {
        UUID sellerId = UUID.randomUUID();
        UUID commentId = UUID.randomUUID();
        when(commentRepository.findById(commentId)).thenReturn(
                Optional.of(generateDeclinedComment(commentId, generateApprovedSeller(sellerId)))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.verifyCommentForSeller(sellerId, commentId, true)
        );
    }

    @Test
    void verifyCommentForSeller_whenCommentApprovedWithoutEdit_throwsIllegalArgumentException() {
        UUID sellerId = UUID.randomUUID();
        UUID commentId = UUID.randomUUID();
        when(commentRepository.findById(commentId)).thenReturn(
                Optional.of(generateApprovedComment(commentId, generateApprovedSeller(sellerId)))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.verifyCommentForSeller(sellerId, commentId, true)
        );
    }

    @Test
    void verifyCommentForSeller_whenCommentApprovedWithEditDeclined_throwsIllegalArgumentException() {
        UUID sellerId = UUID.randomUUID();
        UUID commentId = UUID.randomUUID();
        Comment approvedWithEdit = generateApprovedComment(commentId, generateApprovedSeller(sellerId));
        approvedWithEdit.setCommentEdit(new CommentEdit(approvedWithEdit, "edit", 1));
        approvedWithEdit.getCommentEdit().setDeclined(true);
        when(commentRepository.findById(commentId)).thenReturn(Optional.of(approvedWithEdit));

        assertThrows(
                IllegalArgumentException.class,
                () -> commentService.verifyCommentForSeller(sellerId, commentId, true)
        );
    }

    @Test
    void verifyCommentForSeller_whenDecliningCommentApprovedWithEdit_declinesEdit() {
        UUID sellerId = UUID.randomUUID();
        UUID commentId = UUID.randomUUID();
        Comment approvedWithEdit = generateApprovedComment(commentId, generateApprovedSeller(sellerId));
        approvedWithEdit.setCommentEdit(new CommentEdit(approvedWithEdit, "edit", 1));
        when(commentRepository.findById(commentId)).thenReturn(Optional.of(approvedWithEdit));
        ArgumentCaptor<CommentEdit> captor = ArgumentCaptor.forClass(CommentEdit.class);

        CommentResponse commentResponse = commentService.verifyCommentForSeller(sellerId, commentId, false);

        verify(commentEditRepository).save(captor.capture());
        verify(commentRepository, never()).save(any());
        CommentEdit savedEdit = captor.getValue();
        assertEquals(true, savedEdit.getDeclined());
        assertEquals(true, commentResponse.approved());
        assertEquals(approvedWithEdit.getMessage(), commentResponse.message());
        assertEquals(approvedWithEdit.getRating(), commentResponse.rating());
    }

    @Test
    void verifyCommentForSeller_whenApprovingCommentApprovedWithEdit_updatesCommentDeletesEdit() {
        UUID sellerId = UUID.randomUUID();
        UUID commentId = UUID.randomUUID();
        Comment approvedWithEdit = generateApprovedComment(commentId, generateApprovedSeller(sellerId));
        UUID editId = UUID.randomUUID();
        CommentEdit edit = new CommentEdit(approvedWithEdit, "edit", 1);
        edit.setId(editId);
        approvedWithEdit.setCommentEdit(edit);
        when(commentRepository.findById(commentId)).thenReturn(Optional.of(approvedWithEdit));
        when(commentRepository.save(any(Comment.class))).thenAnswer(i -> i.getArgument(0));
        ArgumentCaptor<Comment> captor = ArgumentCaptor.forClass(Comment.class);

        CommentResponse commentResponse = commentService.verifyCommentForSeller(sellerId, commentId, true);

        verify(commentEditRepository, times(1)).deleteById(editId);
        verify(commentRepository).save(captor.capture());
        Comment savedComment = captor.getValue();

        assertEquals(true, commentResponse.approved());
        assertEquals(true, savedComment.getApproved());
        assertEquals("edit", savedComment.getMessage());
        assertEquals(1, savedComment.getRating());
    }
}
