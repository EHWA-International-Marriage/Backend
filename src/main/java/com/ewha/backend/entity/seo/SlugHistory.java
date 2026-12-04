package com.ewha.backend.entity.seo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.ewha.backend.entity._common.BaseTimeEntity;

/**
 * 바뀌기 전 slug. 이전 주소를 새 주소로 연결할 때 쓴다.
 */
@Entity
@Getter
@Table(name = "slug_histories", uniqueConstraints = @UniqueConstraint(columnNames = {"target_type", "slug"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SlugHistory extends BaseTimeEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
    private SlugTarget targetType;

    @Column(nullable = false)
    private Long targetId;

    @Column(nullable = false, length = 100)
    private String slug;

    private SlugHistory(SlugTarget targetType, long targetId, String slug) {
        this.targetType = targetType;
        this.targetId = targetId;
        this.slug = slug;
    }

    public static SlugHistory of(SlugTarget targetType, long targetId, String slug) {
        return new SlugHistory(targetType, targetId, slug);
    }
}
