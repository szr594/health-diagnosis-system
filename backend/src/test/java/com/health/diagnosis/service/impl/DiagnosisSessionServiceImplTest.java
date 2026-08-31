package com.health.diagnosis.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.health.diagnosis.common.BizException;
import com.health.diagnosis.entity.DiagnosisSession;
import com.health.diagnosis.mapper.DiagnosisSessionMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DiagnosisSessionServiceImplTest {

    @Mock
    private DiagnosisSessionMapper sessionMapper;

    @Test
    void cannotReuseAnotherUsersSession() {
        DiagnosisSession existing = new DiagnosisSession();
        existing.setId(3L);
        existing.setUserId(99L);
        existing.setSessionKey("session-key");
        when(sessionMapper.selectOne(ArgumentMatchers.<Wrapper<DiagnosisSession>>any()))
                .thenReturn(existing);

        DiagnosisSessionServiceImpl service = new DiagnosisSessionServiceImpl(sessionMapper);
        BizException error = assertThrows(BizException.class,
                () -> service.getOrCreate("session-key", 100L));

        assertEquals(404, error.getCode());
    }
}
