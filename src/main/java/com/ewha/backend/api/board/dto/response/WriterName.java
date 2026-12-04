package com.ewha.backend.api.board.dto.response;

import com.ewha.backend._core.util.MaskingUtils;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.UserStatus;

/**
 * 글과 댓글에 보일 작성자 이름.
 */
final class WriterName {

    private WriterName() {
    }

    static String of(User user) {
        if (user.getStatus() == UserStatus.WITHDRAWN) {
            return user.getName(); // "탈퇴한 회원"
        }
        return user.getRole() == Role.ADMIN ? "이화국제결혼" : MaskingUtils.name(user.getName());
    }
}
