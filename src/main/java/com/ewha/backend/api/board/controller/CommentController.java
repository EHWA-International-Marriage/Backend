package com.ewha.backend.api.board.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.CommonResult;
import com.ewha.backend._core.dto.SingleResult;
import com.ewha.backend._core.dto.response.CreateRes;
import com.ewha.backend.api.board.dto.request.SaveCommentReq;
import com.ewha.backend.api.board.service.CommentService;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // 댓글·상담 답변 작성
    @PostMapping("/auth/boards/{boardId}/comments")
    public ResponseEntity<SingleResult<CreateRes>> createComment(
            @PathVariable long boardId,
            @RequestBody @Valid SaveCommentReq req
    ) {
        return ApiResponse.create(commentService.createComment(boardId, req));
    }

    // 내 댓글 수정
    @PutMapping("/auth/comments/{id}")
    public ResponseEntity<CommonResult> updateComment(@PathVariable long id, @RequestBody @Valid SaveCommentReq req) {
        commentService.updateComment(id, req);
        return ApiResponse.ok();
    }

    // 댓글 삭제 (작성자, 관리자)
    @DeleteMapping("/auth/comments/{id}")
    public ResponseEntity<CommonResult> deleteComment(@PathVariable long id) {
        commentService.deleteComment(id);
        return ApiResponse.ok();
    }
}
