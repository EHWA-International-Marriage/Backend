package com.ewha.backend.api.file.service;

import java.io.IOException;
import java.text.Normalizer;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.ewha.backend._core.exception.BadRequestException;
import com.ewha.backend._core.infrastructure.storage.FileStorage;
import com.ewha.backend._core.infrastructure.storage.ImageConverter;
import com.ewha.backend.api.auth.dto.JwtAuthentication;
import com.ewha.backend.api.file.dto.response.FileRes;
import com.ewha.backend.entity.file.FileType;
import com.ewha.backend.entity.file.StoredFile;
import com.ewha.backend.entity.file.exception.NotFoundFileException;
import com.ewha.backend.entity.file.repository.StoredFileRepository;
import com.ewha.backend.entity.showcase.Showcase;
import com.ewha.backend.entity.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FileService {

    private static final int MAX_NAME_LENGTH = 200;

    private final StoredFileRepository storedFileRepository;
    private final UserRepository       userRepository;
    private final FileStorage          fileStorage;
    private final ImageConverter       imageConverter;

    @Transactional
    public FileRes createFile(MultipartFile file) {
        byte[] content = read(file);
        String name = normalizeName(file.getOriginalFilename());
        String extension = StringUtils.getFilenameExtension(name);
        FileType type = FileType
                .find(extension, content)
                .orElseThrow(() -> new BadRequestException("업로드할 수 없는 파일입니다."));

        String key;
        String contentType;
        if (type.isImage()) {
            content = imageConverter.toWebp(content);
            contentType = FileType.WEBP.getContentType();
            key = "images/" + UUID.randomUUID() + ".webp";
        } else {
            contentType = type.getContentType();
            key = "documents/" + UUID.randomUUID() + "." + extension.toLowerCase();
        }
        fileStorage.upload(key, content, contentType);
        return toRes(
                storedFileRepository
                        .save(
                                StoredFile
                                        .of(
                                                userRepository.getReferenceById(JwtAuthentication.getUserId()),
                                                key,
                                                name,
                                                contentType,
                                                content.length
                                        )
                        )
        );
    }

    @Transactional
    public void deleteFile(long id) {
        delete(storedFileRepository.getById(id));
    }

    public List<FileRes> getShowcaseFiles(long showcaseId) {
        return storedFileRepository.findAllByShowcaseIdOrderBySortOrder(showcaseId).stream().map(this::toRes).toList();
    }

    /**
     * 글 ID별 대표 이미지 주소.
     */
    public Map<Long, String> getShowcaseThumbnails(Collection<Long> showcaseIds) {
        return storedFileRepository
                .findAllByShowcaseIdInAndSortOrder(showcaseIds, 0)
                .stream()
                .collect(
                        Collectors
                                .toMap(
                                        file -> file.getShowcase().getId(),
                                        file -> fileStorage.getPublicUrl(file.getObjectKey())
                                )
                );
    }

    /**
     * 글의 사진을 fileIds 순서대로 바꾼다. 목록에서 빠진 사진은 삭제한다.
     */
    @Transactional
    public void replaceShowcaseFiles(Showcase showcase, List<Long> fileIds) {
        List<StoredFile> current = storedFileRepository.findAllByShowcaseIdOrderBySortOrder(showcase.getId());
        current.stream().filter(file -> !fileIds.contains(file.getId())).forEach(this::delete);

        Map<Long, StoredFile> files = storedFileRepository
                .findAllById(fileIds)
                .stream()
                .collect(Collectors.toMap(StoredFile::getId, file -> file));
        int sortOrder = 0;
        for (Long fileId : fileIds.stream().distinct().toList()) {
            StoredFile file = files.get(fileId);
            if (file == null || (file.isAttached() && !current.contains(file))) {
                throw new NotFoundFileException();
            }
            if (!file.isImage()) {
                throw new BadRequestException("사진만 첨부할 수 있습니다.");
            }
            file.attachTo(showcase, sortOrder++);
        }
    }

    // 저장이 취소되면 파일이 남아 있어야 하므로, 커밋된 뒤에 저장소에서 지운다
    private void delete(StoredFile file) {
        storedFileRepository.delete(file);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

            @Override
            public void afterCommit() {
                fileStorage.delete(file.getObjectKey());
            }
        });
    }

    private FileRes toRes(StoredFile file) {
        String url = file.isImage() ? fileStorage.getPublicUrl(file.getObjectKey()) : fileStorage
                .getDownloadUrl(file.getObjectKey(), file.getOriginalName());
        return new FileRes(file.getId(), file.getOriginalName(), url, file.getSize());
    }

    private static byte[] read(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("파일을 읽을 수 없습니다.");
        }
    }

    // macOS에서 올린 한글 파일명의 자모 분리를 합치고, 긴 이름은 확장자가 남도록 앞에서 자른다
    private static String normalizeName(String originalName) {
        String name = StringUtils.getFilename(originalName == null ? "" : originalName.replace('\\', '/'));
        String normalized = Normalizer.normalize(name, Normalizer.Form.NFC);
        return normalized.substring(Math.max(0, normalized.length() - MAX_NAME_LENGTH));
    }
}
