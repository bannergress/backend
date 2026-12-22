package com.bannergress.backend.banner.comment;

import com.bannergress.backend.banner.Banner;
import com.bannergress.backend.banner.BannerService;
import com.bannergress.backend.user.User;
import com.bannergress.backend.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {
    private static final CommentDto DTO = new CommentDto(null, "text", null, null, null, 5, null, null);

    private final UUID uuid = UUID.randomUUID();
    private final Banner banner = banner();
    private final User user = user("user");

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private UserService userService;

    @Mock
    private BannerService bannerService;

    @InjectMocks
    private CommentServiceImpl service;

    @BeforeEach
    void setUp() {
        lenient().when(userService.getOrCreateCurrentUser()).thenReturn(user);
        lenient().when(commentRepository.save(any())).then(returnsFirstArg());
    }

    @Test
    void createsComment() {
        when(commentRepository.findById(uuid)).thenReturn(Optional.empty());

        Comment result = service.createOrUpdate(uuid, banner, DTO);

        assertThat(result.getUuid()).isEqualTo(uuid);
        assertThat(result.getUser()).isEqualTo(user);
        assertThat(result.getRatingOverall()).isEqualTo(5);
        assertThat(banner.getComments()).containsExactly(result);
    }

    @Test
    void updatesOwnComment() {
        Comment comment = existingComment(banner, user);

        assertThat(service.createOrUpdate(uuid, banner, DTO)).isSameAs(comment);
        assertThat(comment.getComment()).isEqualTo("text");
    }

    @Test
    void doesNotRecreateDeletedComment() {
        when(commentRepository.findById(uuid)).thenReturn(Optional.empty());
        when(commentRepository.wasDeleted(uuid)).thenReturn(true);

        assertPutFailsWith(HttpStatus.GONE);
    }

    @Test
    void doesNotUpdateCommentOfAnotherBanner() {
        existingComment(banner(), user);

        assertPutFailsWith(HttpStatus.CONFLICT);
    }

    @Test
    void doesNotUpdateCommentOfAnotherUser() {
        existingComment(banner, user("other"));

        assertPutFailsWith(HttpStatus.FORBIDDEN);
    }

    @Test
    void deletesComment() {
        Comment comment = existingComment(banner, user);
        banner.getComments().add(comment);

        service.delete(uuid, banner);

        verify(commentRepository).delete(comment);
        assertThat(banner.getComments()).isEmpty();
    }

    @Test
    void doesNotDeleteCommentOfAnotherBanner() {
        existingComment(banner(), user);

        assertDeleteFailsWithNotFound();
    }

    @Test
    void doesNotDeleteUnknownComment() {
        when(commentRepository.findById(uuid)).thenReturn(Optional.empty());

        assertDeleteFailsWithNotFound();
    }

    private void assertPutFailsWith(HttpStatus status) {
        assertThatThrownBy(() -> service.createOrUpdate(uuid, banner, DTO))
            .isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode()).isEqualTo(status));
        verify(commentRepository, never()).save(any());
    }

    private void assertDeleteFailsWithNotFound() {
        assertThatThrownBy(() -> service.delete(uuid, banner))
            .isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
        verify(commentRepository, never()).delete(any());
    }

    private Comment existingComment(Banner commentBanner, User commentUser) {
        Comment comment = new Comment();
        comment.setUuid(uuid);
        comment.setBanner(commentBanner);
        comment.setUser(commentUser);
        when(commentRepository.findById(uuid)).thenReturn(Optional.of(comment));
        return comment;
    }

    private static Banner banner() {
        Banner result = new Banner();
        result.setUuid(UUID.randomUUID());
        return result;
    }

    private static User user(String id) {
        User result = new User();
        result.setId(id);
        return result;
    }
}
