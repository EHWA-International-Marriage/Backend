package com.ewha.backend.api.board.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateBoardReq(
        @NotBlank(message = "제목을 입력해주세요.") @Size(max = 200, message = "200자 이하로 입력해주세요.") String title,
        @NotBlank(message = "내용을 입력해주세요.") @Size(max = 20_000, message = "내용이 너무 깁니다.") String content
) {

    // 상담 내용이 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "UpdateBoardReq[]";
    }
}
