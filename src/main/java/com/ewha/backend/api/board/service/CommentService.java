package com.ewha.backend.api.board.service;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend._core.exception.ForbiddenException;
import com.ewha.backend.api.auth.dto.JwtAuthentication;
import com.ewha.backend.api.board.dto.request.SaveCommentReq;
import com.ewha.backend.entity.board.Board;
import com.ewha.backend.entity.board.Comment;
import com.ewha.backend.entity.board.repository.BoardRepository;
import com.ewha.backend.entity.board.repository.CommentRepository;
import com.ewha.backend.entity.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final BoardRepository   boardRepository;
    private final UserRepository    userRepository;
    private final BoardService      boardService;

    @Transactional
    public long createComment(long boardId, SaveCommentReq req) {
        Board board = JwtAuthentication.isAdmin() ? boardRepository.getById(boardId) : boardService
                .getReadable(boardId);
        if (!board.getType().isMemberWritable()) {
            throw new ForbiddenException();
        }
        return commentRepository
                .save(
                        Comment
                                .of(
                                        board,
                                        userRepository.getReferenceById(JwtAuthentication.getUserId()),
                                        req.content()
                                )
                )
                .getId();
    }

    @Transactional
    public void updateComment(long id, SaveCommentReq req) {
        Comment comment = commentRepository.getById(id);
        if (!comment.isWrittenBy(JwtAuthentication.getUserId())) {
            throw new ForbiddenException();
        }
        comment.update(req.content());
    }

    @Transactional
    public void deleteComment(long id) {
        Comment comment = commentRepository.getById(id);
        if (!comment.isWrittenBy(JwtAuthentication.getUserId()) && !JwtAuthentication.isAdmin()) {
            throw new ForbiddenException();
        }
        commentRepository.delete(comment);
    }
}
