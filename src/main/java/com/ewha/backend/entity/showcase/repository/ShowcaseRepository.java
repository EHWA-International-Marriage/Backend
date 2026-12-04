package com.ewha.backend.entity.showcase.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ewha.backend.entity.showcase.Showcase;
import com.ewha.backend.entity.showcase.exception.NotFoundShowcaseException;

public interface ShowcaseRepository extends JpaRepository<Showcase, Long> {

    Optional<Showcase> findBySlug(String slug);

    Optional<Showcase> findBySlugAndPublishedAtLessThanEqual(String slug, Instant now);

    default Showcase getById(long id) {
        return findById(id).orElseThrow(NotFoundShowcaseException::new);
    }

    default Showcase getPublished(String slug, Instant now) {
        return findBySlugAndPublishedAtLessThanEqual(slug, now).orElseThrow(NotFoundShowcaseException::new);
    }
}
