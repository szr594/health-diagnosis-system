package com.health.diagnosis.service.impl;

import com.health.diagnosis.common.BizException;
import com.health.diagnosis.entity.Appointment;
import com.health.diagnosis.entity.Doctor;
import com.health.diagnosis.mapper.AppointmentMapper;
import com.health.diagnosis.mapper.DoctorMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceImplTest {

    @Mock
    private AppointmentMapper appointmentMapper;

    @Mock
    private DoctorMapper doctorMapper;

    private AppointmentServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AppointmentServiceImpl(appointmentMapper, doctorMapper);
    }

    @Test
    void patientCannotReadAnotherPatientsAppointment() {
        Appointment appointment = appointment(10L, 22L, 7L);
        when(appointmentMapper.selectAppointmentDetail(10L)).thenReturn(appointment);

        BizException error = assertThrows(BizException.class,
                () -> service.detail(10L, 21L, 0));

        assertEquals(404, error.getCode());
    }

    @Test
    void doctorCannotReadAnotherDoctorsAppointment() {
        Appointment appointment = appointment(10L, 22L, 7L);
        Doctor currentDoctor = new Doctor();
        currentDoctor.setId(8L);
        when(appointmentMapper.selectAppointmentDetail(10L)).thenReturn(appointment);
        when(doctorMapper.selectByUserId(88L)).thenReturn(currentDoctor);

        BizException error = assertThrows(BizException.class,
                () -> service.detail(10L, 88L, 1));

        assertEquals(404, error.getCode());
    }

    @Test
    void administratorCanReadAppointment() {
        Appointment appointment = appointment(10L, 22L, 7L);
        when(appointmentMapper.selectAppointmentDetail(10L)).thenReturn(appointment);

        assertSame(appointment, service.detail(10L, 1L, 2));
    }

    private Appointment appointment(Long id, Long patientId, Long doctorId) {
        Appointment appointment = new Appointment();
        appointment.setId(id);
        appointment.setPatientId(patientId);
        appointment.setDoctorId(doctorId);
        return appointment;
    }
}
