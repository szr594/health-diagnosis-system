package com.health.diagnosis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * 预约挂号请求 DTO。
 */
@Data
public class AppointmentDTO {

    @NotNull(message = "医生ID不能为空")
    private Long doctorId;

    @NotNull(message = "科室ID不能为空")
    private Long departmentId;

    @NotNull(message = "预约日期不能为空")
    private LocalDate appointmentDate;

    @NotBlank(message = "时段不能为空")
    @Size(max = 30, message = "时段不能超过 30 个字符")
    private String timeSlot;

    /** 就诊原因 */
    @Size(max = 500, message = "就诊原因不能超过 500 字")
    private String reason;

    /** 备注 */
    @Size(max = 500, message = "备注不能超过 500 字")
    private String remark;
}
