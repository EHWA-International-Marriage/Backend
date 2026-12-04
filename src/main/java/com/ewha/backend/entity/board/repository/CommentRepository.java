package com.ewha.backend.entity.board.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ewha.backend.entity.board.Comment;
import com.ewha.backend.entity.board.exception.NotFoundCommentException;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @EntityGraph(attributePaths = "user")
    List<Comment> findAllByBoardIdOrderById(long boardId);

    @Query("select c.board.id as boardId, count(c) as count from Comment c where c.board.id in :boardIds group by c.board.id")
    List<CommentCount> countByBoardIds(Collection<Long> boardIds);

    void deleteAllByBoardId(long boardId);

    default Comment getById(long id) {
        return findById(id).orElseThrow(NotFoundCommentException::new);
    }

    interface CommentCount {

        long getBoardId();

        long getCount();
    }
}
