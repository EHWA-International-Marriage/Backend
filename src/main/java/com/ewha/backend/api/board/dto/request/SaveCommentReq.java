package com.ewha.backend.api.board.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SaveCommentReq(
        @NotBlank(message = "내용을 입력해주세요.") @Size(max = 2000, message = "2000자 이하로 입력해주세요.") String content
) {

    // 상담 내용이 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "SaveCommentReq[]";
    }
}
