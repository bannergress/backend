package com.bannergress.backend.banner.comment;

import com.bannergress.backend.banner.Banner;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/** Service for comment-related tasks. */
interface CommentService {
    /**
     * Creates a new comment, or updates an existing one.
     *
     * @param uuid       UUID of the comment.
     * @param banner     Banner for which the new comment should be created.
     * @param commentDto Comment data.
     * @return Created or updated comment.
     * @throws ResponseStatusException If the comment was deleted, belongs to another banner or to another user.
     */
    Comment createOrUpdate(UUID uuid, Banner banner, CommentDto commentDto);

    /**
     * Deletes a comment.
     *
     * @param uuid   UUID of the comment to delete.
     * @param banner Banner to which the comment belongs.
     * @throws ResponseStatusException If the banner has no such comment.
     */
    void delete(UUID uuid, Banner banner);
}
