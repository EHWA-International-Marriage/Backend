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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.CommonResult;
import com.ewha.backend._core.dto.PageResult;
import com.ewha.backend._core.dto.SingleResult;
import com.ewha.backend._core.dto.response.CreateRes;
import com.ewha.backend.api.board.dto.request.SaveAdminBoardReq;
import com.ewha.backend.api.board.dto.response.GetAdminBoardRes;
import com.ewha.backend.api.board.dto.response.GetBoardListRes;
import com.ewha.backend.api.board.service.AdminBoardService;
import com.ewha.backend.entity.board.BoardType;

@RestController
@RequestMapping("/admin/boards")
@RequiredArgsConstructor
public class AdminBoardController {

    private final AdminBoardService adminBoardService;

    // 전체 글 목록 (임시저장·예약 포함)
    @GetMapping
    public ResponseEntity<PageResult<GetBoardListRes>> searchBoards(
            @RequestParam(required = false) BoardType type,
            @RequestParam(required = false) String keyword,
            Pageable pageable
    ) {
        return ApiResponse.ok(adminBoardService.searchBoards(type, keyword, pageable));
    }

    // 글 상세
    @GetMapping("/{id}")
    public ResponseEntity<SingleResult<GetAdminBoardRes>> getBoard(@PathVariable long id) {
        return ApiResponse.ok(adminBoardService.getBoard(id));
    }

    // 글 등록
    @PostMapping
    public ResponseEntity<SingleResult<CreateRes>> createBoard(@RequestBody @Valid SaveAdminBoardReq req) {
        return ApiResponse.create(adminBoardService.createBoard(req));
    }

    // 글 수정
    @PutMapping("/{id}")
    public ResponseEntity<CommonResult> updateBoard(@PathVariable long id, @RequestBody @Valid SaveAdminBoardReq req) {
        adminBoardService.updateBoard(id, req);
        return ApiResponse.ok();
    }

    // 글 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResult> deleteBoard(@PathVariable long id) {
        adminBoardService.deleteBoard(id);
        return ApiResponse.ok();
    }
}
