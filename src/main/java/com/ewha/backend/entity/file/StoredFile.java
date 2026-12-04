package com.ewha.backend.entity.file;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.ewha.backend.entity._common.BaseTimeEntity;
import com.ewha.backend.entity.board.Board;
import com.ewha.backend.entity.showcase.Showcase;
import com.ewha.backend.entity.user.User;

@Entity
@Getter
@Table(name = "files")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StoredFile extends BaseTimeEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id")
    private Board board;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "showcase_id")
    private Showcase showcase;

    @Column(nullable = false, unique = true)
    private String objectKey;

    @Column(nullable = false)
    private String originalName;

    @Column(nullable = false, length = 100)
    private String contentType;

    @Column(nullable = false)
    private long size;

    // 0번이 대표 이미지
    @Column(nullable = false)
    private int sortOrder;

    private StoredFile(User user, String objectKey, String originalName, String contentType, long size) {
        this.user = user;
        this.objectKey = objectKey;
        this.originalName = originalName;
        this.contentType = contentType;
        this.size = size;
    }

    public static StoredFile of(User user, String objectKey, String originalName, String contentType, long size) {
        return new StoredFile(user, objectKey, originalName, contentType, size);
    }

    public void attachTo(Board board, int sortOrder) {
        this.board = board;
        this.sortOrder = sortOrder;
    }

    public void attachTo(Showcase showcase, int sortOrder) {
        this.showcase = showcase;
        this.sortOrder = sortOrder;
    }

    public boolean isAttached() {
        return board != null || showcase != null;
    }

    public boolean isImage() {
        return contentType.startsWith("image/");
    }
}
