package com.ewha.backend.support;

import static org.springframework.restdocs.payload.PayloadDocumentation.beneathPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;

import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;
import org.springframework.restdocs.payload.ResponseFieldsSnippet;

public final class ApiDocumentUtils {

    private ApiDocumentUtils() {
    }

    public static ResponseFieldsSnippet commonResult() {
        return responseFields(
                fieldWithPath("error").type(JsonFieldType.BOOLEAN).description("실패 여부"),
                fieldWithPath("message").type(JsonFieldType.STRING).description("메시지").optional()
        );
    }

    /**
     * 목록 응답의 data 배열 항목.
     */
    public static ResponseFieldsSnippet pageFields(FieldDescriptor... fields) {
        return responseFields(beneathPath("data[]").withSubsectionId("data"), fields);
    }

    public static ResponseFieldsSnippet dataFields(FieldDescriptor... fields) {
        return responseFields(beneathPath("data").withSubsectionId("data"), fields);
    }
}
