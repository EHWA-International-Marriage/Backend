package com.ewha.backend.api.board.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.CommonResult;
import com.ewha.backend._core.dto.PageResult;
import com.ewha.backend._core.dto.SingleResult;
import com.ewha.backend._core.dto.response.CreateRes;
import com.ewha.backend.api.board.dto.request.PostBoardReq;
import com.ewha.backend.api.board.dto.request.UpdateBoardReq;
import com.ewha.backend.api.board.dto.response.GetBoardListRes;
import com.ewha.backend.api.board.dto.response.GetBoardRes;
import com.ewha.backend.api.board.service.BoardService;
import com.ewha.backend.entity.board.BoardType;

@RestController
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    // 공개 게시판 목록
    @GetMapping("/boards")
    public ResponseEntity<PageResult<GetBoardListRes>> searchOpenBoards(
            @RequestParam(required = false) BoardType type,
            @RequestParam(required = false) String keyword,
            Pageable pageable
    ) {
        return ApiResponse.ok(boardService.searchOpenBoards(type, keyword, pageable));
    }

    // 공개 글 상세
    @GetMapping("/boards/{id}")
    public ResponseEntity<SingleResult<GetBoardRes>> getOpenBoard(@PathVariable long id) {
        return ApiResponse.ok(boardService.getOpenBoard(id));
    }

    // slug로 공개 글 상세
    @GetMapping("/boards/slugs/{slug}")
    public ResponseEntity<SingleResult<GetBoardRes>> getOpenBoardBySlug(@PathVariable String slug) {
        return ApiResponse.ok(boardService.getOpenBoard(slug));
    }

    // 자료실 목록, 내 상담 글 목록
    @GetMapping("/auth/boards")
    public ResponseEntity<PageResult<GetBoardListRes>> searchMemberBoards(
            @RequestParam BoardType type,
            Pageable pageable
    ) {
        return ApiResponse.ok(boardService.searchMemberBoards(type, pageable));
    }

    // 글 상세 (회원)
    @GetMapping("/auth/boards/{id}")
    public ResponseEntity<SingleResult<GetBoardRes>> getMemberBoard(@PathVariable long id) {
        return ApiResponse.ok(boardService.getMemberBoard(id));
    }

    // 글쓰기
    @PostMapping("/auth/boards")
    public ResponseEntity<SingleResult<CreateRes>> createBoard(@RequestBody @Valid PostBoardReq req) {
        return ApiResponse.create(boardService.createBoard(req));
    }

    // 내 글 수정
    @PutMapping("/auth/boards/{id}")
    public ResponseEntity<CommonResult> updateBoard(@PathVariable long id, @RequestBody @Valid UpdateBoardReq req) {
        boardService.updateBoard(id, req);
        return ApiResponse.ok();
    }

    // 내 글 삭제
    @DeleteMapping("/auth/boards/{id}")
    public ResponseEntity<CommonResult> deleteBoard(@PathVariable long id) {
        boardService.deleteBoard(id);
        return ApiResponse.ok();
    }
}
