package com.ewha.backend._core.infrastructure.storage;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.stereotype.Component;

import com.ewha.backend._core.exception.BadRequestException;

import net.coobird.thumbnailator.Thumbnails;

/**
 * 이미지를 줄여서 WebP로 바꾼다. 촬영 위치 같은 사진 정보(EXIF)는 남지 않는다.
 */
@Component
public class ImageConverter {

    private static final int    MAX_LENGTH = 1600;
    private static final long   MAX_PIXELS = 50_000_000L;
    private static final String MESSAGE    = "이미지를 읽을 수 없습니다.";

    public byte[] toWebp(byte[] image) {
        try {
            validatePixels(image);
            // 휴대폰 사진의 회전 정보를 반영해 읽는다
            BufferedImage result = Thumbnails.of(new ByteArrayInputStream(image)).scale(1).asBufferedImage();
            if (Math.max(result.getWidth(), result.getHeight()) > MAX_LENGTH) {
                result = Thumbnails.of(result).size(MAX_LENGTH, MAX_LENGTH).asBufferedImage();
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            if (!ImageIO.write(result, "webp", output)) {
                throw new IllegalStateException("WebP 변환을 지원하지 않는 환경입니다.");
            }
            return output.toByteArray();
        } catch (IOException e) {
            throw new BadRequestException(MESSAGE);
        }
    }

    // 작은 파일이 아주 큰 이미지로 풀려 메모리를 소모하지 않게, 읽기 전에 크기를 확인한다
    private static void validatePixels(byte[] image) throws IOException {
        try (
                ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(image))
        ) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new BadRequestException(MESSAGE);
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input);
                if ((long) reader.getWidth(0) * reader.getHeight(0) > MAX_PIXELS) {
                    throw new BadRequestException("이미지 크기가 너무 큽니다.");
                }
            } finally {
                reader.dispose();
            }
        }
    }
}
