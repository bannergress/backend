package com.bannergress.backend.banner.comment;

import com.bannergress.backend.banner.Banner;
import com.bannergress.backend.banner.BannerService;
import com.bannergress.backend.user.User;
import com.bannergress.backend.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.UUID;

/** Default implementation of {@link CommentService}. */
@Service
@Transactional
class CommentServiceImpl implements CommentService {
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private BannerService bannerService;

    @Override
    public Comment createOrUpdate(UUID uuid, Banner banner, CommentDto commentDto) {
        User user = userService.getOrCreateCurrentUser();
        Comment comment = commentRepository.findById(uuid).orElseGet(() -> createComment(uuid, banner, user));
        if (!belongsTo(comment, banner)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        if (!user.equals(comment.getUser())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        comment.setRatingAccessibility(commentDto.ratingAccessibility());
        comment.setRatingRoundTheClock(commentDto.ratingRoundTheClock());
        comment.setComment(commentDto.comment());
        comment.setRatingOverall(commentDto.ratingOverall());
        comment.setRatingPassphrases(commentDto.ratingPassphrases());
        comment = commentRepository.save(comment);
        banner.getComments().add(comment);
        bannerService.calculateData(banner);
        return comment;
    }

    private Comment createComment(UUID uuid, Banner banner, User user) {
        if (commentRepository.wasDeleted(uuid)) {
            // A late retry or a stale edit must not bring back a comment that was removed by moderation.
            throw new ResponseStatusException(HttpStatus.GONE);
        }
        Comment result = new Comment();
        result.setUuid(uuid);
        result.setBanner(banner);
        result.setCreated(Instant.now());
        result.setUser(user);
        return result;
    }

    @Override
    public void delete(UUID uuid, Banner banner) {
        Comment comment = commentRepository.findById(uuid) //
            .filter(c -> belongsTo(c, banner)) //
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        banner.getComments().remove(comment);
        commentRepository.delete(comment);
        bannerService.calculateData(banner);
    }

    private static boolean belongsTo(Comment comment, Banner banner) {
        return comment.getBanner().getUuid().equals(banner.getUuid());
    }
}
