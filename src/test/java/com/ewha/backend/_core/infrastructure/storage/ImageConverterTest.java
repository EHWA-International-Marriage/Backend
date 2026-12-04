package com.ewha.backend._core.infrastructure.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ewha.backend._core.exception.BadRequestException;
import com.ewha.backend.support.ImageFixture;

class ImageConverterTest {

    private final ImageConverter converter = new ImageConverter();

    @Test
    @DisplayName("큰 이미지는 비율을 유지해 줄이고 WebP로 바꾼다")
    void toWebp() throws Exception {
        byte[] webp = converter.toWebp(ImageFixture.png(3200, 1600));

        assertThat(new String(webp, 8, 4)).isEqualTo("WEBP");
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(webp));
        assertThat(image.getWidth()).isEqualTo(1600);
        assertThat(image.getHeight()).isEqualTo(800);
    }

    @Test
    @DisplayName("작은 이미지는 키우지 않는다")
    void keepSmall() throws Exception {
        BufferedImage image = ImageIO
                .read(new ByteArrayInputStream(converter.toWebp(ImageFixture.png(100, 50))));
        assertThat(image.getWidth()).isEqualTo(100);
    }

    @Test
    @DisplayName("이미지가 아니면 400")
    void invalid() {
        assertThatThrownBy(() -> converter.toWebp("not image".getBytes())).isInstanceOf(BadRequestException.class);
    }
}
