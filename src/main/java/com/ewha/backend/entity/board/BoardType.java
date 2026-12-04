package com.ewha.backend.entity.board;

import java.util.Arrays;
import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 게시판 종류. 회원이 글을 쓸 수 있는 게시판에는 댓글도 쓸 수 있다.
 */
@Getter
@RequiredArgsConstructor
public enum BoardType {

    /** 알림방 */
    NOTICE(true, false),
    /** 상담게시판. 작성자와 관리자만 읽는다 */
    CONSULT(false, true),
    /** 자료실. 회원만 읽는다 */
    ARCHIVE(false, false),
    /** 결혼이야기 */
    STORY(true, true),
    /** 사는이야기 */
    LIFE(true, true);

    private final boolean open;
    private final boolean memberWritable;

    public static List<BoardType> openTypes() {
        return Arrays.stream(values()).filter(BoardType::isOpen).toList();
    }
}
