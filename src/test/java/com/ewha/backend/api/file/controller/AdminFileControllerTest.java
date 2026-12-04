package com.ewha.backend.api.file.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.delete;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.multipart;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.request.RequestDocumentation.partWithName;
import static org.springframework.restdocs.request.RequestDocumentation.requestParts;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.function.Consumer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.ewha.backend.entity.file.repository.StoredFileRepository;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.support.ApiDocumentUtils;
import com.ewha.backend.support.ControllerTest;
import com.ewha.backend.support.ImageFixture;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;

class AdminFileControllerTest extends ControllerTest {

    @MockitoBean
    S3Client s3Client;

    @Autowired
    StoredFileRepository storedFileRepository;

    @Test
    @DisplayName("이미지는 WebP로 바꿔 저장하고 고정 주소를 응답한다")
    void createFile() throws Exception {
        upload("사진.PNG", ImageFixture.png(10, 10))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("사진.PNG"))
                .andExpect(
                        jsonPath("$.data.url")
                                .value(matchesPattern("https://cdn.example.com/images/[0-9a-f-]{36}.webp"))
                )
                .andDo(
                        document(
                                "file/create-file",
                                requestParts(
                                        partWithName("file").description("jpg, png, webp, pdf, hwp, 워드, 엑셀 (10MB 이하)")
                                ),
                                ApiDocumentUtils
                                        .dataFields(
                                                fieldWithPath("id").description("파일 ID"),
                                                fieldWithPath("name").description("원래 파일 이름"),
                                                fieldWithPath("url").description("파일 주소"),
                                                fieldWithPath("size").description("크기 (바이트)")
                                        )
                        )
                );
        verify(s3Client).putObject(any(Consumer.class), any(RequestBody.class));
    }

    @Test
    @DisplayName("문서는 잠시 동안만 열리는 다운로드 주소를 응답한다")
    void createDocument() throws Exception {
        upload("안내.pdf", "%PDF-1.7".getBytes())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.url").value(containsString("X-Amz-Expires=600")));
    }

    @ParameterizedTest
    @CsvSource({"a.exe, MZ", "a.png, not-image", "a.pdf, <html>", "noextension, %PDF"})
    @DisplayName("허용하지 않는 확장자이거나 내용이 확장자와 다르면 400")
    void invalidFile(String name, String content) throws Exception {
        upload(name, content.getBytes()).andExpect(status().isBadRequest());
        verifyNoInteractions(s3Client);
    }

    @Test
    @DisplayName("파일 삭제")
    void deleteFile() throws Exception {
        upload("a.png", ImageFixture.png(10, 10));
        long id = storedFileRepository.findAll().get(0).getId();

        mockMvc
                .perform(delete("/admin/files/{id}", id).cookie(login(saveUser("other_admin", Role.ADMIN))))
                .andExpect(status().isOk());
        mockMvc
                .perform(delete("/admin/files/{id}", id).cookie(login(saveUser("other_admin2", Role.ADMIN))))
                .andExpect(status().isNotFound());
    }

    private ResultActions upload(String name, byte[] content) throws Exception {
        return mockMvc
                .perform(
                        multipart("/admin/files")
                                .file(new MockMultipartFile("file", name, null, content))
                                .cookie(login(saveUser("file_admin", Role.ADMIN)))
                );
    }
}
