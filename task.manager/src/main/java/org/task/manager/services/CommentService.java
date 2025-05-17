package org.task.manager.services;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.task.manager.dtos.comment.CreateComment;
import org.task.manager.entity.Comment;
import org.task.manager.entity.Task;
import org.task.manager.entity.User;
import org.task.manager.repositories.CommentRepository;
import org.task.manager.repositories.TaskRepository;
import org.task.manager.repositories.UserRepository;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class CommentService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;


    public CommentService(UserRepository userRepository, TaskRepository taskRepository, CommentRepository commentRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional
    public Comment addComment(Long taskId, Long userId , CreateComment createCommentDto){

        User user = userRepository.findById(userId).orElseThrow(()-> new EntityNotFoundException("User not found"));
        Task task = taskRepository.findById(taskId).orElseThrow(()-> new EntityNotFoundException(("Entity not found")));

        Set<Long> mentionedUserIds = parseMention(createCommentDto.getMessage());

        Comment comment = new Comment();
        comment.setAuthor(user);
        comment.setTask(task);
        comment.setMessage(createCommentDto.getMessage());
        comment.setMentionedUserId(mentionedUserIds);

        return commentRepository.save(comment);

    }

    public Set<Long> parseMention(String message){
        // Extract user IDs from @mentions (e.g., "@user123" → 123)
        Pattern pattern = Pattern.compile("@user(\\d+)");
        Matcher matcher = pattern.matcher(message);

        Set<Long> userIds= new HashSet<>();
        while(matcher.find())
        {
            //matcher.group(1) gives 123 from @user123
            userIds.add(Long.parseLong(matcher.group(1)));
        }
        return userIds;
    }

}
