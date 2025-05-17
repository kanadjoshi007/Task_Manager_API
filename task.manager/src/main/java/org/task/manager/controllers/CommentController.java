package org.task.manager.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.task.manager.dtos.comment.CreateComment;
import org.task.manager.entity.Comment;
import org.task.manager.services.CommentService;

@RestController
@RequestMapping("/api/task/{taskId}/comment")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<Comment> addComment(
            @PathVariable Long taskId,
            @RequestBody CreateComment createCommentDto,
            @RequestHeader("X-User-Id") Long userId)
    {

        ResponseEntity.ok(commentService.addComment(taskId,userId,createCommentDto));

    }
}
