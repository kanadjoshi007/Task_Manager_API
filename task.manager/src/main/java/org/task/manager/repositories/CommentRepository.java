package org.task.manager.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.task.manager.entity.Comment;

@Repository
public interface CommentRepository  extends JpaRepository<Comment, Long> {

}
