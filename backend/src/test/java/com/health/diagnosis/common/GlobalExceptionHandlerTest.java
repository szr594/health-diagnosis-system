package com.health.diagnosis.common;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    @Test
    void businessStatusIsReflectedInHttpResponse() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ResponseEntity<Result<Void>> response = handler.handleBizException(
                new BizException(429, "请求过于频繁，请稍后重试"));

        assertEquals(429, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(429, response.getBody().getCode());
    }
}
