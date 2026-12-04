package com.ewha.backend.api.file.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.CommonResult;
import com.ewha.backend._core.dto.SingleResult;
import com.ewha.backend.api.file.dto.response.FileRes;
import com.ewha.backend.api.file.service.FileService;

@RestController
@RequestMapping("/admin/files")
@RequiredArgsConstructor
public class AdminFileController {

    private final FileService fileService;

    // 파일 업로드
    @PostMapping
    public ResponseEntity<SingleResult<FileRes>> createFile(@RequestPart MultipartFile file) {
        return ApiResponse.of(HttpStatus.CREATED, fileService.createFile(file));
    }

    // 파일 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResult> deleteFile(@PathVariable long id) {
        fileService.deleteFile(id);
        return ApiResponse.ok();
    }
}
