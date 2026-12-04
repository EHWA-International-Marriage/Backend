package com.ewha.backend.entity.board.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ewha.backend.entity.board.Board;
import com.ewha.backend.entity.board.exception.NotFoundBoardException;

public interface BoardRepository extends JpaRepository<Board, Long> {

    Optional<Board> findBySlug(String slug);

    default Board getById(long id) {
        return findById(id).orElseThrow(NotFoundBoardException::new);
    }

    default Board getBySlug(String slug) {
        return findBySlug(slug).orElseThrow(NotFoundBoardException::new);
    }
}
