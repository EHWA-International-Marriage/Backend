package com.ewha.backend.entity.file.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ewha.backend.entity.file.StoredFile;
import com.ewha.backend.entity.file.exception.NotFoundFileException;

public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {

    List<StoredFile> findAllByBoardIdOrderBySortOrder(long boardId);

    List<StoredFile> findAllByShowcaseIdOrderBySortOrder(long showcaseId);

    List<StoredFile> findAllByShowcaseIdInAndSortOrder(Collection<Long> showcaseIds, int sortOrder);

    default StoredFile getById(long id) {
        return findById(id).orElseThrow(NotFoundFileException::new);
    }
}
