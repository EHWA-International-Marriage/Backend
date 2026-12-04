package com.ewha.backend.entity.seo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.ewha.backend.entity.seo.SlugHistory;
import com.ewha.backend.entity.seo.SlugTarget;

public interface SlugHistoryRepository extends JpaRepository<SlugHistory, Long> {

    @Modifying
    @Query("delete from SlugHistory h where h.targetType = :targetType and h.slug = :slug")
    void deleteBySlug(SlugTarget targetType, String slug);

    @Modifying
    @Query("delete from SlugHistory h where h.targetType = :targetType and h.targetId = :targetId")
    void deleteByTarget(SlugTarget targetType, long targetId);
}
