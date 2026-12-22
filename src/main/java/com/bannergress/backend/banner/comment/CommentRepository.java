package com.bannergress.backend.banner.comment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

/**
 * Repository for comments.
 */
interface CommentRepository extends JpaRepository<Comment, UUID> {
    /**
     * Checks whether a comment has been deleted, according to the audit history.
     *
     * @param uuid UUID of the comment.
     * @return <code>true</code> if a comment with this UUID existed and was deleted.
     */
    @Query(value = "SELECT EXISTS (SELECT 1 FROM comment_audit WHERE uuid = :uuid AND revtype = 2)", nativeQuery = true)
    boolean wasDeleted(UUID uuid);
}
